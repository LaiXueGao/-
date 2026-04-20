package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.Orders;
import com.gk.erandrunning.mapper.OrderMapper;
import com.gk.erandrunning.service.OrderService;
import com.gk.erandrunning.service.FeeRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Orders> implements OrderService {

    @Autowired
    private FeeRuleService feeRuleService;

    @Autowired
    private org.springframework.web.client.RestTemplate restTemplate;

    @Override
    public Map<String, Object> createOrder(Orders orders) {
        // 自动计算费用
        Map<String, BigDecimal> calculation = feeRuleService.calculateFee(
                orders.getServiceType(), 
                orders.getServiceSubtype(), 
                orders.getWeight(), 
                orders.getQty());
        
        orders.setBaseFee(calculation.get("base_fee"));
        orders.setTotalAmount(calculation.get("total_fee"));
        
        orders.setStatus(0); // 0: Pending Pay
        orders.setCreateTime(LocalDateTime.now());
        
        this.save(orders);
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orders.getId());
        result.put("totalAmount", orders.getTotalAmount());
        
        return result;
    }

    @Override
    public Map<String, BigDecimal> estimatePrice(Map<String, Object> params) {
        Integer serviceType = (Integer) params.get("serviceType");
        String subtype = (String) params.get("serviceSubtype");
        BigDecimal weight = params.get("weight") != null ? new BigDecimal(params.get("weight").toString()) : null;
        Integer qty = params.get("qty") != null ? Integer.valueOf(params.get("qty").toString()) : null;

        return feeRuleService.calculateFee(serviceType, subtype, weight, qty);
    }

    @Override
    public void cancelOrder(Long orderId, String reason) {
        Orders order = this.getById(orderId);
        if(order != null) {
            order.setStatus(5); // Cancelled
            order.setRemark(order.getRemark() + " [Cancelled: " + reason + "]");
            this.updateById(order);
        }
    }

    @Override
    public Map<String, Object> payOrder(Long orderId) {
        Orders order = this.getById(orderId);
        if(order != null && order.getStatus() == 0) {
            // 向模拟网关发起正式请求（通信挡板）
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("outTradeNo", String.valueOf(orderId));
            requestParams.put("totalAmount", order.getTotalAmount());
            requestParams.put("notifyUrl", "http://localhost:8082/api/order/payNotify");
            
            // 解决 Spring 莫名其妙将响应头当做 octet-stream 导致无法强转 Map 的报错：
            // 我们直接拿 String 格式的原生报文，然后用系统现成的 Fastjson2 反序列化！
            String jsonResponse = restTemplate.postForObject(
                "http://localhost:8082/api/mock-wechat/unifiedOrder", 
                requestParams, 
                String.class
            );
            
            Map<String, Object> gatewayResponse = com.alibaba.fastjson2.JSON.parseObject(jsonResponse, Map.class);
            
            // 返回包含 prepay_id 和签名的信息给前端
            return gatewayResponse;
        }
        throw new RuntimeException("订单不存在或状态不正确");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean grabOrder(Long orderId, Long runnerId) {
        LambdaUpdateWrapper<Orders> wrapper = new LambdaUpdateWrapper<>();
        
        // 乐观锁核心逻辑：必须是待接单状态(status=1)才能更新成功
        wrapper.eq(Orders::getId, orderId)
               .eq(Orders::getStatus, 1); 
               
        Orders updateEntity = new Orders();
        updateEntity.setStatus(2); // 状态流转为: 已接单
        updateEntity.setRunnerId(runnerId); // 绑定骑手
        updateEntity.setAcceptedAt(LocalDateTime.now());
        
        // 如果更新行数为1，说明抢单成功；如果为0，说明别人改了状态(被抢走了)，或者订单不存在
        return this.update(updateEntity, wrapper);
    }
}
