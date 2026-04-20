package com.gk.erandrunning.controller;

import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.OrderChatMessage;
import com.gk.erandrunning.entity.Orders;
import com.gk.erandrunning.service.OrderChatService;
import com.gk.erandrunning.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 聊天管理控制器
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private OrderChatService chatService;

    @Autowired
    private OrderService orderService;

    /**
     * 发送订单聊天消息
     */
    @PostMapping("/send")
    public Result sendMessage(@RequestBody OrderChatMessage message) {
        // 自动识别对方 ID (toUserId)
        if (message.getOrderId() != null) {
            Orders order = orderService.getById(message.getOrderId());
            if (order != null) {
                Long toUserId = message.getFromUserId().equals(order.getUserId()) ? order.getRunnerId() : order.getUserId();
                message.setToUserId(toUserId);
            }
        }
        
        message.setIsRead(0);
        if (message.getCreatedAt() == null) {
            message.setCreatedAt(java.time.LocalDateTime.now());
        }
        boolean saved = chatService.save(message);
        return saved ? Result.success(message) : Result.error("发送失败");
    }

    /**
     * 获取订单聊天历史记录
     */
    @GetMapping("/history")
    public Result getHistory(@RequestParam Long orderId) {
        List<OrderChatMessage> history = chatService.getHistory(orderId);
        return Result.success(history);
    }

    /**
     * 获取当前用户的相关会话列表
     * @param userId 后端通常可以从 Token 获取，由于演示暂且从 Param 获取或通过 ID 识别
     */
    @GetMapping("/sessions")
    public Result getSessions(@RequestParam(required = false) Long userId, @RequestParam(required = false) String role) {
        List<OrderChatMessage> sessions = chatService.getSessions(userId, role);
        return Result.success(sessions);
    }

    /**
     * 标记某订单消息为已读
     */
    @PostMapping("/read")
    public Result readMessages(@RequestParam Long orderId, @RequestParam Long userId) {
        chatService.markAsRead(orderId, userId);
        return Result.success();
    }

    /**
     * 获取用户总未读数
     */
    @GetMapping("/unread/count")
    public Result unreadCount(@RequestParam Long userId) {
        Integer count = chatService.getTotalUnreadCount(userId);
        return Result.success(count);
    }

    /**
     * 删除订单会话的所有消息
     */
    @DeleteMapping("/session/{orderId}")
    public Result deleteSession(@PathVariable Long orderId) {
        chatService.deleteSession(orderId);
        return Result.success("删除成功");
    }
}
