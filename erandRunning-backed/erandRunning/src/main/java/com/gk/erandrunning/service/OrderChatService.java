package com.gk.erandrunning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gk.erandrunning.entity.OrderChatMessage;
import java.util.List;

public interface OrderChatService extends IService<OrderChatMessage> {
    List<OrderChatMessage> getHistory(Long orderId);
    List<OrderChatMessage> getSessions(Long userId, String role);
    void markAsRead(Long orderId, Long userId);
    Integer getTotalUnreadCount(Long userId);
    void deleteSession(Long orderId);
}
