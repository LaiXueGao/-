package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.AiMessage;
import com.gk.erandrunning.entity.AiSession;
import com.gk.erandrunning.service.AiChatService;
import com.gk.erandrunning.service.AiMessageService;
import com.gk.erandrunning.service.AiOrderDraftService;
import com.gk.erandrunning.service.AiSessionService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 智能体 Controller
 *
 * 提供以下 4 个端点：
 *   POST /api/ai/session              - 创建/初始化会话
 *   POST /api/ai/chat                 - 发送消息（核心对话接口）
 *   GET  /api/ai/session/{id}/messages - 获取会话历史消息
 *   POST /api/ai/order/draft          - 独立调用草稿生成接口（可选）
 */
@Slf4j
@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiSessionService aiSessionService;

    @Autowired
    private AiMessageService aiMessageService;

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private AiOrderDraftService aiOrderDraftService;

    /** 日期格式化器 */
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // =========================================================
    // 辅助：从 JWT Token 中提取当前用户ID
    // =========================================================
    private Long getUserId(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            auth = auth.substring(7);
        }
        return ((Integer) JwtUtils.parseJWT(auth).get("id")).longValue();
    }

    // =========================================================
    // 1. POST /api/ai/session — 创建会话
    // =========================================================

    /**
     * 初始化一个持久化聊天会话并返回 sessionId
     *
     * Request Body:
     * {
     *   "userId": "string（可选，若不传则从 token 中解析）"
     * }
     */
    @PostMapping("/session")
    public Result<Map<String, Object>> createSession(@RequestBody(required = false) Map<String, Object> body,
                                                      HttpServletRequest request) {
        Long userId = getUserId(request);
        AiSession session = aiSessionService.createSession(userId);
        log.info("创建 AI 会话，userId={}, sessionId={}", userId, session.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", session.getId().toString());
        return Result.success(data);
    }

    // =========================================================
    // 2. POST /api/ai/chat — 发送消息（核心对话接口）
    // =========================================================

    /**
     * 处理用户聊天请求，返回 AI 智能回复
     *
     * Request Body:
     * {
     *   "sessionId": "string",
     *   "content": "string",
     *   "context": { "orderId": "string" },
     *   "type": "text"
     * }
     *
     * Response data:
     * {
     *   "reply": "string",
     *   "type": "text|order|draft",
     *   "content": {}
     * }
     */
    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@RequestBody Map<String, Object> body,
                                             HttpServletRequest request) {
        Long userId = getUserId(request);

        // 解析请求参数
        String sessionIdStr = (String) body.get("sessionId");
        String content = (String) body.get("content");

        if (sessionIdStr == null || sessionIdStr.trim().isEmpty()) {
            return Result.error("sessionId 不能为空");
        }
        if (content == null || content.trim().isEmpty()) {
            return Result.error("消息内容不能为空");
        }

        Long sessionId;
        try {
            sessionId = Long.parseLong(sessionIdStr.trim());
        } catch (NumberFormatException e) {
            return Result.error("sessionId 格式无效");
        }

        // 解析上下文订单ID（可选）
        String orderId = null;
        Object contextObj = body.get("context");
        if (contextObj instanceof Map<?, ?> ctx) {
            Object orderIdObj = ctx.get("orderId");
            if (orderIdObj != null) {
                orderId = orderIdObj.toString();
            }
        }

        log.info("AI 聊天请求，userId={}, sessionId={}, content={}", userId, sessionId, content);

        try {
            Map<String, Object> replyData = aiChatService.chat(userId, sessionId, content, orderId);
            return Result.success(replyData);
        } catch (RuntimeException e) {
            log.error("AI 聊天处理异常: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    // =========================================================
    // 3. GET /api/ai/session/{sessionId}/messages — 历史记录
    // =========================================================

    /**
     * 分页拉取指定会话的历史对话记录
     *
     * Query Params:
     *   page (default 1)
     *   size (default 20)
     *
     * Response data:
     * {
     *   "total": 15,
     *   "records": [...]
     * }
     */
    @GetMapping("/session/{sessionId}/messages")
    public Result<Map<String, Object>> getMessages(@PathVariable Long sessionId,
                                                    @RequestParam(defaultValue = "1") Integer page,
                                                    @RequestParam(defaultValue = "20") Integer size,
                                                    HttpServletRequest request) {
        Long userId = getUserId(request);

        // 校验会话归属
        AiSession session = aiSessionService.getById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            return Result.error("会话不存在或无权访问");
        }

        // 分页查询消息，按时间正序
        Page<AiMessage> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<AiMessage>()
                .eq(AiMessage::getSessionId, sessionId)
                .orderByAsc(AiMessage::getCreatedAt);

        Page<AiMessage> result = aiMessageService.page(pageParam, wrapper);
        List<AiMessage> records = result.getRecords();

        // 转换为 API 协议格式
        List<Map<String, Object>> recordList = new ArrayList<>();
        for (AiMessage msg : records) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", msg.getId().toString());
            // role=1 为用户，role=2 为 AI
            item.put("isMe", msg.getRole() == 1);
            item.put("createTime", msg.getCreatedAt() != null ? msg.getCreatedAt().format(DTF) : "");

            // 解析 metaJson 确定消息类型和内容
            if (msg.getMetaJson() != null && !msg.getMetaJson().isEmpty()) {
                try {
                    JSONObject meta = JSON.parseObject(msg.getMetaJson());
                    String type = meta.getString("type");
                    item.put("type", type != null ? type : "text");

                    Object contentObj = meta.get("content");
                    if (contentObj != null) {
                        // 非纯文本消息：前端渲染卡片/草稿
                        item.put("content", contentObj);
                    } else {
                        item.put("content", msg.getContent());
                    }
                } catch (Exception e) {
                    item.put("type", "text");
                    item.put("content", msg.getContent());
                }
            } else {
                item.put("type", "text");
                item.put("content", msg.getContent());
            }

            recordList.add(item);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("total", result.getTotal());
        data.put("records", recordList);
        return Result.success(data);
    }

    // =========================================================
    // 4. POST /api/ai/order/draft — 独立草稿生成接口（可选）
    // =========================================================

    /**
     * 使用自然语言生成订单草稿（可选，chat 接口已整合此能力）
     *
     * Request Body:
     * {
     *   "content": "string（用户自然语言指令）"
     * }
     */
    @PostMapping("/order/draft")
    public Result<Map<String, Object>> generateOrderDraft(@RequestBody Map<String, Object> body,
                                                           HttpServletRequest request) {
        Long userId = getUserId(request);
        String content = (String) body.get("content");

        if (content == null || content.trim().isEmpty()) {
            return Result.error("content 不能为空");
        }

        log.info("独立草稿生成请求，userId={}, content={}", userId, content);

        try {
            Map<String, Object> draftData = aiOrderDraftService.generateDraft(content, null, userId);
            return Result.success(draftData);
        } catch (Exception e) {
            log.error("草稿生成失败: {}", e.getMessage(), e);
            return Result.error("草稿生成失败：" + e.getMessage());
        }
    }

    // =========================================================
    // 5. POST /api/ai/order/confirm — 确认草稿下单（新接口）
    // =========================================================

    /**
     * 用户在 AI 聊天界面点击「确认下单」按钮后调用此接口
     * 将草稿转换为真实订单并返回订单ID
     *
     * Request Body:
     * {
     *   "draftId": "string（草稿ID）"
     * }
     *
     * Response data:
     * {
     *   "orderId": "string"
     * }
     */
    @PostMapping("/order/confirm")
    public Result<Map<String, Object>> confirmOrder(@RequestBody Map<String, Object> body,
                                                    HttpServletRequest request) {
        Long userId = getUserId(request);

        Object draftIdObj = body.get("draftId");
        if (draftIdObj == null) {
            return Result.error("draftId 不能为空");
        }

        Long draftId;
        try {
            draftId = Long.parseLong(draftIdObj.toString());
        } catch (NumberFormatException e) {
            return Result.error("draftId 格式无效");
        }

        log.info("AI 草稿确认下单，userId={}, draftId={}", userId, draftId);

        try {
            Long orderId = aiOrderDraftService.confirmOrder(draftId, userId);
            Map<String, Object> data = new HashMap<>();
            data.put("orderId", orderId.toString());
            data.put("message", "下单成功！骑手正在抢单中，请耐心等待 🎉");
            return Result.success(data);
        } catch (Exception e) {
            log.error("草稿确认下单失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
}
