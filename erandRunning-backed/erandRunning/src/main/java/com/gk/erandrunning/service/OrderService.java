package com.gk.erandrunning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gk.erandrunning.entity.Orders;
import java.math.BigDecimal;
import java.util.Map;

public interface OrderService extends IService<Orders> {
    Map<String, Object> createOrder(Orders orders);
    Map<String, BigDecimal> estimatePrice(Map<String, Object> params);
    void cancelOrder(Long orderId, String reason);
    Map<String, Object> payOrder(Long orderId);
    boolean grabOrder(Long orderId, Long runnerId);
}
