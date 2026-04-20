package com.gk.erandrunning.controller;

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
        List<Orders> records = resultPage.getRecords();
        
        if (records != null && !records.isEmpty()) {
            List<Long> orderIds = records.stream().map(Orders::getId).collect(java.util.stream.Collectors.toList());
            List<Review> reviews = reviewService.list(new LambdaQueryWrapper<Review>().in(Review::getOrderId, orderIds));
            java.util.Set<Long> evaluatedOrderIds = reviews.stream().map(Review::getOrderId).collect(java.util.stream.Collectors.toSet());
            for (Orders order : records) {
                order.setIsEvaluated(evaluatedOrderIds.contains(order.getId()));
            }
        }
        
        return Result.success(Map.of(
            "list", records,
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
        data.put("images", order.getImages()); // 新增：返回图片/文件列表
        data.put("qty", order.getQty());
        data.put("serviceSubtype", order.getServiceSubtype());
        data.put("weight", order.getWeight());
        data.put("createTime", order.getCreateTime());

        // Runner Info
        if(order.getRunnerId() != null) {
             User runnerUser = userService.getById(order.getRunnerId());
             if(runnerUser != null) {
                 data.put("riderPhone", runnerUser.getPhone());
                 data.put("riderAvatar", runnerUser.getAvatarUrl());
             }
             RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>()
                     .eq(RunnerProfile::getUserId, order.getRunnerId())
                     .last("LIMIT 1"));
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

        // 评价信息
        Review review = reviewService.getOne(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, id)
                .last("LIMIT 1"));
        if (review != null) {
            data.put("review", review);
        }

        return Result.success(data);
    }

    @PostMapping("/cancel")
    public Result cancel(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        // String reason = (String) body.get("reason"); // Use reason if logic supports
        orderService.cancelOrder(id, "User cancelled");
        return Result.success();
    }
    
    @PostMapping("/pay")
    public Result<Map<String, Object>> pay(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Map<String, Object> payParams = orderService.payOrder(id);
        return Result.success(payParams);
    }

    /**
     * 这里提供给我们的"模拟网关"进行异步降权通知。
     * 是真实架构中防掉单的核心。
     */
    @PostMapping("/payNotify")
    public String payNotify(@RequestBody Map<String, Object> body) {
        System.out.println("收到异步回调结果: " + body);
        String outTradeNo = (String) body.get("outTradeNo");
        String status = (String) body.get("status");

        if (outTradeNo != null && "SUCCESS".equals(status)) {
            Orders order = orderService.getById(Long.valueOf(outTradeNo));
            // 【幂等性验证】：只处理尚未改变过状态的待支付订单
            if (order != null && order.getStatus() == 0) {
                order.setStatus(1); // 状态流转为 1 (已支付，等待接单)
                orderService.updateById(order);
                // 注意：在真实的系统中，若存在多方分账服务，可在这里通过消息队列或异步线程来落实现金账簿记账
                System.out.println("====== [主业务系统] 订单 " + outTradeNo + " 状态已被挂起并成功解冻确认为已支付！");
                return "SUCCESS";
            }
        }
        System.out.println("====== [主业务系统] 回调失败或不合法，单号: " + outTradeNo + ", 状态: " + status);
        return "FAIL";
    }

    @PostMapping("/evaluate")
    public Result evaluate(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        
        // 1. 获取并校验必要参数
        Object orderIdObj = body.get("orderId");
        if (orderIdObj == null) return Result.error("订单ID不能为空");
        Long orderId = Long.valueOf(orderIdObj.toString());
        
        // 0. 检查是否已经评价过
        Review existingReview = reviewService.getOne(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, orderId)
                .last("LIMIT 1"));
        if (existingReview != null) {
            return Result.error("该订单已评价过，不能重复评价");
        }
        
        Integer score = body.get("score") != null ? Integer.valueOf(body.get("score").toString()) : 5;
        String content = (String) body.get("content");
        Object images = body.get("images");
        
        // 2. 构造评价对象
        Review review = new Review();
        review.setOrderId(orderId); // 显式设置，解决数据库 DataIntegrityViolation 报错
        review.setUserId(userId);
        review.setStar(score);
        review.setContent(content);
        review.setImages(images);
        review.setCreateTime(LocalDateTime.now());
        
        // 3. 获取接单跑腿信息
        Orders order = orderService.getById(orderId);
        if(order != null) {
            if (order.getRunnerId() != null) {
                review.setRunnerId(order.getRunnerId());
            }
            
            // 下发操作日志
            OrderLog log = new OrderLog();
            log.setOrderId(orderId);
            log.setStatus(order.getStatus()); 
            log.setDescription("用户发表了 " + score + " 星评价" + (content != null && !content.isEmpty() ? ": " + content : ""));
            log.setCreateTime(LocalDateTime.now());
            orderLogService.save(log);
        }
        
        // 4. 执行业务保存
        boolean success = reviewService.save(review);
        return success ? Result.success("评价成功") : Result.error("提交失败");
    }

    @GetMapping("/rider-location")
    public Result<Map<String, Object>> getRiderLocation(@RequestParam Long orderId) {
        Orders order = orderService.getById(orderId);
        if (order == null || order.getRunnerId() == null) {
            return Result.error("未找到相关骑手信息");
        }
        
        RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>()
                .eq(RunnerProfile::getUserId, order.getRunnerId())
                .last("LIMIT 1"));
        Map<String, Object> data = new HashMap<>();
        if (profile == null || (profile.getLastLatitude() == null)) {
            data.put("latitude", null);
            data.put("longitude", null);
            return Result.success(data);
        }
        
        data.put("latitude", profile.getLastLatitude());
        data.put("longitude", profile.getLastLongitude());
        
        // 核心升级：构建路径轨迹 (Polyline)
        List<Map<String, Double>> polyline = new ArrayList<>();
        double rLat = profile.getLastLatitude() != null ? profile.getLastLatitude().doubleValue() : 22.9515;
        double rLng = profile.getLastLongitude() != null ? profile.getLastLongitude().doubleValue() : 113.8965;
        
        // 获取终点坐标 (从订单地址 JSON 中解析)
        double dLat = 22.9605; // 默认值
        double dLng = 113.9055;
        try {
            String dJson = order.getDeliveryAddressJson();
            if (dJson != null && dJson.contains("latitude")) {
                com.alibaba.fastjson2.JSONObject json = com.alibaba.fastjson2.JSON.parseObject(dJson);
                dLat = json.getDouble("latitude");
                dLng = json.getDouble("longitude");
            }
        } catch (Exception e) {}

        // 模拟 7 个路径点，加入随机微小偏移，让线条看起来像是在绕路行走（仿真规划）
        java.util.Random rnd = new java.util.Random(orderId); // 使用订单ID作为随机种子，保证路径固定
        for (int i = 0; i <= 6; i++) {
            double ratio = i / 6.0;
            double lat = rLat + (dLat - rLat) * ratio;
            double lng = rLng + (dLng - rLng) * ratio;
            
            // 在路径中间的点加入 0.0001 左右的微小扰动
            if (i > 0 && i < 6) {
                lat += (rnd.nextDouble() - 0.5) * 0.0005;
                lng += (rnd.nextDouble() - 0.5) * 0.0005;
            }
            
            Map<String, Double> pt = new HashMap<>();
            pt.put("latitude", lat);
            pt.put("longitude", lng);
            polyline.add(pt);
        }
        data.put("polyline", polyline);
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        data.put("updateTime", profile.getLocationUpdatedAt() != null ? profile.getLocationUpdatedAt().format(dtf) : null);
        
        return Result.success(data);
    }

    /**
     * 获取用户当前最活跃（配送中或待接单）的一个订单，用于首页监控
     */
    @GetMapping("/active")
    public Result getActiveOrder(HttpServletRequest request) {
        Long userId = getUserId(request);
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getUserId, userId)
                .in(Orders::getStatus, 1, 2) // 1:已支付待接单, 2:配送中
                .orderByDesc(Orders::getCreateTime)
                .last("LIMIT 1");
        
        Orders order = orderService.getOne(wrapper);
        if (order == null) return Result.success(null);
        
        // 复用 detail 逻辑返回详细信息
        return detail(order.getId());
    }
}
