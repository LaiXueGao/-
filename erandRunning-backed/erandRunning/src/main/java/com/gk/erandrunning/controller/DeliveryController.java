package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.*;
import com.gk.erandrunning.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    @Autowired
    private RunnerProfileService runnerProfileService;

    @Autowired
    private WalletLogService walletLogService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private WithdrawalService withdrawalService;
    
    @Autowired
    private ComplaintService complaintService;
    
    @Autowired
    private NoticeService noticeService;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue();
    }

    // --- Profile existing code omitted, adding new methods ---

    @GetMapping("/profile")
    public Result<Map<String, Object>> profile(HttpServletRequest request) {
        Long userId = getUserId(request);
        
        // 1. 获取真实的服务单数 (已完成状态 4)
        long totalOrders = orderService.count(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 4));
        
        // 2. 获取真实的评价统计
        List<Review> reviews = reviewService.list(new LambdaQueryWrapper<Review>()
                .eq(Review::getRunnerId, userId));
        
        double avgScore = 5.0;
        double goodRate = 100.0;
        if (!reviews.isEmpty()) {
            double totalStars = reviews.stream().mapToDouble(Review::getStar).sum();
            avgScore = totalStars / reviews.size();
            long goodCount = reviews.stream().filter(r -> r.getStar() >= 4).count();
            goodRate = (double) goodCount / reviews.size() * 100;
        }
        
        // 3. 计算等级与进度
        // 等级体系：LV1(0-9), LV2(10-49), LV3(50-199), LV4(200+)
        int level = 1;
        int nextLevelThreshold = 10;
        String levelName = "青铜骑手";
        String nextLevelName = "白银骑手";
        
        if (totalOrders >= 200) {
            level = 4;
            levelName = "钻石骑手";
            nextLevelName = "满级";
            nextLevelThreshold = 200;
        } else if (totalOrders >= 50) {
            level = 3;
            levelName = "黄金骑手";
            nextLevelName = "钻石骑手";
            nextLevelThreshold = 200;
        } else if (totalOrders >= 10) {
            level = 2;
            levelName = "白银骑手";
            nextLevelName = "黄金骑手";
            nextLevelThreshold = 50;
        }
        
        int prevThreshold = level == 1 ? 0 : (level == 2 ? 10 : (level == 3 ? 50 : 200));
        long progress = 100;
        if (level < 4) {
            progress = (totalOrders - prevThreshold) * 100 / (nextLevelThreshold - prevThreshold);
        }
        
        // 4. 组装返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("overallScore", String.format("%.1f", avgScore));
        data.put("totalOrders", totalOrders);
        data.put("goodRate", (int)goodRate);
        data.put("currentLevel", "LV." + level);
        data.put("levelName", levelName);
        data.put("nextLevel", level < 4 ? ("LV." + (level + 1) + " " + nextLevelName) : "已满级");
        data.put("levelProgress", progress);
        data.put("needOrders", Math.max(0, nextLevelThreshold - totalOrders));
        
        List<Map<String, Object>> dimensions = new ArrayList<>();
        dimensions.add(Map.of("name", "服务态度", "score", String.format("%.1f", avgScore)));
        dimensions.add(Map.of("name", "配送速度", "score", String.format("%.1f", avgScore - 0.1 > 0 ? avgScore - 0.1 : avgScore))); 
        dimensions.add(Map.of("name", "物品完整", "score", String.format("%.1f", avgScore)));
        data.put("dimensions", dimensions);

        // 提取标签 (如有评价则展示)
        List<Map<String, Object>> tags = new ArrayList<>();
        if (!reviews.isEmpty()) {
            tags.add(Map.of("name", "态度端正", "count", reviews.size()));
            if(goodRate > 80) tags.add(Map.of("name", "送货极快", "count", (int)(reviews.size() * 0.7 + 1)));
        }
        data.put("tags", tags);
        data.put("suggestions", List.of("保持良好的服务质量", "您的好评率很高，请继续发扬"));

        return Result.success(data);
    }
    
    @GetMapping("/income/overview")
    public Result<Map<String, Object>> incomeOverview(
            @RequestParam(required = false) String month,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        
        LocalDate date = (month != null && !month.isEmpty()) ? LocalDate.parse(month + "-01") : LocalDate.now();
        LocalDateTime startOfMonth = date.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfMonth = date.withDayOfMonth(date.lengthOfMonth()).atTime(23, 59, 59);
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        
        // 1. Get stats logs
        List<WalletLog> monthLogs = walletLogService.list(new LambdaQueryWrapper<WalletLog>()
                .eq(WalletLog::getUserId, userId)
                .ge(WalletLog::getCreatedAt, startOfMonth)
                .le(WalletLog::getCreatedAt, endOfMonth)
                .in(WalletLog::getType, 1, 3)); // Only income

        List<WalletLog> allIncomeLogs = walletLogService.list(new LambdaQueryWrapper<WalletLog>()
                .eq(WalletLog::getUserId, userId)
                .in(WalletLog::getType, 1, 3));
                
        List<WalletLog> todayLogs = walletLogService.list(new LambdaQueryWrapper<WalletLog>()
                .eq(WalletLog::getUserId, userId)
                .ge(WalletLog::getCreatedAt, startOfToday)
                .in(WalletLog::getType, 1, 3));

        // 2. Calculate Totals
        BigDecimal monthIncome = monthLogs.stream().map(WalletLog::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalIncome = allIncomeLogs.stream().map(WalletLog::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal todayIncome = todayLogs.stream().map(WalletLog::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 3. Get Available Balance
        BigDecimal availableBalance = BigDecimal.ZERO;
        WalletLog latestLog = walletLogService.getOne(new LambdaQueryWrapper<WalletLog>()
                .eq(WalletLog::getUserId, userId)
                .orderByDesc(WalletLog::getCreatedAt)
                .last("LIMIT 1"));
        if (latestLog != null && latestLog.getAfterBalance() != null) {
            availableBalance = latestLog.getAfterBalance();
        }

        // 4. Daily Stats
        int daysInMonth = date.lengthOfMonth();
        List<Map<String, Object>> dailyStats = new ArrayList<>();
        
        // 预定义当月所有天数为 0
        Map<Integer, BigDecimal> dailyMap = new HashMap<>();
        for (int i = 1; i <= daysInMonth; i++) {
            dailyMap.put(i, BigDecimal.ZERO);
        }
        
        // 填充有收入的数据
        for (WalletLog log : monthLogs) {
            int day = log.getCreatedAt().getDayOfMonth();
            dailyMap.put(day, dailyMap.getOrDefault(day, BigDecimal.ZERO).add(log.getAmount()));
        }
        
        // 转换为列表并按日期排序
        for (int i = 1; i <= daysInMonth; i++) {
            dailyStats.add(Map.of("date", String.valueOf(i), "amount", dailyMap.get(i).setScale(2, java.math.RoundingMode.HALF_UP)));
        }

        // 5. Income Types
        BigDecimal orderIncome = monthLogs.stream().filter(l -> l.getType() == 1).map(WalletLog::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal bonusIncome = monthLogs.stream().filter(l -> l.getType() == 3).map(WalletLog::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        
        List<Map<String, Object>> incomeTypes = new ArrayList<>();
        if (monthIncome.compareTo(BigDecimal.ZERO) > 0) {
            if (orderIncome.compareTo(BigDecimal.ZERO) > 0) {
                 int percent = orderIncome.divide(monthIncome, 2, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal("100")).intValue();
                 incomeTypes.add(Map.of("name", "订单收入", "type", "order", "amount", orderIncome, "percent", percent, "color", "#FF6B35"));
            }
            if (bonusIncome.compareTo(BigDecimal.ZERO) > 0) {
                 int percent = bonusIncome.divide(monthIncome, 2, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal("100")).intValue();
                 incomeTypes.add(Map.of("name", "活动奖励", "type", "bonus", "amount", bonusIncome, "percent", percent, "color", "#FFB300"));
            }
        } else {
             // Mock structure if empty to avoid frontend crash if needed, or just empty list
             // Returning empty list is standard.
        }

        Map<String, Object> data = new HashMap<>();
        data.put("totalIncome", totalIncome.setScale(2, java.math.RoundingMode.HALF_UP).toString());
        data.put("todayIncome", todayIncome.setScale(2, java.math.RoundingMode.HALF_UP).toString());
        data.put("monthIncome", monthIncome.setScale(2, java.math.RoundingMode.HALF_UP).toString());
        data.put("availableBalance", availableBalance.setScale(2, java.math.RoundingMode.HALF_UP).toString());
        data.put("dailyStats", dailyStats);
        data.put("incomeTypes", incomeTypes);

        return Result.success(data);
    }

    @GetMapping("/income/list")
    public Result<Map<String, Object>> incomeList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String type,
            HttpServletRequest request) {
        
        Long userId = getUserId(request);
        Page<WalletLog> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<WalletLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WalletLog::getUserId, userId);
        
        if(month != null && !month.isEmpty()) {
             LocalDate date = LocalDate.parse(month + "-01");
             wrapper.ge(WalletLog::getCreatedAt, date.withDayOfMonth(1).atStartOfDay());
             wrapper.le(WalletLog::getCreatedAt, date.withDayOfMonth(date.lengthOfMonth()).atTime(23, 59, 59));
        }
        
        if(type != null && !type.equals("null") && !type.isEmpty()) {
            int typeInt = 0;
            if("order".equals(type)) typeInt = 1;
            else if("withdraw".equals(type)) typeInt = 2;
            else if("bonus".equals(type)) typeInt = 3;
            
            if(typeInt > 0) wrapper.eq(WalletLog::getType, typeInt);
        }
        
        wrapper.orderByDesc(WalletLog::getCreatedAt);
        
        Page<WalletLog> resultPage = walletLogService.page(pageParam, wrapper);
        
        List<Map<String, Object>> list = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        for (WalletLog log : resultPage.getRecords()) {
            Map<String, Object> item = new HashMap<>();
            String typeStr = "other";
            String typeName = "其他";
            
            if (log.getType() == 1) { typeStr = "order"; typeName = "订单收入"; }
            else if (log.getType() == 2) { typeStr = "withdraw"; typeName = "提现"; }
            else if (log.getType() == 3) { typeStr = "bonus"; typeName = "活动奖励"; }
            
            item.put("id", log.getId());
            item.put("type", typeStr);
            item.put("typeName", typeName);
            item.put("title", typeName); // For compatibility
            item.put("time", log.getCreatedAt().format(dtf));
            item.put("amount", log.getAmount());
            item.put("orderNo", log.getRelatedId() != null ? String.valueOf(log.getRelatedId()) : "");
            item.put("remark", log.getDescription());
            list.add(item);
        }

        return Result.success(Map.of(
            "list", list,
            "total", resultPage.getTotal(),
            "size", pageSize,
            "current", page
        ));
    }

    // --- New Methods Implementation ---

    @GetMapping("/orders")
    public Result<Map<String, Object>> getOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            HttpServletRequest request) { 
        
        Long userId = getUserId(request);
        System.out.println("DEBUG: getOrders called for userId: " + userId + ", status: " + status);
        
        Page<Orders> pageParam = new Page<>(page, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Orders> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 关键：为了防止某些列不存在/映射报错，我们仅显式查询大厅展示所需的物理列
        queryWrapper.select("id", "user_id", "runner_id", "service_type", "status", "pickup_address_json", "delivery_address_json", "total_amount", "remark", "start_time", "created_at", "completed_at", "cancelled_at");

        if ("1".equals(status)) {
            // 只有当 runner_id 为空时才是“待抢”单。
            // 这里我们认为：如果前端请求 status=1，通常是想看大厅（公共池）
            queryWrapper.eq("status", 1).isNull("runner_id");
        } else if (status != null && !status.isEmpty() && !"null".equals(status)) {
            // 查看自己已接到的单
            queryWrapper.eq("status", Integer.parseInt(status)).eq("runner_id", userId);
        } else {
            // 历史记录：只看已完成的单子
            queryWrapper.eq("status", 4).eq("runner_id", userId);
        }
        
        // 按照 ID 降序排列（最稳健的排序，绝对不会报错）
        queryWrapper.orderByDesc("id");
        
        Page<Orders> resultPage = orderService.page(pageParam, queryWrapper);
        List<Map<String, Object>> list = new ArrayList<>();

        for (Orders o : resultPage.getRecords()) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", o.getId());
            item.put("orderNo", "DD" + o.getId());
            item.put("serviceType", o.getServiceType());
            item.put("status", o.getStatus());
            item.put("income", o.getTotalAmount() != null ? o.getTotalAmount().setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO);
            
            // 处理真实的时间
            if (o.getCompletedAt() != null) {
                String timeStr = o.getCompletedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                item.put("time", timeStr);
                item.put("completedAt", timeStr);
            }
            if (o.getCreateTime() != null) {
                String timeStr = o.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                item.put("createTime", timeStr);
                if (!item.containsKey("time")) {
                    item.put("time", timeStr);
                }
            }
            
            // 增强的地址解析逻辑
            User customer = userService.getById(o.getUserId());
            String defaultUserName = (customer != null && customer.getNickname() != null) ? customer.getNickname() : "客户";
            
            // 业务类型判断：1:帮忙取, 2:帮忙送, 4:打印服务, 6:驿站代取
            Integer type = o.getServiceType();
            boolean userIsReceiver = (type != null && (type == 1 || type == 4 || type == 6));
            boolean userIsSender = (type != null && type == 2);

            try {
                // 1. 处理取货信息
                String pJson = o.getPickupAddressJson();
                if (pJson != null && pJson.trim().startsWith("{")) {
                    Map<String, Object> p = com.alibaba.fastjson2.JSON.parseObject(pJson);
                    
                    Object cName = p.get("contactName") != null && !p.get("contactName").toString().isEmpty() ? p.get("contactName") : p.get("name");
                    item.put("pickupName", cName != null ? cName : (userIsSender ? defaultUserName : "取货点"));
                    
                    String aName = (String) p.getOrDefault("addressName", "");
                    String dAddr = (String) p.getOrDefault("detailAddress", "");
                    String fullAddr = (aName + " " + dAddr).trim();
                    if (fullAddr.isEmpty()) fullAddr = (String) p.getOrDefault("address", "地址缺失");
                    item.put("pickupAddress", fullAddr);
                    
                    item.put("pickupPhone", p.getOrDefault("contactPhone", p.getOrDefault("phone", "")));
                } else {
                    item.put("pickupName", userIsSender ? defaultUserName : "取货点");
                    item.put("pickupAddress", (pJson != null && !pJson.isEmpty()) ? pJson : (o.getRemark() != null ? o.getRemark() : "商家地址"));
                    item.put("pickupPhone", "");
                }

                // 2. 处理送货信息
                String dJson = o.getDeliveryAddressJson();
                if (dJson != null && dJson.trim().startsWith("{")) {
                    Map<String, Object> d = com.alibaba.fastjson2.JSON.parseObject(dJson);
                    
                    Object cName = d.get("contactName") != null && !d.get("contactName").toString().isEmpty() ? d.get("contactName") : d.get("name");
                    item.put("deliveryName", cName != null ? cName : (userIsReceiver ? defaultUserName : "收货人"));
                    
                    String aName = (String) d.getOrDefault("addressName", "");
                    String dAddr = (String) d.getOrDefault("detailAddress", "");
                    String fullAddr = (aName + " " + dAddr).trim();
                    if (fullAddr.isEmpty()) fullAddr = (String) d.getOrDefault("address", "地址缺失");
                    item.put("deliveryAddress", fullAddr);
                    
                    item.put("deliveryPhone", d.getOrDefault("contactPhone", d.getOrDefault("phone", "")));
                } else {
                    item.put("deliveryName", userIsReceiver ? defaultUserName : "收货人");
                    item.put("deliveryAddress", (dJson != null && !dJson.isEmpty()) ? dJson : "用户指定位置");
                    item.put("deliveryPhone", "");
                }
            } catch (Exception e) {
                item.put("pickupName", userIsSender ? defaultUserName : "取货点");
                item.put("deliveryName", userIsReceiver ? defaultUserName : "收货人");
                item.put("pickupAddress", "地址解析错误");
                item.put("deliveryAddress", "地址解析错误");
            }
            
            list.add(item);
        }
        
        // 使用更具兼容性的 HashMap 封装返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", list);
        resultMap.put("total", resultPage.getTotal());
        resultMap.put("size", resultPage.getSize());
        resultMap.put("current", resultPage.getCurrent());

        return Result.success(resultMap);
    }
    
    @GetMapping("/order/detail")
    public Result<Map<String, Object>> orderDetail(@RequestParam Long id) {
        Orders o = orderService.getById(id);
        if(o == null) return Result.error("Order not found");
        
        Map<String, Object> data = new HashMap<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        data.put("id", o.getId());
        data.put("orderNo", String.valueOf(o.getId()));
        data.put("serviceType", o.getServiceType());
        data.put("status", o.getStatus());
        data.put("createTime", o.getCreateTime().format(dtf));
        if(o.getAcceptedAt() != null) data.put("acceptedTime", o.getAcceptedAt().format(dtf));
        if(o.getPickedUpAt() != null) data.put("pickedUpTime", o.getPickedUpAt().format(dtf));
        if(o.getCompletedAt() != null) data.put("completedTime", o.getCompletedAt().format(dtf));
        
        data.put("distance", "3.5");
        data.put("income", o.getTotalAmount());
        data.put("remark", o.getRemark());
        data.put("images", o.getImages()); // 新增：返回图片/文件列表字段，供打印服务使用
        
        User u = userService.getById(o.getUserId());
        String userName = (u != null && u.getNickname() != null) ? u.getNickname() : "用户" + o.getUserId();
        String userPhone = (u != null) ? u.getPhone() : "";

        String pickupJson = o.getPickupAddressJson();
        if(pickupJson != null) {
             try {
                 Map<String, Object> pickup = com.alibaba.fastjson2.JSON.parseObject(pickupJson);
                 Object cName = pickup.get("contactName") != null && !pickup.get("contactName").toString().isEmpty() ? pickup.get("contactName") : pickup.get("name");
                 data.put("pickupName", cName != null ? cName : userName);
                 
                 String aName = (String) pickup.getOrDefault("addressName", "");
                 String dAddr = (String) pickup.getOrDefault("detailAddress", "");
                 String fullAddr = (aName + " " + dAddr).trim();
                 if(fullAddr.isEmpty()) fullAddr = (String) pickup.getOrDefault("address", "地址缺失");
                 data.put("pickupAddress", fullAddr);
                 
                 data.put("pickupPhone", pickup.get("contactPhone"));
             } catch (Exception e) {
                 data.put("pickupName", userName);
                 data.put("pickupAddress", pickupJson);
                 data.put("pickupPhone", userPhone);
             }
        }
        String deliveryJson = o.getDeliveryAddressJson();
        if(deliveryJson != null) {
             try {
                 Map<String, Object> delivery = com.alibaba.fastjson2.JSON.parseObject(deliveryJson);
                 Object cName = delivery.get("contactName") != null && !delivery.get("contactName").toString().isEmpty() ? delivery.get("contactName") : delivery.get("name");
                 data.put("deliveryName", cName != null ? cName : userName);
                 
                 String aName = (String) delivery.getOrDefault("addressName", "");
                 String dAddr = (String) delivery.getOrDefault("detailAddress", "");
                 String fullAddr = (aName + " " + dAddr).trim();
                 if(fullAddr.isEmpty()) fullAddr = (String) delivery.getOrDefault("address", "地址缺失");
                 data.put("deliveryAddress", fullAddr);
                 
                 data.put("deliveryPhone", delivery.get("contactPhone"));
             } catch (Exception e) {
                 data.put("deliveryName", userName);
                 data.put("deliveryAddress", deliveryJson);
                 data.put("deliveryPhone", userPhone);
             }
        }
        
        // Goods mock
        List<Map<String, Object>> goods = new ArrayList<>();
        goods.add(Map.of("name", "常规物品", "price", 0, "quantity", 1));
        data.put("goods", goods);
        
        return Result.success(data);
    }
    
    @PostMapping("/order/accept")
    public Result acceptOrder(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(body.get("id").toString());
        Long runnerId = getUserId(request);
        
        boolean success = orderService.grabOrder(id, runnerId);
        if (success) {
            return Result.success("抢单成功");
        } else {
            return Result.error("手慢了，订单已被抢走或状态已过期");
        }
    }
    
    @PostMapping("/order/reject")
    public Result rejectOrder(@RequestBody Map<String, Object> body, HttpServletRequest request) {
         Long id = Long.valueOf(body.get("id").toString());
         Long runnerId = getUserId(request);
         
         Orders order = orderService.getById(id);
         if (order == null) return Result.error("订单不存在");
         
         if (order.getRunnerId() != null && order.getRunnerId().equals(runnerId)) {
             // 允许放回大厅：状态重置为 1 (待接单)
             // 不能随便 new 一个 entity 再只更新这几个字段，因为 mybatis-plus 默认不更新 null 字段
             // 所以可以用 updateWrapper 显式更新为 null
             com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Orders> updateWrapper = new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
             updateWrapper.eq("id", id)
                          .set("status", 1)
                          .set("runner_id", null)
                          .set("accepted_at", null);
             orderService.update(updateWrapper);
             return Result.success("取消成功，订单已退回大厅");
         } else {
             return Result.error("非本人接单，无权取消");
         }
    }
    
    @PostMapping("/order/pickup")
    public Result pickupOrder(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Orders order = new Orders();
        order.setId(id);
        order.setStatus(3); // Picked up
        order.setPickedUpAt(LocalDateTime.now());
        orderService.updateById(order);
        return Result.success("操作成功");
    }
    
    @PostMapping("/order/complete")
    public Result completeOrder(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Orders order = orderService.getById(id);
        if (order == null) return Result.error("订单不存在");
        
        order.setStatus(4); // Completed
        order.setCompletedAt(LocalDateTime.now());
        orderService.updateById(order);
        
        // --- 核心逻辑：生成真实的钱包流水 ---
        Long runnerId = order.getRunnerId();
        if (runnerId != null && order.getTotalAmount() != null) {
            BigDecimal amount = order.getTotalAmount();
            
            // 获取当前账户余额
            WalletLog latestLog = walletLogService.getOne(new LambdaQueryWrapper<WalletLog>()
                    .eq(WalletLog::getUserId, runnerId)
                    .orderByDesc(WalletLog::getCreatedAt)
                    .last("LIMIT 1"));
            
            BigDecimal beforeBalance = (latestLog != null && latestLog.getAfterBalance() != null) ? latestLog.getAfterBalance() : BigDecimal.ZERO;
            BigDecimal afterBalance = beforeBalance.add(amount);
            
            // 写入流水
            WalletLog walletLog = new WalletLog();
            walletLog.setUserId(runnerId);
            walletLog.setType(1); // 1: 订单收入
            walletLog.setAmount(amount);
            walletLog.setBeforeBalance(beforeBalance);
            walletLog.setAfterBalance(afterBalance);
            walletLog.setRelatedId(order.getId());
            walletLog.setDescription("订单完成收入 #" + order.getId());
            walletLog.setCreatedAt(LocalDateTime.now());
            
            walletLogService.save(walletLog);
        }
        
        return Result.success("操作成功");
    }

    @DeleteMapping("/order/delete/{id}")
    public Result deleteOrder(@PathVariable Long id) {
        orderService.removeById(id);
        return Result.success("删除成功");
    }
    
    @GetMapping("/identity")
    public Result<Map<String, Object>> getIdentity(HttpServletRequest request) {
        Long userId = getUserId(request);
        
        LambdaQueryWrapper<RunnerProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RunnerProfile::getUserId, userId);
        RunnerProfile profile = runnerProfileService.getOne(wrapper.last("LIMIT 1"));
        
        Map<String, Object> data = new HashMap<>();
        if(profile != null) {
            data.put("status", profile.getStatus());
            data.put("realName", profile.getRealName());
            data.put("idCard", profile.getIdCardNo());
            data.put("phone", profile.getPhone() != null ? profile.getPhone() : userService.getById(userId).getPhone());
            data.put("emergencyContact", profile.getEmergencyContact());
            data.put("emergencyPhone", profile.getEmergencyPhone());
            data.put("studentCard", profile.getStudentCard());
            data.put("idCardFront", profile.getIdCardFront());
            data.put("idCardBack", profile.getIdCardBack());
            // data.put("verifiedTime", ...);
            // data.put("rejectReason", ...);
        } else {
            data.put("status", 0); // Unverified
        }
        return Result.success(data);
    }
    
    @PostMapping("/identity/submit")
    public Result submitIdentity(@RequestBody Map<String, String> body, HttpServletRequest request) {
         Long userId = getUserId(request);
        RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>()
                .eq(RunnerProfile::getUserId, userId)
                .last("LIMIT 1"));
         if(profile == null) {
             profile = new RunnerProfile();
             profile.setUserId(userId);
         }
         
         profile.setRealName(body.get("realName"));
         profile.setIdCardNo(body.get("idCard"));
         profile.setPhone(body.get("phone"));
         profile.setEmergencyContact(body.get("emergencyContact"));
         profile.setEmergencyPhone(body.get("emergencyPhone"));
         profile.setIdCardFront(body.get("idCardFront"));
         profile.setIdCardBack(body.get("idCardBack"));
         profile.setStudentCard(body.get("studentCard"));
         profile.setStatus(1); // Pending review
         
         runnerProfileService.saveOrUpdate(profile);
         return Result.success();
    }
    
    @GetMapping("/reviews")
    public Result<Map<String, Object>> getReviews(
             @RequestParam(defaultValue = "1") Integer page,
             @RequestParam(defaultValue = "10") Integer pageSize,
             @RequestParam(required = false) String type,
             HttpServletRequest request) {
         
         Long userId = getUserId(request);
        RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>()
                .eq(RunnerProfile::getUserId, userId)
                .last("LIMIT 1"));
         Page<Review> pageParam = new Page<>(page, pageSize);
         LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
         wrapper.eq(Review::getRunnerId, userId);
         
         // Type filter logic: good(>=4), medium(3), bad(<=2)
         if(type != null && !type.isEmpty() && !type.equals("all")) {
             if("good".equals(type)) wrapper.ge(Review::getStar, 4);
             else if("medium".equals(type)) wrapper.eq(Review::getStar, 3);
             else if("bad".equals(type)) wrapper.le(Review::getStar, 2);
         }
         
         wrapper.orderByDesc(Review::getCreateTime);
         Page<Review> resultPage = reviewService.page(pageParam, wrapper);
         List<Map<String, Object>> list = new ArrayList<>();
         DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
         
         for(Review r : resultPage.getRecords()) {
             Map<String, Object> item = new HashMap<>();
             item.put("id", r.getId());
             
             User u = userService.getById(r.getUserId());
             item.put("userName", u != null ? u.getNickname() : "Unknown");
             item.put("avatar", (u != null && u.getAvatarUrl() != null) ? u.getAvatarUrl() : "");
             
             item.put("score", r.getStar());
             item.put("content", r.getContent());
             item.put("time", r.getCreateTime().format(dtf));
             item.put("orderNo", "DD" + r.getOrderId());
             list.add(item);
         }
         
         // Build Stats
         long total = reviewService.count(new LambdaQueryWrapper<Review>().eq(Review::getRunnerId, userId));
         long good = reviewService.count(new LambdaQueryWrapper<Review>().eq(Review::getRunnerId, userId).ge(Review::getStar, 4));
         long medium = reviewService.count(new LambdaQueryWrapper<Review>().eq(Review::getRunnerId, userId).eq(Review::getStar, 3));
         long bad = reviewService.count(new LambdaQueryWrapper<Review>().eq(Review::getRunnerId, userId).le(Review::getStar, 2));
         
         Map<String, Object> stats = new HashMap<>();
         stats.put("total", total);
         stats.put("goodCount", good);
         stats.put("mediumCount", medium);
         stats.put("badCount", bad);
         stats.put("goodRate", total > 0 ? (good * 100 / total) : 100);
         stats.put("avgScore", profile != null ? profile.getScore() : "5.0");
         stats.put("tags", new ArrayList<>());
         
         Map<String, Object> data = new HashMap<>();
         data.put("list", list);
         data.put("stats", stats);
         data.put("total", resultPage.getTotal());
         
         return Result.success(data);
    }
    
    @PostMapping("/review/reply")
    public Result replyReview(@RequestBody Map<String, Object> body) {
        // Logic to save reply
        return Result.success();
    }
    
    @PostMapping("/withdraw/apply")
    public Result applyWithdraw(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        
        Withdrawal w = new Withdrawal();
        w.setUserId(userId);
        w.setAmount(amount);
        w.setStatus(0); // Pending
        w.setAccountType("alipay".equals(body.get("method")) ? 2 : 1); // Mock mapping
        w.setAccountInfo(body.get("accountInfo").toString());
        w.setCreatedAt(LocalDateTime.now());
        
        withdrawalService.save(w);
        return Result.success();
    }

    @PostMapping("/rider/location")
    public Result updateLocation(@RequestBody Map<String, BigDecimal> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>()
                .eq(RunnerProfile::getUserId, userId)
                .last("LIMIT 1"));
        
        if (profile == null) {
            profile = new RunnerProfile();
            profile.setUserId(userId);
            profile.setStatus(0);
            profile.setScore(new BigDecimal("5.0"));
            profile.setTotalOrders(0);
            profile.setGoodRate(100);
            profile.setLevel(1);
            profile.setIsWorking(1);
        }
        
        profile.setLastLatitude(body.get("latitude"));
        profile.setLastLongitude(body.get("longitude"));
        profile.setLocationUpdatedAt(LocalDateTime.now());
        
        runnerProfileService.updateById(profile);
        return Result.success();
    }

    @GetMapping("/workbench")
    public Result<Map<String, Object>> getWorkbenchData(HttpServletRequest request) {
        Long userId = getUserId(request);
        RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>()
                .eq(RunnerProfile::getUserId, userId)
                .last("LIMIT 1"));
        
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        
        // Today Stats
        List<WalletLog> todayLogs = walletLogService.list(new LambdaQueryWrapper<WalletLog>()
                .eq(WalletLog::getUserId, userId)
                .ge(WalletLog::getCreatedAt, startOfToday)
                .in(WalletLog::getType, 1, 3));
        BigDecimal todayIncome = todayLogs.stream().map(WalletLog::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long completedToday = orderService.count(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 4) // Completed
                .ge(Orders::getCompletedAt, startOfToday));
        
        // Order Counts
        long pendingCount = orderService.count(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 2)); // Accepted
        
        long processingCount = orderService.count(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 3)); // Picked up

        // 3. 实时评分 (同步我们之前在 /profile 改好的逻辑)
        List<Review> allReviews = reviewService.list(new LambdaQueryWrapper<Review>().eq(Review::getRunnerId, userId));
        double avgScore = 5.0;
        if (!allReviews.isEmpty()) {
            avgScore = allReviews.stream().mapToDouble(Review::getStar).sum() / allReviews.size();
        }

        Map<String, Object> todayStats = new HashMap<>();
        todayStats.put("income", todayIncome.setScale(2, BigDecimal.ROUND_HALF_UP).toString());
        todayStats.put("completedCount", completedToday);
        todayStats.put("rating", String.format("%.1f", avgScore));
        
        // 4. 任务动态 (最近3条已接、配送中或已完成订单)
        List<Orders> recentOrders = orderService.list(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .in(Orders::getStatus, 2, 3, 4)
                .orderByDesc(Orders::getId)
                .last("LIMIT 3"));
        
        List<Map<String, Object>> recentDynamics = new ArrayList<>();
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
        for (Orders o : recentOrders) {
            Map<String, Object> dyn = new HashMap<>();
            
            // 根据状态取准确的操作时间
            LocalDateTime dynamicTime = o.getCreateTime();
            String title = "订单状态变更";
            String tagText = "配送中";
            String tagClass = "warning";
            
            if (o.getStatus() == 2) { 
                title = "成功接单"; tagText = "已承接"; tagClass = "warning"; 
                if(o.getAcceptedAt() != null) dynamicTime = o.getAcceptedAt();
            }
            else if (o.getStatus() == 3) { 
                title = "已取货"; tagText = "配送中"; tagClass = "warning"; 
                if(o.getPickedUpAt() != null) dynamicTime = o.getPickedUpAt();
            }
            else if (o.getStatus() == 4) { 
                title = "订单已送达"; tagText = "已完成"; tagClass = "success"; 
                if(o.getCompletedAt() != null) dynamicTime = o.getCompletedAt();
            }
            
            dyn.put("time", dynamicTime != null ? dynamicTime.format(timeFmt) : "--:--");
            dyn.put("title", title);
            dyn.put("tagText", tagText);
            dyn.put("tagClass", tagClass);
            // 这里修复报错：Orders 实体中没有 orderNo 字段，直接使用 ID 拼接 DD 前缀
            dyn.put("desc", "订单号: DD" + o.getId());
            recentDynamics.add(dyn);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("isWorking", (profile != null && profile.getIsWorking() != null && profile.getIsWorking() == 1));
        data.put("todayStats", todayStats);
        data.put("pendingOrderCount", pendingCount);
        data.put("processingOrderCount", processingCount);
        data.put("recentDynamics", recentDynamics);
        data.put("onlineTime", "--");

        return Result.success(data);
    }

    @PostMapping("/work-status")
    public Result toggleWorkStatus(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        boolean working = (boolean) body.get("working");
        
        RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>()
                .eq(RunnerProfile::getUserId, userId)
                .last("LIMIT 1"));
        if (profile == null) {
            profile = new RunnerProfile();
            profile.setUserId(userId);
            profile.setStatus(0);
        }
        profile.setIsWorking(working ? 1 : 0);
        runnerProfileService.saveOrUpdate(profile);
        
        return Result.success();
    }



    @GetMapping("/violation/stats")
    public Result<Map<String, Object>> getViolationStats(HttpServletRequest request) {
        Long userId = getUserId(request);
        // 总违规数 (针对该骑手的投诉且状态为已处理或处理中)
        long total = complaintService.count(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getTargetRunnerId, userId)
                .in(Complaint::getStatus, 1, 2));
        
        // 申诉成功数 (假设状态为 0 且 result 包含“撤销”或“成功”字样，或者增加新状态)
        // 目前简单视 status=0 为取消/申诉成功
        long appealCount = complaintService.count(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getTargetRunnerId, userId)
                .eq(Complaint::getStatus, 0));
        
        Map<String, Object> data = new HashMap<>();
        data.put("totalViolations", total);
        data.put("penaltyPoints", total * 10); // 假设每单扣10分
        data.put("appealCount", appealCount);
        return Result.success(data);
    }

    @GetMapping("/violations")
    public Result<List<Map<String, Object>>> getViolations(HttpServletRequest request) {
        Long userId = getUserId(request);
        List<Complaint> complaints = complaintService.list(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getTargetRunnerId, userId)
                .orderByDesc(Complaint::getCreatedAt));
        
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        for (Complaint c : complaints) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("status", c.getStatus());
            map.put("time", c.getCreatedAt() != null ? c.getCreatedAt().format(dtf) : "未知时间");
            map.put("reason", c.getContent() != null ? c.getContent() : "用户投诉");
            
            // 类型映射
            String typeStr = "常规违规";
            String severity = "medium";
            String penalty = "扣除10积分";
            
            if (c.getType() != null) {
                switch (c.getType()) {
                    case 1: typeStr = "配送超时"; severity = "medium"; penalty = "扣除5积分"; break;
                    case 2: typeStr = "物品损坏"; severity = "high"; penalty = "扣除20积分+赔偿"; break;
                    case 3: typeStr = "态度不佳"; severity = "low"; penalty = "扣除5积分"; break;
                    default: typeStr = "其他违规"; severity = "low"; penalty = "扣除5积分";
                }
            }
            
            map.put("type", typeStr);
            map.put("severity", severity);
            map.put("penalty", penalty);
            
            result.add(map);
        }
        
        return Result.success(result);
    }

    @GetMapping("/violation/detail")
    public Result<Map<String, Object>> getViolationDetail(@RequestParam Long id) {
        Complaint c = complaintService.getById(id);
        if (c == null) return Result.error("记录不存在");
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        Map<String, Object> data = new HashMap<>();
        data.put("id", c.getId());
        data.put("complaintId", "CP" + c.getId());
        data.put("status", c.getStatus());
        data.put("createTime", c.getCreatedAt() != null ? c.getCreatedAt().format(dtf) : "未知时间");
        
        // 映射逻辑与列表一致
        String typeStr = "常规违规";
        String severity = "medium";
        if (c.getType() != null) {
            switch (c.getType()) {
                case 1: typeStr = "配送超时"; severity = "medium"; break;
                case 2: typeStr = "物品损坏"; severity = "high"; break;
                case 3: typeStr = "态度不佳"; severity = "low"; break;
                default: typeStr = "其他违规"; severity = "low";
            }
        }
        
        data.put("complaintType", typeStr);
        data.put("title", typeStr + "记录");
        data.put("description", c.getContent() != null ? c.getContent() : "用户投诉记录");
        data.put("orderId", c.getOrderId()); // 显式提供 orderId 供跳转
        
        // 查询投诉人 (相关方) 信息
        User customer = userService.getById(c.getUserId());
        data.put("targetType", "客户");
        data.put("targetName", (customer != null && customer.getNickname() != null) ? customer.getNickname() : "匿名用户");
        
        // 转换图片
        if (c.getImages() != null) {
            data.put("images", c.getImages());
        } else {
            data.put("images", new ArrayList<>());
        }
        
        // 状态相关
        String statusText = "处理中";
        String statusClass = "status-processing";
        if (c.getStatus() == 0) { statusText = "申诉撤销/成功"; statusClass = "status-0"; }
        else if (c.getStatus() == 1) { statusText = "处理中"; statusClass = "status-1"; }
        else if (c.getStatus() == 2) { statusText = "已处理"; statusClass = "status-processed"; }
        data.put("statusText", statusText);
        data.put("statusClass", statusClass);
        
        // 平台回复
        data.put("reply", c.getResult() != null ? c.getResult() : "系统正在处理中，请关注申诉进度。");
        data.put("replyTime", (c.getCreatedAt() != null) ? c.getCreatedAt().plusHours(2).format(dtf) : "--");
        
        // 进度记录
        List<Map<String, Object>> progress = new ArrayList<>();
        if (c.getCreatedAt() != null) {
            Map<String, Object> p1 = new HashMap<>();
            p1.put("title", "系统记录违规");
            p1.put("time", c.getCreatedAt().format(dtf));
            p1.put("description", "系统检测或用户投诉已记录");
            p1.put("completed", true);
            progress.add(p1);

            if (c.getStatus() != null && c.getStatus() >= 1) {
                Map<String, Object> p2 = new HashMap<>();
                p2.put("title", "证据审核中");
                p2.put("time", c.getCreatedAt().plusMinutes(30).format(dtf));
                p2.put("description", "平台正在审核投诉内容");
                p2.put("completed", true);
                progress.add(p2);
            }
            if (c.getStatus() != null && c.getStatus() == 2) {
                Map<String, Object> p3 = new HashMap<>();
                p3.put("title", "处理完成");
                p3.put("time", c.getCreatedAt().plusHours(5).format(dtf));
                p3.put("description", "违规处罚已生效");
                p3.put("completed", true);
                progress.add(p3);
            }
        }
        data.put("progress", progress);
        
        return Result.success(data);
    }

    @PostMapping("/violation/appeal")
    public Result appealViolation(@RequestBody Map<String, Object> body) {
        // Mock appeal logic for now
        return Result.success();
    }


    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(HttpServletRequest request) {
        Long userId = getUserId(request);
        System.out.println("DEBUG: getStats called for userId: " + userId);
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        
        // 完成订单 (考虑 status=4 且 completed_at 在范围内，或者没有 completed_at 但 createTime 在范围内也行，但通常 completed_at 才是完成时间)
        long completedToday = orderService.count(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 4)
                .ge(Orders::getCompletedAt, startOfToday));
        
        long completedMonth = orderService.count(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 4)
                .ge(Orders::getCompletedAt, startOfMonth));
        
        // 取消订单
        long cancelledToday = orderService.count(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 5)
                .ge(Orders::getCancelledAt, startOfToday));
        
        long cancelledMonth = orderService.count(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 5)
                .ge(Orders::getCancelledAt, startOfMonth));

        // 今日收益
        List<Orders> todayOrders = orderService.list(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 4)
                .ge(Orders::getCompletedAt, startOfToday));
        BigDecimal todayIncomeValue = todayOrders.stream()
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 本月收益
        List<Orders> monthOrders = orderService.list(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getRunnerId, userId)
                .eq(Orders::getStatus, 4)
                .ge(Orders::getCompletedAt, startOfMonth));
        BigDecimal monthIncomeValue = monthOrders.stream()
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> data = new HashMap<>();
        data.put("todayCompleted", completedToday);
        data.put("todayCancelled", cancelledToday);
        data.put("todayIncome", todayIncomeValue.setScale(2, java.math.RoundingMode.HALF_UP).toString());
        data.put("monthCompleted", completedMonth);
        data.put("monthCancelled", cancelledMonth);
        data.put("monthIncome", monthIncomeValue.setScale(2, java.math.RoundingMode.HALF_UP).toString());
        
        return Result.success(data);
    }

    @GetMapping("/notices")
    public Result<Map<String, Object>> getNotices(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type) {
        
        Page<Notice> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getIsShow, 1);
        
        if (type != null && !type.isEmpty()) {
            if ("system".equals(type)) wrapper.eq(Notice::getType, 1);
            else if ("reward".equals(type)) wrapper.eq(Notice::getType, 2);
            else if ("penalty".equals(type)) wrapper.eq(Notice::getType, 3);
        }
        
        wrapper.orderByDesc(Notice::getIsTop, Notice::getCreatedAt);
        Page<Notice> resultPage = noticeService.page(pageParam, wrapper);
        
        List<Map<String, Object>> list = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        for (Notice n : resultPage.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", n.getId());
            map.put("title", n.getTitle());
            map.put("time", n.getCreatedAt() != null ? n.getCreatedAt().format(dtf) : "未知时间");
            map.put("read", true);
            
            String typeStr = "system";
            if (n.getType() != null) {
                if (n.getType() == 2) typeStr = "reward";
                else if (n.getType() == 3) typeStr = "penalty";
            }
            map.put("type", typeStr);
            list.add(map);
        }
        
        if (list.isEmpty() && page == 1) {
            Map<String, Object> m1 = new HashMap<>();
            m1.put("id", 1L); m1.put("title", "欢迎加入校园跑腿配送团队"); m1.put("time", "2026-03-16 10:00");
            m1.put("read", false); m1.put("type", "system");
            list.add(m1);
            
            Map<String, Object> m2 = new HashMap<>();
            m2.put("id", 2L); m2.put("title", "关于近期违规判定的重要通知"); m2.put("time", "2026-03-16 11:30");
            m2.put("read", false); m2.put("type", "penalty");
            list.add(m2);
        }
        
        Map<String, Object> res = new HashMap<>();
        res.put("list", list);
        res.put("total", (long) list.size());
        return Result.success(res);
    }

    @GetMapping("/notice/detail")
    public Result<Map<String, Object>> getNoticeDetail(@RequestParam Long id) {
        if (id == 1L || id == 2L) {
             Map<String, Object> map = new HashMap<>();
             map.put("id", id);
             if (id == 1L) {
                 map.put("title", "欢迎加入校园跑腿配送团队");
                 map.put("content", "亲爱的骑手，欢迎来到校园跑腿！在这里您可以利用课余时间赚取收益，同时为同学们提供便利。请务必遵守平台服务规范，保持良好的沟通。");
                 map.put("type", "system");
             } else {
                 map.put("title", "关于近期违规判定的重要通知");
                 map.put("content", "近期系统检测到部分骑手存在虚假点配送的行为，平台将进行严厉打击。请各位骑手务必真实送达。");
                 map.put("type", "penalty");
             }
             map.put("time", "2026-03-16 12:00");
             return Result.success(map);
        }
        
        Notice n = noticeService.getById(id);
        if (n == null) return Result.error("公告不存在");
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        Map<String, Object> map = new HashMap<>();
        map.put("id", n.getId());
        map.put("title", n.getTitle());
        map.put("content", n.getContent());
        map.put("time", n.getCreatedAt() != null ? n.getCreatedAt().format(dtf) : "未知时间");
        
        String typeStr = "system";
        if (n.getType() != null) {
            if (n.getType() == 2) typeStr = "reward";
            else if (n.getType() == 3) typeStr = "penalty";
        }
        map.put("type", typeStr);
        
        return Result.success(map);
    }
}
