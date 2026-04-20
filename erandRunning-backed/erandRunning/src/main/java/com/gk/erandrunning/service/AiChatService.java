package com.gk.erandrunning.service;

import java.util.Map;

/**
 * AI 智能聊天核心 Service
 */
public interface AiChatService {

    /**
     * 处理用户聊天请求，返回 AI 回复
     *
     * @param userId    当前登录用户ID
     * @param sessionId 会话ID（必须存在）
     * @param content   用户输入内容
     * @param orderId   上下文订单ID（可为 null）
     * @return 包含 reply / type / content 的回复 Map
     */
    Map<String, Object> chat(Long userId, Long sessionId, String content, String orderId);
}
