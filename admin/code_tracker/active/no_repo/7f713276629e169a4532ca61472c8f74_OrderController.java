ò@package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.OrderLog;
import com.gk.erandrunning.entity.Orders;
import com.gk.erandrunning.entity.Review;
import com.gk.erandrunning.entity.RunnerProfile;
import com.gk.erandrunning.entity.User;
import com.gk.erandrunning.service.OrderLogService;
import com.gk.erandrunning.service.OrderService;
import com.gk.erandrunning.service.ReviewService;
import com.gk.erandrunning.service.RunnerProfileService;
import com.gk.erandrunning.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderLogService orderLogService;

    @Autowired
    private UserService userService;

    @Autowired
    private RunnerProfileService runnerProfileService;
    
    @Autowired
    private ReviewService reviewService;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue();
    }

    @PostMapping("/create")
    public Result<Map<String, Object>> create(@RequestBody Orders orders, HttpServletRequest request) {
        orders.setUserId(getUserId(request));
        return Result.success(orderService.createOrder(orders));
    }

    @PostMapping("/estimate")
    public Result<Map<String, BigDecimal>> estimate(@RequestBody Map<String, Object> params) {
        return Result.success(orderService.estimatePrice(params));
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer serviceType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        
        Long userId = getUserId(request);
        Page<Orders> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getUserId, userId);
        
        if(status != null && !status.equals("null") && !status.trim().isEmpty()) {
            try {
                wrapper.eq(Orders::getStatus, Integer.valueOf(status));
            } catch (NumberFormatException e) {
            }
        }
        if(serviceType != null) {
            wrapper.eq(Orders::getServiceType, serviceType);
        }
        // Keyword, startTime, endTime are optional and might require complex query logic or specific DB fields
        // Implementing basic date range if time provided
        if(startTime != null && !startTime.isEmpty()) {
            // Assuming format yyyy-MM-dd
            wrapper.ge(Orders::getCreateTime, startTime + " 00:00:00");
        }
        if(endTime != null && !endTime.isEmpty()) {
            wrapper.le(Orders::getCreateTime, endTime + " 23:59:59");
        }
        
        wrapper.orderByDesc(Orders::getCreateTime);
        
        Page<Orders> resultPage = orderService.page(pageParam, wrapper);
        
        return Result.success(Map.of(
            "list", resultPage.getRecords(),
            "total", resultPage.getTotal()
        ));
    }

    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(@RequestParam Long id) {
        Orders order = orderService.getById(id);
        if(order == null) return Result.error("Order not found");

        Map<String, Object> data = new HashMap<>();
        // Basic fields
        data.put("id", order.getId());
        data.put("orderNo", String.valueOf(order.getId()));
        data.put("status", order.getStatus());
        data.put("serviceType", order.getServiceType());
        try {
            data.put("pickupAddress", com.alibaba.fastjson2.JSON.parseObject(order.getPickupAddressJson()));
        } catch (Exception e) {
            data.put("pickupAddress", order.getPickupAddressJson());
        }
        try {
            data.put("deliveryAddress", com.alibaba.fastjson2.JSON.parseObject(order.getDeliveryAddressJson()));
        } catch (Exception e) {
            data.put("deliveryAddress", order.getDeliveryAddressJson());
        }
        data.put("totalAmount", order.getTotalAmount()); // Using totalAmount
        data.put("remark", order.getRemark());
        data.put("createTime", order.getCreateTime());

        // Runner Info
        if(order.getRunnerId() != null) {
             User runnerUser = userService.getById(order.getRunnerId());
             if(runnerUser != null) {
                 data.put("riderPhone", runnerUser.getPhone());
                 data.put("riderAvatar", runnerUser.getAvatarUrl());
             }
             RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>().eq(RunnerProfile::getUserId, order.getRunnerId()));
             if(profile != null) {
                 data.put("riderName", profile.getRealName()); 
                 data.put("riderRating", profile.getScore());
                 data.put("riderOrderCount", profile.getTotalOrders());
             } else if (runnerUser != null) {
                 data.put("riderName", runnerUser.getNickname());
             }
        }

        // Logs
        List<OrderLog> logs = orderLogService.list(new LambdaQueryWrapper<OrderLog>()
                .eq(OrderLog::getOrderId, id)
                .orderByDesc(OrderLog::getCreateTime));
        
        List<Map<String, Object>> logList = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for(OrderLog log : logs) {
            logList.add(Map.of(
               "description", log.getDescription() != null ? log.getDescription() : "Status changed",
               "createTime", log.getCreateTime().format(dtf)
            ));
        }
        data.put("logs", logList);

        return Result.success(data);
    }

    @PostMapping("/cancel")
    public Result cancel(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        // String reason = (String) body.get("reason"); // Use reason if logic supports
        orderService.cancelOrder(id, "User cancelled");
        return Result.success();
    }
    
    @PostMapping("/evaluate")
    public Result evaluate(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        Long orderId = Long.valueOf(body.get("orderId").toString());
        Integer score = Integer.valueOf(body.get("score").toString());
        String content = (String) body.get("content");
        
        Review review = new Review();
        review.setUserId(userId);
        // We need to find runnerId from order to link review to runner
        Orders order = orderService.getById(orderId);
        if(order != null && order.getRunnerId() != null) {
            review.setRunnerId(order.getRunnerId());
        }
        
        review.setStar(score);
        review.setContent(content);
        review.setCreateTime(LocalDateTime.now());
        
        reviewService.save(review);
        return Result.success("ËØÑ‰ª∑ÊàêÂäü");
    }
}
π *cascade08πÊ*cascade08ÊÖ *cascade08Öç *cascade08ç∏*cascade08∏ã *cascade08ãñ *cascade08ñ◊ *cascade08◊ä*cascade08äÈ *cascade08È∏ *cascade08∏π *cascade08π⁄*cascade08⁄’ *cascade08’˚	 *cascade08˚	π *cascade08πº*cascade08ºø *cascade08ø»*cascade08»… *cascade08…Ã*cascade08ÃŒ *cascade08Œ—*cascade08—“ *cascade08“Ÿ*cascade08Ÿ⁄ *cascade08⁄€*cascade08€ﬂ *cascade08ﬂÍ*cascade08ÍÎ *cascade08Î˜*cascade08˜¯ *cascade08¯˘*cascade08˘˝ *cascade08˝ï *cascade08ïô*cascade08ô• *cascade08•†*cascade08†∑ *cascade08∑¡*cascade08¡⁄ *cascade08⁄ê*cascade08êï *cascade08ï¨*cascade08¨÷ *cascade08÷Ê*cascade08ÊÌ *cascade08ÌÓ*cascade08ÓÔ *cascade08ÔÆ *cascade08Æ¨*cascade08¨≥ *cascade08≥∑*cascade08∑π *cascade08πÕ*cascade08Õœ *cascade08œ÷*cascade08÷◊ *cascade08◊ÿ*cascade08ÿ€ *cascade08€·*cascade08·‚ *cascade08‚ï*cascade08ïñ *cascade08ñô*cascade08ôö *cascade08ö≥*cascade08≥¥ *cascade08¥π*cascade08π∫ *cascade08∫Ω*cascade08Ωæ *cascade08æ≈*cascade08≈∆ *cascade08∆Ì*cascade08ÌÓ *cascade08Óı*cascade08ıˆ *cascade08ˆ§*cascade08§´ *cascade08´∂*cascade08∂ƒ *cascade08ƒâ*cascade08âä *cascade08äî *cascade08îê*cascade08êë *cascade08ëõ*cascade08õı  *cascade08ı Å!*cascade08Å!Ç! *cascade08Ç!Ñ!*cascade08Ñ!Ö! *cascade08Ö!à!*cascade08à!≥! *cascade08≥!˜!*cascade08˜!Ö" *cascade08Ö"À"*cascade08À"Ã" *cascade08Ã"˛"*cascade08˛"ˇ" *cascade08ˇ"ò# *cascade08ò#ª# *cascade08ª#¡#*cascade08¡#’# *cascade08’#ú$ *cascade08ú$ù$ *cascade08ù$≥$*cascade08≥$µ$ *cascade08µ$«$ *cascade08«$⁄$*cascade08⁄$Ô$ *cascade08Ô$Ò$ *cascade08Ò$Ù$ *cascade08Ù$õ%*cascade08õ%µ% *cascade08µ%∂% *cascade08∂%∑%*cascade08∑%ƒ% *cascade08ƒ%…&*cascade08…&Â& *cascade08Â&å'*cascade08å'ë' *cascade08ë'©' *cascade08©'™'*cascade08™'≠' *cascade08≠'£(*cascade08£(∑( *cascade08∑(∫(*cascade08∫(ª( *cascade08ª(Ω(*cascade08Ω(›( *cascade08›(Ú(*cascade08Ú(ƒ* *cascade08ƒ*‘* *cascade08‘*¯**cascade08¯*˘* *cascade08˘*£+*cascade08£+§+ *cascade08§+Œ+*cascade08Œ+œ+ *cascade08œ+”+ *cascade08”+ô,*cascade08ô,™. *cascade08™.¨.*cascade08¨.Ω. *cascade08Ω. .*cascade08 .À. *cascade08À.⁄.*cascade08⁄.€. *cascade08€.‰.*cascade08‰.Â. *cascade08Â.È.*cascade08È.ã/ *cascade08ã/é/*cascade08é/è/ *cascade08è/ï/*cascade08ï/ò/ *cascade08ò/Ã/*cascade08Ã/ﬁ/ *cascade08ﬁ/„/*cascade08„/‰/ *cascade08‰/â0*cascade08â0Ä6 *cascade08Ä6±7 *cascade08±7¥7*cascade08¥7‡7 *cascade08‡7Ä8*cascade08Ä8ß8 *cascade08ß8´8*cascade08´8¨8 *cascade08¨8±8*cascade08±8≤8 *cascade08≤8Ù8*cascade08Ù8ı8 *cascade08ı8ñ9*cascade08ñ9ó9 *cascade08ó9≠9*cascade08≠9Æ9 *cascade08Æ9π9*cascade08π9∫9 *cascade08∫9⁄?*cascade08⁄?¸? *cascade08¸?ä@*cascade08ä@ò@ *cascade082mfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/OrderController.java