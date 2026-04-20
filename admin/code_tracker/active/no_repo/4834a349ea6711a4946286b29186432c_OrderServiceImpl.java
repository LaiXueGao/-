Ûpackage com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.Orders;
import com.gk.erandrunning.mapper.OrderMapper;
import com.gk.erandrunning.service.OrderService;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Orders> implements OrderService {

    @Override
    public Map<String, Object> createOrder(Orders orders) {
        // Calculate price if not set or verify
        // For now, assume simplified logic or mock
        if(orders.getTotalAmount() == null) {
            orders.setTotalAmount(new BigDecimal("10.00")); // Base price
        }
        
        orders.setStatus(1); // Pending Pay
        orders.setCreateTime(LocalDateTime.now());
        
        this.save(orders);
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orders.getId());
        result.put("totalAmount", orders.getTotalAmount());
        
        return result;
    }

    @Override
    public Map<String, BigDecimal> estimatePrice(Map<String, Object> params) {
        // Mock calculation
        Map<String, BigDecimal> fees = new HashMap<>();
        fees.put("base_fee", new BigDecimal("5.00"));
        fees.put("total_fee", new BigDecimal("8.00")); // + distance fee etc
        return fees;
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
}
× *cascade08×Ü*cascade08Ü‡ *cascade08‡Œ*cascade08ŒÝ *cascade08Ýà*cascade08àá *cascade08áã*cascade08ãä *cascade08äè*cascade08èë *cascade08ëî*cascade08îï *cascade08ïð*cascade08ðñ *cascade08ñõ *cascade08õú*cascade08ú€	 *cascade08€	Û *cascade082pfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/service/impl/OrderServiceImpl.java