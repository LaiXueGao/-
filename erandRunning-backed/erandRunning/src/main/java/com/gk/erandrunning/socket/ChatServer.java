package com.gk.erandrunning.socket;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.gk.erandrunning.common.SpringContextUtils;
import com.gk.erandrunning.entity.OrderChatMessage;
import com.gk.erandrunning.service.OrderChatService;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天室WebSocket服务端
 * 路径示例：ws://localhost:8080/chat/{orderId}/{userId}
 */
@ServerEndpoint("/chat/{orderId}/{userId}")
@Component
@Slf4j
public class ChatServer {

    // 存储所有的在线连接：Map<orderId, Map<userId, ChatServer>>
    private static final Map<String, Map<String, ChatServer>> sessionPool = new ConcurrentHashMap<>();
    
    private Session session;
    private String orderId;
    private String userId;

    @OnOpen
    public void onOpen(Session session, @PathParam("orderId") String orderId, @PathParam("userId") String userId) {
        this.session = session;
        this.orderId = orderId;
        this.userId = userId;

        sessionPool.computeIfAbsent(orderId, k -> new ConcurrentHashMap<>()).put(userId, this);
        log.info("【WebSocket】新连接建立 - 订单ID: {}, 用户ID: {}, 当前在线人数: {}", orderId, userId, getOnlineCount(orderId));
    }

    @OnClose
    public void onClose() {
        if (sessionPool.containsKey(orderId)) {
            sessionPool.get(orderId).remove(userId);
            if (sessionPool.get(orderId).isEmpty()) {
                sessionPool.remove(orderId);
            }
        }
        log.info("【WebSocket】连接断开 - 订单ID: {}, 用户ID: {}", orderId, userId);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("【WebSocket】收到消息 - 来自用户 {}: {}", userId, message);
        
        try {
            JSONObject msgObj = JSON.parseObject(message);
            
            // 消息持久化
            saveMessage(msgObj);
            
            // 将消息转发给同一订单下的其他参与者
            sendMessageToOrderParticipants(orderId, userId, message);
        } catch (Exception e) {
            log.error("【WebSocket】消息处理异常", e);
        }
    }

    private void saveMessage(JSONObject msgObj) {
        try {
            OrderChatService chatService = SpringContextUtils.getBean(OrderChatService.class);
            OrderChatMessage chatMsg = new OrderChatMessage();
            chatMsg.setOrderId(Long.valueOf(orderId));
            chatMsg.setFromUserId(Long.valueOf(userId));
            chatMsg.setContent(msgObj.getString("content"));
            chatMsg.setMsgType(msgObj.getString("type"));
            chatMsg.setCreatedAt(java.time.LocalDateTime.now());
            chatService.save(chatMsg);
            log.info("【WebSocket】消息已存入数据库");
        } catch (Exception e) {
            log.error("【WebSocket】消息持久化失败", e);
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("【WebSocket】错误: {}", error.getMessage());
    }

    /**
     * 发送文本消息给同一订单下的其他人
     */
    private void sendMessageToOrderParticipants(String orderId, String fromUserId, String message) {
        Map<String, ChatServer> participants = sessionPool.get(orderId);
        if (participants != null) {
            participants.forEach((toUserId, server) -> {
                // 不发回给自己
                if (!toUserId.equals(fromUserId)) {
                    try {
                        server.session.getBasicRemote().sendText(message);
                        log.info("【WebSocket】转发消息: 从 {} 到 {}", fromUserId, toUserId);
                    } catch (IOException e) {
                        log.error("【WebSocket】转发失败", e);
                    }
                }
            });
        }
    }

    private int getOnlineCount(String orderId) {
        Map<String, ChatServer> participants = sessionPool.get(orderId);
        return participants == null ? 0 : participants.size();
    }
}
