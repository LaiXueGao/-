package com.gk.erandrunning.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.config.DashScopeClient;
import com.gk.erandrunning.entity.AiOrderDraft;
import com.gk.erandrunning.entity.Orders;
import com.gk.erandrunning.mapper.AiOrderDraftMapper;
import com.gk.erandrunning.service.AiOrderDraftService;
import com.gk.erandrunning.service.OrderService;
import com.gk.erandrunning.service.impl.AiChatServiceImpl.OrderCollectState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * AI 订单草稿 Service 实现
 *
 * 职责：
 * 1. generateDraft - 旧接口，直接从自然语言一次性生成草稿（调用 AI 直接解析）
 * 2. saveDraftFromState - 新接口，从多轮收集完成的 OrderCollectState 保存草稿
 * 3. confirmOrder - 将草稿转换为真实订单
 */
@Slf4j
@Service
public class AiOrderDraftServiceImpl extends ServiceImpl<AiOrderDraftMapper, AiOrderDraft>
        implements AiOrderDraftService {

    @Autowired
    private DashScopeClient dashScopeClient;

    @Autowired
    private OrderService orderService;

    // ===== 实现一：从多轮收集状态创建草稿（新接口，主流程） =====

    @Override
    public Map<String, Object> saveDraftFromState(OrderCollectState state, Long sessionId, Long userId) {
        // 构建草稿实体
        AiOrderDraft draft = new AiOrderDraft();
        draft.setUserId(userId);
        draft.setSessionId(sessionId);
        draft.setStatus(0); // 0:未完成（等待用户确认）
        draft.setCreatedAt(LocalDateTime.now());
        draft.setUpdatedAt(LocalDateTime.now());
        draft.setEstimatedAmount(BigDecimal.ZERO);
        draft.setRemark(state.getRemark());

        // 服务类型兜底
        int serviceType = state.getServiceType() != null ? state.getServiceType() : 3;
        draft.setServiceType(serviceType);

        // 构建取件地址 JSON
        Map<String, String> pickupMap = new HashMap<>();
        pickupMap.put("detailAddress", state.getPickupAddress() != null ? state.getPickupAddress() : "");
        pickupMap.put("contactName", "");
        pickupMap.put("contactPhone", "");
        draft.setPickupAddressJson(JSON.toJSONString(pickupMap));

        // 构建送达地址 JSON（包含用户联系方式）
        Map<String, String> deliveryMap = new HashMap<>();
        deliveryMap.put("detailAddress", state.getDeliveryAddress() != null ? state.getDeliveryAddress() : "");
        deliveryMap.put("contactName", state.getContactName() != null ? state.getContactName() : "");
        deliveryMap.put("contactPhone", state.getContactPhone() != null ? state.getContactPhone() : "");
        draft.setDeliveryAddressJson(JSON.toJSONString(deliveryMap));

        // 保存草稿
        save(draft);
        log.info("多轮收集草稿保存成功，draftId={}, userId={}", draft.getId(), userId);

        // 构建返回给前端的确认卡片数据
        Map<String, Object> result = new HashMap<>();
        result.put("draftId", draft.getId());
        result.put("serviceType", serviceType);
        result.put("serviceTypeName", getServiceTypeName(serviceType));
        result.put("pickupAddress", state.getPickupAddress());
        result.put("deliveryAddress", state.getDeliveryAddress());
        result.put("contactName", state.getContactName() != null ? state.getContactName() : "");
        result.put("contactPhone", state.getContactPhone());
        result.put("remark", state.getRemark() != null ? state.getRemark() : "");
        result.put("estimatedAmount", draft.getEstimatedAmount());
        result.put("status", draft.getStatus());
        result.put("isPartial", false); // 信息完整，前端展示"确认下单"按钮
        return result;
    }

    // ===== 实现二：确认草稿 → 创建真实订单 =====

    @Override
    @Transactional
    public Long confirmOrder(Long draftId, Long userId) {
        // 1. 查询并校验草稿归属
        AiOrderDraft draft = getById(draftId);
        if (draft == null) {
            throw new RuntimeException("草稿不存在，draftId=" + draftId);
        }
        if (!draft.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该草稿");
        }
        if (draft.getStatus() != 0) {
            throw new RuntimeException("草稿已处理，当前状态：" + draft.getStatus());
        }

        // 2. 创建真实订单
        Orders order = new Orders();
        order.setUserId(userId);
        order.setServiceType(draft.getServiceType());
        order.setStatus(1); // 1:待接单
        order.setPickupAddressJson(draft.getPickupAddressJson());
        order.setDeliveryAddressJson(draft.getDeliveryAddressJson());
        order.setRemark(draft.getRemark());
        order.setTotalAmount(draft.getEstimatedAmount() != null ? draft.getEstimatedAmount() : BigDecimal.ZERO);
        order.setBaseFee(draft.getEstimatedAmount() != null ? draft.getEstimatedAmount() : BigDecimal.ZERO);
        order.setCouponDiscount(BigDecimal.ZERO);
        order.setCreateTime(LocalDateTime.now());

        orderService.save(order);
        log.info("AI 草稿确认下单成功，orderId={}, draftId={}, userId={}", order.getId(), draftId, userId);

        // 3. 更新草稿状态为「已生成订单」
        draft.setStatus(2);
        draft.setGeneratedOrderId(order.getId());
        draft.setUpdatedAt(LocalDateTime.now());
        updateById(draft);

        return order.getId();
    }

    // ===== 实现三：旧接口兼容（直接从自然语言一次性生成草稿） =====

    @Override
    public Map<String, Object> generateDraft(String content, Long sessionId, Long userId) {
        // 调用通义千问 API 解析自然语言
        Map<String, Object> parsed = parseWithLlm(content);

        AiOrderDraft draft = new AiOrderDraft();
        draft.setUserId(userId);
        draft.setSessionId(sessionId);
        draft.setStatus(0);
        draft.setCreatedAt(LocalDateTime.now());
        draft.setUpdatedAt(LocalDateTime.now());
        draft.setEstimatedAmount(BigDecimal.ZERO);

        // 服务类型：优先使用大模型返回值，兜底用关键词判断
        Integer serviceType = (Integer) parsed.get("serviceType");
        if (serviceType == null) {
            String lower = content.toLowerCase();
            if (lower.contains("快递") || lower.contains("取件") || lower.contains("菜鸟") || lower.contains("丰巢")) {
                serviceType = 2;
            } else if (lower.contains("买") || lower.contains("购")) {
                serviceType = 1;
            } else {
                serviceType = 3;
            }
        }
        draft.setServiceType(serviceType);

        if (parsed.containsKey("pickupAddress")) {
            draft.setPickupAddressJson(JSON.toJSONString(parsed.get("pickupAddress")));
        }
        if (parsed.containsKey("deliveryAddress")) {
            draft.setDeliveryAddressJson(JSON.toJSONString(parsed.get("deliveryAddress")));
        }
        draft.setRemark(content);

        save(draft);
        log.info("AI 生成订单草稿成功，draftId={}, userId={}", draft.getId(), userId);

        Map<String, Object> result = new HashMap<>();
        result.put("draftId", draft.getId());
        result.put("serviceType", draft.getServiceType());
        result.put("pickupAddress", parsed.getOrDefault("pickupAddress", new HashMap<>()));
        result.put("deliveryAddress", parsed.getOrDefault("deliveryAddress", new HashMap<>()));
        result.put("remark", content);
        result.put("estimatedAmount", draft.getEstimatedAmount());
        result.put("status", draft.getStatus());
        return result;
    }

    // ===== 私有辅助方法 =====

    /**
     * 调用通义千问 API 将用户自然语言解析为结构化地址信息（旧接口用）
     */
    private Map<String, Object> parseWithLlm(String content) {
        try {
            String llmResponse = dashScopeClient.extractJson(content);
            log.info("大模型解析草稿响应: {}", llmResponse);

            String cleaned = llmResponse.trim()
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("```", "")
                    .trim();

            JSONObject parsed = JSON.parseObject(cleaned);
            Map<String, Object> result = new HashMap<>();

            result.put("serviceType", parsed.getInteger("serviceType"));

            JSONObject pickup = parsed.getJSONObject("pickupAddress");
            if (pickup != null) {
                Map<String, String> pickupMap = new HashMap<>();
                pickupMap.put("detailAddress", pickup.getString("detailAddress") != null ? pickup.getString("detailAddress") : "");
                pickupMap.put("contactName", pickup.getString("contactName") != null ? pickup.getString("contactName") : "");
                pickupMap.put("contactPhone", pickup.getString("contactPhone") != null ? pickup.getString("contactPhone") : "");
                result.put("pickupAddress", pickupMap);
            }

            JSONObject delivery = parsed.getJSONObject("deliveryAddress");
            if (delivery != null) {
                Map<String, String> deliveryMap = new HashMap<>();
                deliveryMap.put("detailAddress", delivery.getString("detailAddress") != null ? delivery.getString("detailAddress") : "");
                deliveryMap.put("contactName", delivery.getString("contactName") != null ? delivery.getString("contactName") : "");
                deliveryMap.put("contactPhone", delivery.getString("contactPhone") != null ? delivery.getString("contactPhone") : "");
                result.put("deliveryAddress", deliveryMap);
            }

            return result;

        } catch (Exception e) {
            log.warn("大模型解析失败，降级使用规则引擎: {}", e.getMessage());
            return fallbackRulesParse(content);
        }
    }

    /**
     * 降级规则引擎（当大模型调用失败时使用）
     */
    private Map<String, Object> fallbackRulesParse(String content) {
        Map<String, Object> result = new HashMap<>();

        Map<String, String> pickupAddress = new HashMap<>();
        String pickupLoc = extractLocation(content, new String[]{"从", "在", "取件地点", "取件地址", "取件点", "快递驿站", "驿站", "菜鸟", "丰巢"});
        pickupAddress.put("detailAddress", pickupLoc != null ? pickupLoc : "");
        pickupAddress.put("contactName", "");
        pickupAddress.put("contactPhone", "");
        result.put("pickupAddress", pickupAddress);

        Map<String, String> deliveryAddress = new HashMap<>();
        String deliveryLoc = extractLocation(content, new String[]{"送到", "送达", "收件地址", "送去", "宿舍", "楼"});
        deliveryAddress.put("detailAddress", deliveryLoc != null ? deliveryLoc : "");
        deliveryAddress.put("contactName", "");
        deliveryAddress.put("contactPhone", "");
        result.put("deliveryAddress", deliveryAddress);

        return result;
    }

    private String extractLocation(String content, String[] keywords) {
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

    private String getServiceTypeName(int serviceType) {
        return switch (serviceType) {
            case 1 -> "帮我买";
            case 2 -> "取快递";
            default -> "跑腿服务";
        };
    }
}
