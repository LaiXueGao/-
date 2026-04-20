package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.OrderChatMessage;
import com.gk.erandrunning.entity.Orders;
import com.gk.erandrunning.entity.User;
import com.gk.erandrunning.mapper.OrderChatMessageMapper;
import com.gk.erandrunning.service.OrderChatService;
import com.gk.erandrunning.service.OrderService;
import com.gk.erandrunning.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderChatServiceImpl extends ServiceImpl<OrderChatMessageMapper, OrderChatMessage> implements OrderChatService {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Override
    public List<OrderChatMessage> getHistory(Long orderId) {
        LambdaQueryWrapper<OrderChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderChatMessage::getOrderId, orderId)
                .orderByAsc(OrderChatMessage::getCreatedAt);
        return list(wrapper);
    }

    @Override
    public List<OrderChatMessage> getSessions(Long userId, String role) {
        // 1. 查找当前用户作为【顾客】或【骑手】参与的所有订单 ID
        LambdaQueryWrapper<Orders> orderWrapper = new LambdaQueryWrapper<>();
        if ("delivery".equals(role)) {
            // 骑手模式：只看我接的单
            orderWrapper.eq(Orders::getRunnerId, userId);
        } else if ("user".equals(role)) {
            // 用户模式：只看我下的单
            orderWrapper.eq(Orders::getUserId, userId);
        } else {
            // 兼容逻辑：均查看
            orderWrapper.eq(Orders::getUserId, userId).or().eq(Orders::getRunnerId, userId);
        }
        
        List<Orders> relevantOrders = orderService.list(orderWrapper);
        
        if (relevantOrders.isEmpty()) return new ArrayList<>();
        
        List<Long> orderIds = relevantOrders.stream().map(Orders::getId).collect(Collectors.toList());
        Map<Long, Orders> orderMap = relevantOrders.stream().collect(Collectors.toMap(Orders::getId, o -> o));

        // 2. 获取这些订单的所有消息，并按时间倒序
        List<OrderChatMessage> allMessages = list(new LambdaQueryWrapper<OrderChatMessage>()
                .in(OrderChatMessage::getOrderId, orderIds)
                .orderByDesc(OrderChatMessage::getCreatedAt));

        // 3. 统计每个订单的未读数（即 toUserId == userId 且 isRead == 0）
        Map<Long, Long> unreadCounts = allMessages.stream()
                .filter(m -> userId.equals(m.getToUserId()) && (m.getIsRead() == null || m.getIsRead() == 0))
                .collect(Collectors.groupingBy(OrderChatMessage::getOrderId, Collectors.counting()));

        // 4. 按 orderId 分组取最新的一条
        Map<Long, OrderChatMessage> latestPerOrder = allMessages.stream()
                .collect(Collectors.toMap(
                        OrderChatMessage::getOrderId,
                        m -> m,
                        (existing, replacement) -> existing
                ));

        return latestPerOrder.values().stream()
                .sorted((a, b) -> {
                    if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
                    if (a.getCreatedAt() == null) return 1;
                    if (b.getCreatedAt() == null) return -1;
                    return b.getCreatedAt().compareTo(a.getCreatedAt());
                })
                .peek(msg -> {
                    // 5. 补充展示需要的额外信息
                    msg.setUnreadCount(unreadCounts.getOrDefault(msg.getOrderId(), 0L).intValue());
                    Orders order = orderMap.get(msg.getOrderId());
                    if (order != null) {
                        Long otherPartyId = userId.equals(order.getUserId()) ? order.getRunnerId() : order.getUserId();
                        if (otherPartyId != null) {
                            User other = userService.getById(otherPartyId);
                            if (other != null) {
                                msg.setOtherNickname(other.getNickname());
                                msg.setOtherAvatar(other.getAvatarUrl());
                            }
                        }
                    }
                })
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(Long orderId, Long userId) {
        OrderChatMessage update = new OrderChatMessage();
        update.setIsRead(1);
        LambdaQueryWrapper<OrderChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderChatMessage::getOrderId, orderId)
                .eq(OrderChatMessage::getToUserId, userId)
                .eq(OrderChatMessage::getIsRead, 0);
        update(update, wrapper);
    }

    @Override
    public Integer getTotalUnreadCount(Long userId) {
        LambdaQueryWrapper<OrderChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderChatMessage::getToUserId, userId)
                .eq(OrderChatMessage::getIsRead, 0);
        return (int) count(wrapper);
    }

    @Override
    public void deleteSession(Long orderId) {
        LambdaQueryWrapper<OrderChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderChatMessage::getOrderId, orderId);
        remove(wrapper);
    }
}
