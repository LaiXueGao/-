package com.gk.erandrunning.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gk.erandrunning.config.DashScopeClient;
import com.gk.erandrunning.entity.AiMessage;
import com.gk.erandrunning.entity.AiSession;
import com.gk.erandrunning.entity.Orders;
import com.gk.erandrunning.service.AiChatService;
import com.gk.erandrunning.service.AiMessageService;
import com.gk.erandrunning.service.AiOrderDraftService;
import com.gk.erandrunning.service.AiSessionService;
import com.gk.erandrunning.service.OrderService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI 聊天核心 Service 实现
 *
 * 意图类型：
 *   ORDER_QUERY  - 查询订单状态
 *   ORDER_CREATE - 帮忙下单/跑腿（触发多轮信息收集流程）
 *   CONSULT      - 问题咨询（兜底回复）
 *
 * 多轮下单流程：
 *   1. 识别 ORDER_CREATE 意图
 *   2. 调用 AI 提取已知信息
 *   3. 检查缺失必填字段，回复 type=ask 追问
 *   4. 用户补充后合并信息，重复步骤3
 *   5. 全部必填字段完整 → 回复 type=draft（确认卡片）
 *   6. 用户点击"确认下单" → 调用 /api/ai/order/confirm 接口
 */
@Slf4j
@Service
public class AiChatServiceImpl implements AiChatService {

    @Autowired
    private AiSessionService aiSessionService;

    @Autowired
    private AiMessageService aiMessageService;

    @Autowired
    private AiOrderDraftService aiOrderDraftService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private DashScopeClient dashScopeClient;

    // ===== 会话级草稿收集状态缓存（sessionId -> 收集状态） =====
    // 注意：服务重启后缓存清空，这是可接受的（用户重新发送即可）
    private final ConcurrentHashMap<Long, OrderCollectState> draftCache = new ConcurrentHashMap<>();

    // ===== 意图关键词配置 =====

    /** 订单查询意图关键词 */
    private static final String[] ORDER_QUERY_KEYWORDS = {
            "查订单", "订单状态", "我的订单", "订单号", "DD", "快递到哪了",
            "看看订单", "查一下", "配送进度", "跑腿到哪"
    };

    /** 下单/跑腿意图关键词 */
    private static final String[] ORDER_CREATE_KEYWORDS = {
            "帮我", "帮忙", "取快递", "取件", "送到", "送去", "买一下",
            "去买", "跑腿", "替我", "帮取", "给我拿", "下单", "要一个", "帮我拿"
    };

    /** 取消收集意图关键词 */
    private static final String[] CANCEL_KEYWORDS = {
            "取消", "算了", "不要了", "不下了", "结束", "停止"
    };

    @Override
    public Map<String, Object> chat(Long userId, Long sessionId, String content, String orderId) {
        // 1. 校验并获取会话
        AiSession session = aiSessionService.getById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new RuntimeException("会话不存在或无权访问");
        }

        // 2. 持久化用户消息
        saveMessage(sessionId, 1, content, "text", null);

        // 3. 若会话已处于「信息收集中」状态，优先处理补充信息
        if (draftCache.containsKey(sessionId)) {
            Map<String, Object> replyData = handleDraftCollection(content, sessionId, userId);
            persistReply(sessionId, replyData);
            return replyData;
        }

        // 4. 意图识别 & 生成回复
        IntentResult intent = detectIntent(content, orderId);
        Map<String, Object> replyData = handleIntent(intent, content, sessionId, userId, orderId);

        // 5. 持久化 AI 回复消息
        persistReply(sessionId, replyData);
        return replyData;
    }

    // ===== 草稿信息收集多轮对话处理 =====

    /**
     * 在「信息收集中」状态下处理用户输入
     * 判断是取消还是补充信息，然后更新草稿并检查完整性
     */
    private Map<String, Object> handleDraftCollection(String content, Long sessionId, Long userId) {
        // 用户想取消下单
        if (containsAny(content, CANCEL_KEYWORDS)) {
            draftCache.remove(sessionId);
            Map<String, Object> result = new HashMap<>();
            result.put("reply", "好的，已取消本次下单，有需要随时告诉我哦 😊");
            result.put("type", "text");
            result.put("content", null);
            return result;
        }

        OrderCollectState state = draftCache.get(sessionId);

        // 记录在本次提取前，系统想要问的缺失字段
        String anticipatedField = findNextMissingField(state);

        // 用 AI 从本次输入继续提取并合并到已有草稿
        mergeInfoFromContent(content, state);

        // 强兜底策略：如果 AI 和正则都没提取到期望的字段，直接把用户的输入当成该字段的值
        if (anticipatedField != null) {
            String postMergeField = findNextMissingField(state);
            if (postMergeField != null && postMergeField.equals(anticipatedField)) {
                String cleanContent = content.trim();
                // 仅当用户真的输入了内容且不是纯标点时
                if (cleanContent.length() > 0) {
                    mergeField(state, anticipatedField, cleanContent);
                }
            }
        }

        // 检查是否已完整，若完整则展示确认卡片
        return buildReplyFromState(state, sessionId, userId);
    }

    /**
     * 初次触发下单意图：创建新的收集状态并开始收集
     */
    private Map<String, Object> handleOrderCreate(String content, Long sessionId, Long userId) {
        // 创建新的草稿收集状态
        OrderCollectState state = new OrderCollectState();

        // 立即用 AI 从首条消息中提取可用信息
        mergeInfoFromContent(content, state);

        // 存入缓存
        draftCache.put(sessionId, state);

        return buildReplyFromState(state, sessionId, userId);
    }

    /**
     * 根据当前收集状态，决定是追问还是展示确认卡片
     */
    private Map<String, Object> buildReplyFromState(OrderCollectState state, Long sessionId, Long userId) {
        // 确定下一个缺失的必填字段
        String missingField = findNextMissingField(state);

        if (missingField != null) {
            // 还有缺失字段，发出纯文本追问，不再展示中间态卡片
            String askMsg = generateAskMessage(missingField, state);
            Map<String, Object> result = new HashMap<>();
            result.put("reply", askMsg);
            result.put("type", "text");
            result.put("content", null);
            return result;
        }

        // 全部信息已齐全，生成草稿卡片
        draftCache.remove(sessionId);
        try {
            // 保存草稿到数据库
            Map<String, Object> draftData = aiOrderDraftService.saveDraftFromState(
                    state, sessionId, userId
            );
            Map<String, Object> result = new HashMap<>();
            result.put("reply", "信息已收集完整！✨\n请点击下方卡片前往下单页完成支付。");
            result.put("type", "draft");
            result.put("content", draftData);
            return result;
        } catch (Exception e) {
            log.error("保存草稿失败: {}", e.getMessage(), e);
            Map<String, Object> result = new HashMap<>();
            result.put("reply", "抱歉，草稿保存失败，请重试或手动填写订单。");
            result.put("type", "text");
            result.put("content", null);
            return result;
        }
    }

    /**
     * 确定草稿中下一个需要追问的缺失必填字段
     * 优先级：取件地址 > 送达地址 > 收件人联系方式
     *
     * @return 缺失字段标识，null 表示已完整
     */
    private String findNextMissingField(OrderCollectState state) {
        if (isBlank(state.getRemark())) {
            // 这条很关键，如果不在这道拦截，用户只说"帮我下单"，它就会直接要地址而漏掉物品。
            return "remark";
        }
        if (isBlank(state.getPickupAddress())) {
            return "pickupAddress";
        }
        if (isBlank(state.getDeliveryAddress())) {
            return "deliveryAddress";
        }
        if (isBlank(state.getContactName())) {
            return "contactName";
        }
        if (isBlank(state.getContactPhone())) {
            return "contactPhone";
        }
        return null; // 全部完整
    }

    /**
     * 根据缺失字段生成友好的追问消息
     */
    private String generateAskMessage(String missingField, OrderCollectState state) {
        return switch (missingField) {
            case "remark" -> "没问题！请问您具体需要我帮忙跑腿做点什么？或者寄取什么物品呢？📦（例如：一杯奶茶、一个帮我拿的快递）";
            case "pickupAddress" -> "好的，请问取件地点在哪里呀？🏪（例如：菜鸟驿站B栋门口）";
            case "deliveryAddress" -> "收到！请问送到哪里？🏠（例如：6栋301宿舍）";
            case "contactName" -> "快完成了，请问怎么称呼您？👨‍🎓";
            case "contactPhone" -> "最后一步，请提供您的联系电话，方便跑腿员联系您送达 📱";
            default -> "请补充一下其他信息哦~";
        };
    }

    /**
     * 调用 AI 从用户输入中提取地址/联系方式等信息，并合并到已有草稿状态
     */
    private void mergeInfoFromContent(String content, OrderCollectState state) {
        try {
            String llmResponse = dashScopeClient.extractOrderFields(content, state);
            log.info("AI 字段提取响应: {}", llmResponse);

            String cleaned = llmResponse.trim()
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("```", "")
                    .trim();

            JSONObject parsed = JSON.parseObject(cleaned);

            // 合并提取到的信息（仅覆盖空字段，保留已有值）
            mergeField(state, "remark", parsed.getString("remark"));
            mergeField(state, "pickupAddress", parsed.getString("pickupAddress"));
            mergeField(state, "deliveryAddress", parsed.getString("deliveryAddress"));
            mergeField(state, "contactName", parsed.getString("contactName"));
            mergeField(state, "contactPhone", parsed.getString("contactPhone"));

            Integer serviceType = parsed.getInteger("serviceType");
            if (serviceType != null && state.getServiceType() == null) {
                state.setServiceType(serviceType);
            }

        } catch (Exception e) {
            log.warn("AI 字段提取失败，使用规则引擎降级: {}", e.getMessage());
            // 降级：规则引擎简单匹配
            fallbackMerge(content, state);
        }
    }

    /**
     * 仅在目标字段为空时才用新值覆盖（保留已有信息）
     */
    private void mergeField(OrderCollectState state, String field, String newValue) {
        if (isBlank(newValue)) return;
        switch (field) {
            case "remark"         -> { if (isBlank(state.getRemark())) state.setRemark(newValue); }
            case "pickupAddress"  -> { if (isBlank(state.getPickupAddress())) state.setPickupAddress(newValue); }
            case "deliveryAddress" -> { if (isBlank(state.getDeliveryAddress())) state.setDeliveryAddress(newValue); }
            case "contactName"    -> { if (isBlank(state.getContactName())) state.setContactName(newValue); }
            case "contactPhone"   -> { if (isBlank(state.getContactPhone())) state.setContactPhone(newValue); }
        }
    }

    /**
     * 规则引擎降级：简单关键词匹配提取地址信息
     */
    private void fallbackMerge(String content, OrderCollectState state) {
        // 尝试提取取件地址
        if (isBlank(state.getPickupAddress())) {
            String pickup = extractByKeywords(content,
                    new String[]{"从", "在", "取件地点", "取件地址", "菜鸟", "丰巢", "驿站"});
            if (!isBlank(pickup)) state.setPickupAddress(pickup);
        }
        // 尝试提取送达地址
        if (isBlank(state.getDeliveryAddress())) {
            String delivery = extractByKeywords(content,
                    new String[]{"送到", "送达", "收件地址", "送去", "宿舍", "楼", "room", "寝室"});
            if (!isBlank(delivery)) state.setDeliveryAddress(delivery);
        }
        // 尝试从内容中提取11位手机号
        if (isBlank(state.getContactPhone())) {
            String phone = extractPhone(content);
            if (!isBlank(phone)) state.setContactPhone(phone);
        }
    }

    /**
     * 构建部分信息的卡片（追问时展示已收集信息，让用户明确进度）
     * 返回格式：{ fields: [{label, value},...], question: "追问语" }
     * 与前端 ask-card 组件的渲染数据结构保持一致
     *
     * @param state   当前草稿收集状态
     * @param question 本轮追问的文字（展示在卡片底部 tip 区域）
     */
    private Map<String, Object> buildPartialDraftCard(OrderCollectState state, String question) {
        // 构建 fields 数组，前端遍历展示各字段的收集进度
        java.util.List<Map<String, Object>> fields = new java.util.ArrayList<>();

        // 物品信息
        Map<String, Object> f0 = new HashMap<>();
        f0.put("label", "物品信息");
        f0.put("value", state.getRemark() != null ? state.getRemark() : "");
        fields.add(f0);

        // 取件地址
        Map<String, Object> f1 = new HashMap<>();
        f1.put("label", "取件地址");
        f1.put("value", state.getPickupAddress() != null ? state.getPickupAddress() : "");
        fields.add(f1);

        // 送达地址
        Map<String, Object> f2 = new HashMap<>();
        f2.put("label", "送达地址");
        f2.put("value", state.getDeliveryAddress() != null ? state.getDeliveryAddress() : "");
        fields.add(f2);

        // 联系电话
        Map<String, Object> f3 = new HashMap<>();
        f3.put("label", "联系电话");
        f3.put("value", state.getContactPhone() != null ? state.getContactPhone() : "");
        fields.add(f3);

        Map<String, Object> f4 = new HashMap<>();
        f4.put("label", "收件人");
        f4.put("value", state.getContactName() != null ? state.getContactName() : "");
        fields.add(f4);

        Map<String, Object> card = new HashMap<>();
        card.put("fields", fields);
        card.put("question", question != null ? question : "请补充上述信息");
        card.put("isPartial", true); // 标识为部分信息，前端不展示"确认下单"按钮
        return card;
    }

    // ===== 私有辅助方法 =====

    /**
     * 意图识别：根据关键词判断用户意图
     */
    private IntentResult detectIntent(String content, String orderId) {
        // 优先判断下单意图（防止"帮我查订单"被误判为下单）
        boolean hasOrderCreate = containsAny(content, ORDER_CREATE_KEYWORDS)
                && !containsAny(content, new String[]{"查", "状态", "进度", "到哪"});
        if (hasOrderCreate) {
            return IntentResult.ORDER_CREATE;
        }
        // 判断订单查询意图
        if (orderId != null || containsAny(content, ORDER_QUERY_KEYWORDS)) {
            return IntentResult.ORDER_QUERY;
        }
        return IntentResult.CONSULT;
    }

    /**
     * 根据识别意图分发处理
     */
    private Map<String, Object> handleIntent(IntentResult intent, String content,
                                              Long sessionId, Long userId, String orderId) {
        return switch (intent) {
            case ORDER_QUERY  -> handleOrderQuery(content, orderId);
            case ORDER_CREATE -> handleOrderCreate(content, sessionId, userId);
            case CONSULT      -> handleConsult(content);
        };
    }

    /**
     * 处理订单查询意图
     */
    private Map<String, Object> handleOrderQuery(String content, String orderId) {
        Long targetOrderId = null;
        if (orderId != null && !orderId.isEmpty()) {
            try { targetOrderId = Long.parseLong(orderId); } catch (NumberFormatException ignored) {}
        }

        if (targetOrderId == null) {
            String extracted = content.replaceAll(".*?(\\d{6,}).*", "$1");
            try { targetOrderId = Long.parseLong(extracted); } catch (NumberFormatException ignored) {}
        }

        if (targetOrderId != null) {
            Orders order = orderService.getById(targetOrderId);
            if (order != null) {
                Map<String, Object> orderCard = buildOrderCard(order);
                Map<String, Object> result = new HashMap<>();
                result.put("reply", "已为您找到该订单，当前状态：" + getStatusText(order.getStatus()));
                result.put("type", "order");
                result.put("content", orderCard);
                return result;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("reply", "抱歉，未查询到相关订单信息。请确认订单号是否正确，或前往「我的订单」页面查看。");
        result.put("type", "text");
        result.put("content", null);
        return result;
    }

    /**
     * 处理通用咨询意图 — 优先调用通义千问，失败时降级到规则回复
     */
    private Map<String, Object> handleConsult(String content) {
        String reply;
        try {
            reply = dashScopeClient.consultAnswer(content);
            log.info("通义千问咨询回复成功");
        } catch (Exception e) {
            log.warn("通义千问调用失败，降级到规则回复: {}", e.getMessage());
            reply = generateConsultReply(content);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("reply", reply);
        result.put("type", "text");
        result.put("content", null);
        return result;
    }

    /**
     * 持久化 AI 回复消息到数据库
     */
    private void persistReply(Long sessionId, Map<String, Object> replyData) {
        String replyType = (String) replyData.get("type");
        Object replyContent = replyData.get("content");
        String replyText = (String) replyData.get("reply");

        JSONObject meta = new JSONObject();
        meta.put("type", replyType);
        if (replyContent != null) {
            meta.put("content", replyContent);
        }
        saveMessage(sessionId, 2, replyText, replyType, meta.toJSONString());
    }

    /**
     * 咨询问题的规则回复引擎（兜底）
     */
    private String generateConsultReply(String content) {
        String lowerContent = content.toLowerCase();

        if (containsAny(lowerContent, new String[]{"你好", "hello", "hi", "嗨", "在吗"})) {
            return "您好！我是您的智能跑腿助手 🤖，可以帮您查询订单、下跑腿单、解答问题，请问有什么需要帮助的吗？";
        }
        if (containsAny(lowerContent, new String[]{"收费", "价格", "多少钱", "费用", "怎么收"})) {
            return "平台收费根据距离和服务类型计算，基础起步价从 3 元起，具体费用在下单时系统会自动估算，欢迎先体验！";
        }
        if (containsAny(lowerContent, new String[]{"多久", "时间", "几分钟", "什么时候"})) {
            return "正常情况下，校内跑腿 15~30 分钟可送达，高峰期可能稍有延迟，请您耐心等待。";
        }
        if (containsAny(lowerContent, new String[]{"取消", "退款", "退钱"})) {
            return "订单在「待接单」状态下可免费取消；已接单后取消可能产生费用，请前往订单详情页操作取消。";
        }
        if (containsAny(lowerContent, new String[]{"投诉", "差评", "举报", "问题"})) {
            return "非常抱歉给您带来不好的体验！请前往「订单详情」→「投诉建议」提交反馈，我们会尽快处理。";
        }

        return "感谢您的提问！您可以告诉我具体需求，比如「帮我取一下菜鸟驿站的快递送到宿舍」或「查一下我的订单」，我来帮您处理 😊";
    }

    /**
     * 保存消息记录到数据库
     */
    private void saveMessage(Long sessionId, int role, String content, String type, String metaJson) {
        AiMessage msg = new AiMessage();
        msg.setSessionId(sessionId);
        msg.setRole(role);
        msg.setContent(content != null ? content : "");
        msg.setMetaJson(metaJson);
        msg.setCreatedAt(LocalDateTime.now());
        aiMessageService.save(msg);
    }

    /**
     * 构建订单卡片 Map，供前端渲染用
     */
    private Map<String, Object> buildOrderCard(Orders order) {
        Map<String, Object> card = new HashMap<>();
        card.put("id", order.getId().toString());
        card.put("orderNo", "DD" + order.getId());
        card.put("status", order.getStatus());
        card.put("statusText", getStatusText(order.getStatus()));
        card.put("serviceType", order.getServiceType());
        card.put("totalAmount", order.getTotalAmount());
        card.put("createTime", order.getCreateTime());

        String desc = switch (order.getServiceType() != null ? order.getServiceType() : 3) {
            case 1 -> "帮我买";
            case 2 -> "取快递";
            default -> "跑腿服务";
        };
        if (order.getRemark() != null && !order.getRemark().isEmpty()) {
            desc += " · " + order.getRemark();
        }
        card.put("description", desc);
        return card;
    }

    /**
     * 获取订单状态文本描述
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 1 -> "待接单";
            case 2 -> "已接单";
            case 3 -> "配送中";
            case 4 -> "已完成";
            case 5 -> "已取消";
            default -> "未知状态";
        };
    }

    /**
     * 判断文本中是否包含任意关键词
     */
    private boolean containsAny(String text, String[] keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    /**
     * 用关键词前缀提取地址信息（关键词后取20字）
     */
    private String extractByKeywords(String content, String[] keywords) {
        for (String kw : keywords) {
            int idx = content.indexOf(kw);
            if (idx >= 0) {
                int start = idx + kw.length();
                int end = Math.min(start + 20, content.length());
                String candidate = content.substring(start, end).trim();
                candidate = candidate.replaceAll("[，。！？,!? ].*", "");
                if (!candidate.isEmpty()) return candidate;
            }
        }
        return null;
    }

    /**
     * 从文本中提取11位手机号
     */
    private String extractPhone(String content) {
        java.util.regex.Matcher m =
                java.util.regex.Pattern.compile("1[3-9]\\d{9}").matcher(content);
        return m.find() ? m.group() : null;
    }

    /**
     * 判断字符串是否为空（null 或 blank），同时过滤掉 AI 可能产生的占位符
     */
    private boolean isBlank(String s) {
        if (s == null) return true;
        String trimmed = s.trim();
        return trimmed.isEmpty() || 
               trimmed.equals("未知") || 
               trimmed.equals("未知地点") || 
               trimmed.equals("未知手机号") ||
               trimmed.equals("null");
    }

    // ===== 内部数据结构 =====

    /**
     * 订单信息收集状态（会话级草稿，存于内存缓存）
     */
    @Data
    public static class OrderCollectState {
        /** 服务类型：1=帮我买, 2=取快递, 3=其他 */
        private Integer serviceType;
        /** 取件地址 */
        private String pickupAddress;
        /** 送达地址 */
        private String deliveryAddress;
        /** 收件人姓名（可选） */
        private String contactName;
        /** 收件人联系电话（必填） */
        private String contactPhone;
        /** 原始备注 */
        private String remark;
    }

    /**
     * 意图枚举
     */
    private enum IntentResult {
        ORDER_QUERY,   // 查询订单
        ORDER_CREATE,  // 创建跑腿/下单
        CONSULT        // 通用咨询
    }
}
