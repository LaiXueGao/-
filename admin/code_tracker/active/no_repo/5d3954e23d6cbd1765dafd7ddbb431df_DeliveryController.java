ßÄpackage com.gk.erandrunning.controller;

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

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue();
    }

    // --- Profile existing code omitted, adding new methods ---

    @GetMapping("/profile")
    public Result<Map<String, Object>> profile(HttpServletRequest request) {
        Long userId = getUserId(request);
        RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>().eq(RunnerProfile::getUserId, userId));

        if (profile == null) {
             profile = new RunnerProfile();
             profile.setScore(new BigDecimal("5.0"));
             profile.setTotalOrders(0);
             profile.setGoodRate(100);
             profile.setLevel(1);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("overallScore", profile.getScore());
        data.put("totalOrders", profile.getTotalOrders());
        data.put("goodRate", profile.getGoodRate());
        
        String[] levelNames = {"", "é’é“œéª‘æ‰‹", "ç™½é“¶éª‘æ‰‹", "é»„é‡‘éª‘æ‰‹", "é’»çŸ³éª‘æ‰‹"};
        int level = profile.getLevel() != null ? profile.getLevel() : 1;
        data.put("currentLevel", "LV." + level);
        data.put("levelName", levelNames[Math.min(level, 4)]);
        
        if (level < 4) {
            data.put("nextLevel", "LV." + (level + 1) + " " + levelNames[level + 1]);
            data.put("levelProgress", 65);
            data.put("needOrders", 42); 
        } else {
             data.put("nextLevel", "å·²æ»¡çº§");
             data.put("levelProgress", 100);
             data.put("needOrders", 0);
        }

        List<Map<String, Object>> dimensions = new ArrayList<>();
        dimensions.add(Map.of("name", "æœåŠ¡æ€åº¦", "score", 4.9));
        dimensions.add(Map.of("name", "é…é€é€Ÿåº¦", "score", 4.8));
        data.put("dimensions", dimensions);

        List<Map<String, Object>> tags = new ArrayList<>();
        tags.add(Map.of("name", "é€Ÿåº¦å¿«", "count", 156));
        tags.add(Map.of("name", "æ€åº¦å¥½", "count", 142));
        data.put("tags", tags);

        List<String> suggestions = new ArrayList<>();
        suggestions.add("ä¿æŒè‰¯å¥½çš„æœåŠ¡æ€åº¦");
        suggestions.add("æ³¨æ„ç‰©å“å®Œæ•´");
        data.put("suggestions", suggestions);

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
        Map<Integer, BigDecimal> dailyMap = new HashMap<>();
        for (WalletLog log : monthLogs) {
            int day = log.getCreatedAt().getDayOfMonth();
            dailyMap.put(day, dailyMap.getOrDefault(day, BigDecimal.ZERO).add(log.getAmount()));
        }
        
        List<Map<String, Object>> dailyStats = new ArrayList<>();
        dailyMap.forEach((day, amount) -> {
            dailyStats.add(Map.of("date", String.valueOf(day), "amount", amount));
        });
        dailyStats.sort((a, b) -> Integer.compare(Integer.parseInt((String)a.get("date")), Integer.parseInt((String)b.get("date"))));

        // 5. Income Types
        BigDecimal orderIncome = monthLogs.stream().filter(l -> l.getType() == 1).map(WalletLog::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal bonusIncome = monthLogs.stream().filter(l -> l.getType() == 3).map(WalletLog::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        
        List<Map<String, Object>> incomeTypes = new ArrayList<>();
        if (monthIncome.compareTo(BigDecimal.ZERO) > 0) {
            if (orderIncome.compareTo(BigDecimal.ZERO) > 0) {
                 int percent = orderIncome.divide(monthIncome, 2, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal("100")).intValue();
                 incomeTypes.add(Map.of("name", "è®¢å•æ”¶å…¥", "type", "order", "amount", orderIncome, "percent", percent, "color", "#FF6B35"));
            }
            if (bonusIncome.compareTo(BigDecimal.ZERO) > 0) {
                 int percent = bonusIncome.divide(monthIncome, 2, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal("100")).intValue();
                 incomeTypes.add(Map.of("name", "æ´»åŠ¨å¥–åŠ±", "type", "bonus", "amount", bonusIncome, "percent", percent, "color", "#FFB300"));
            }
        } else {
             // Mock structure if empty to avoid frontend crash if needed, or just empty list
             // Returning empty list is standard.
        }

        Map<String, Object> data = new HashMap<>();
        data.put("totalIncome", totalIncome.toString());
        data.put("todayIncome", todayIncome.toString());
        data.put("monthIncome", monthIncome.toString());
        data.put("availableBalance", availableBalance.toString());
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
            String typeName = "å…¶ä»–";
            
            if (log.getType() == 1) { typeStr = "order"; typeName = "è®¢å•æ”¶å…¥"; }
            else if (log.getType() == 2) { typeStr = "withdraw"; typeName = "æç°"; }
            else if (log.getType() == 3) { typeStr = "bonus"; typeName = "æ´»åŠ¨å¥–åŠ±"; }
            
            item.put("id", log.getId());
            item.put("type", typeStr);
            item.put("typeName", typeName);
            item.put("time", log.getCreatedAt().format(dtf));
            item.put("amount", log.getAmount());
            item.put("orderNo", log.getRelatedId() != null ? String.valueOf(log.getRelatedId()) : ""); // Mock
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
        
        Page<Orders> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        
        if(status != null && !status.equals("null") && !status.isEmpty()) {
            try {
                int statusInt = Integer.parseInt(status);
                wrapper.eq(Orders::getStatus, statusInt);
                // 1: Pending pool orders, visible to all (or filtered by location in real app)
                // Others: Must belong to runner
                if(statusInt != 1) {
                     wrapper.eq(Orders::getRunnerId, userId);
                }
            } catch (NumberFormatException e) {
                // ignore
            }
        } else {
            // Default: History orders (Completed(5) or Cancelled(6)) for this runner
            wrapper.in(Orders::getStatus, 4, 5);
            wrapper.eq(Orders::getRunnerId, userId); 
        }
        
        wrapper.orderByDesc(Orders::getCreateTime);
        
        Page<Orders> resultPage = orderService.page(pageParam, wrapper);
        List<Map<String, Object>> list = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for(Orders o : resultPage.getRecords()) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", o.getId().toString()); // Return as String for frontend consistency if needed
            item.put("orderNo", "DD" + o.getId());
            item.put("serviceType", o.getServiceType());
            item.put("status", o.getStatus());
            
            // Raw JSONs
            item.put("pickupAddressJson", o.getPickupAddressJson());
            item.put("deliveryAddressJson", o.getDeliveryAddressJson());
            
            User u = userService.getById(o.getUserId());
            String userName = (u != null && u.getNickname() != null) ? u.getNickname() : "ç”¨æˆ·" + o.getUserId();
            String userPhone = (u != null) ? u.getPhone() : "";

            // Pickup Info from JSON
            String pickupJson = o.getPickupAddressJson();
            if(pickupJson != null) {
                try {
                    Map<String, Object> pickup = com.alibaba.fastjson2.JSON.parseObject(pickupJson);
                    item.put("pickupName", pickup.get("contactName")); 
                    item.put("pickupAddress", pickup.get("detailAddress"));
                    item.put("pickupPhone", pickup.get("contactPhone"));
                } catch (Exception e) {
                    item.put("pickupName", userName);
                    item.put("pickupAddress", pickupJson);
                    item.put("pickupPhone", userPhone);
                }
            }
            
            // Delivery Info from JSON
            String deliveryJson = o.getDeliveryAddressJson();
            if(deliveryJson != null) {
                try {
                    Map<String, Object> delivery = com.alibaba.fastjson2.JSON.parseObject(deliveryJson);
                    item.put("deliveryName", delivery.get("contactName"));
                    item.put("deliveryAddress", delivery.get("detailAddress"));
                    item.put("deliveryPhone", delivery.get("contactPhone"));
                } catch (Exception e) {
                     item.put("deliveryName", userName);
                     item.put("deliveryAddress", deliveryJson);
                     item.put("deliveryPhone", userPhone);
                }
            }
            
            if(o.getCreateTime() != null) item.put("createTime", o.getCreateTime().format(dtf));
            item.put("distance", "3.5"); // Mock distance
            item.put("income", o.getTotalAmount()); // Using total amount as income
            item.put("remark", o.getRemark());
            
            list.add(item);
        }
        
        return Result.success(Map.of("list", list, "total", resultPage.getTotal(), "size", pageSize, "current", page));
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
        
        User u = userService.getById(o.getUserId());
        String userName = (u != null && u.getNickname() != null) ? u.getNickname() : "ç”¨æˆ·" + o.getUserId();
        String userPhone = (u != null) ? u.getPhone() : "";

        String pickupJson = o.getPickupAddressJson();
        if(pickupJson != null) {
             try {
                 Map<String, Object> pickup = com.alibaba.fastjson2.JSON.parseObject(pickupJson);
                 data.put("pickupName", pickup.get("contactName"));
                 data.put("pickupAddress", pickup.get("detailAddress"));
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
                 data.put("deliveryName", delivery.get("contactName"));
                 data.put("deliveryAddress", delivery.get("detailAddress"));
                 data.put("deliveryPhone", delivery.get("contactPhone"));
             } catch (Exception e) {
                 data.put("deliveryName", userName);
                 data.put("deliveryAddress", deliveryJson);
                 data.put("deliveryPhone", userPhone);
             }
        }
        
        // Goods mock
        List<Map<String, Object>> goods = new ArrayList<>();
        goods.add(Map.of("name", "å¸¸è§„ç‰©å“", "price", 0, "quantity", 1));
        data.put("goods", goods);
        
        return Result.success(data);
    }
    
    @PostMapping("/order/accept")
    public Result acceptOrder(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(body.get("id").toString());
        Long runnerId = getUserId(request);
        
        Orders order = new Orders();
        order.setId(id);
        order.setStatus(2); // Accepted
        order.setRunnerId(runnerId);
        order.setAcceptedAt(LocalDateTime.now());
        
        orderService.updateById(order);
        return Result.success("æ“ä½œæˆåŠŸ");
    }
    
    @PostMapping("/order/reject")
    public Result rejectOrder(@RequestBody Map<String, Object> body) {
         // Logic to reject? Usually means un-assign or just log. For now just mock success.
         return Result.success("æ“ä½œæˆåŠŸ");
    }
    
    @PostMapping("/order/pickup")
    public Result pickupOrder(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Orders order = new Orders();
        order.setId(id);
        order.setStatus(3); // Picked up
        order.setPickedUpAt(LocalDateTime.now());
        orderService.updateById(order);
        return Result.success("æ“ä½œæˆåŠŸ");
    }
    
    @PostMapping("/order/complete")
    public Result completeOrder(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Orders order = new Orders();
        order.setId(id);
        order.setStatus(4); // Completed
        order.setCompletedAt(LocalDateTime.now());
        orderService.updateById(order);
        
        // Trigger Wallet income logic here ideally
        
        return Result.success("æ“ä½œæˆåŠŸ");
    }
    
    @GetMapping("/identity")
    public Result<Map<String, Object>> getIdentity(HttpServletRequest request) {
        Long userId = getUserId(request);
        
        LambdaQueryWrapper<RunnerProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RunnerProfile::getUserId, userId);
        RunnerProfile profile = runnerProfileService.getOne(wrapper);
        
        Map<String, Object> data = new HashMap<>();
        if(profile != null) {
            data.put("status", profile.getStatus());
            data.put("realName", profile.getRealName());
            data.put("idCard", profile.getIdCardNo());
            data.put("phone", userService.getById(userId).getPhone());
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
         RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>().eq(RunnerProfile::getUserId, userId));
         if(profile == null) {
             profile = new RunnerProfile();
             profile.setUserId(userId);
         }
         
         profile.setRealName(body.get("realName"));
         profile.setIdCardNo(body.get("idCard"));
         profile.setIdCardFront(body.get("idCardFront"));
         profile.setIdCardBack(body.get("idCardBack"));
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
         Page<Review> pageParam = new Page<>(page, pageSize);
         LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
         wrapper.eq(Review::getRunnerId, userId);
         // Type filter logic: good(>=4), medium(3), bad(<=2)
         if(type != null) {
             if("good".equals(type)) wrapper.ge(Review::getStar, 4);
             else if("medium".equals(type)) wrapper.eq(Review::getStar, 3);
             else if("bad".equals(type)) wrapper.le(Review::getStar, 2);
         }
         
         Page<Review> resultPage = reviewService.page(pageParam, wrapper);
         List<Map<String, Object>> list = new ArrayList<>();
         DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
         
         for(Review r : resultPage.getRecords()) {
             Map<String, Object> item = new HashMap<>();
             item.put("id", r.getId());
             
             User u = userService.getById(r.getUserId());
             item.put("userName", u != null ? u.getNickname() : "Unknown");
             item.put("avatar", u != null ? u.getAvatarUrl() : "");
             
             item.put("score", r.getStar());
             item.put("content", r.getContent());
             item.put("time", r.getCreateTime().format(dtf));
             // item.put("reply", ...); // Add reply field in Review entity if needed
             list.add(item);
         }
         
         // Mock stats
         Map<String, Object> stats = new HashMap<>();
         stats.put("total", resultPage.getTotal());
         stats.put("goodRate", 98);
         stats.put("avgScore", 4.9);
         
         return Result.success(Map.of("list", list, "stats", stats));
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
}
´ *cascade08´µ*cascade08µÛ *cascade08ÛÜ*cascade08Üÿ *cascade08ÿ€*cascade08€’ *cascade08’Ô	*cascade08Ô	¬ *cascade08¬ğ*cascade08ğõ *cascade08õù*cascade08ùÖ *cascade08ÖŸ*cascade08Ÿñ *cascade08ññ*cascade08ñ… *cascade08…† *cascade08†Œ*cascade08Œ *cascade08—*cascade08—˜ *cascade08˜¦*cascade08¦§ *cascade08§º*cascade08º» *cascade08»¾*cascade08¾¿ *cascade08¿Š *cascade08Š ‹  *cascade08‹ !*cascade08!œ! *cascade08œ!€"*cascade08€"š" *cascade08š" "*cascade08 "¶# *cascade08¶#›$ *cascade08›$$*cascade08$¬$ *cascade08¬$³$*cascade08³$µ$ *cascade08µ$¶$*cascade08¶$¹$ *cascade08¹$¹$*cascade08¹$È$*cascade08È$Ê$ *cascade08Ê$Ì$*cascade08Ì$Ô$*cascade08Ô$Ä(*cascade08Ä(Ù( *cascade08Ù(Ú(*cascade08Ú(Û( *cascade08Û(Ü(*cascade08Ü(İ( *cascade08İ(Ş(*cascade08Ş(ç( *cascade08ç(€)*cascade08€)) *cascade08)ã**cascade08ã*Ç+ *cascade08Ç+Ê+ *cascade08Ê+ú-*cascade08ú-û- *cascade08û-˜.*cascade08˜.™. *cascade08™.½.*cascade08½.¾. *cascade08¾.¥/*cascade08¥/¦/ *cascade08¦/©/ *cascade08©/«/*cascade08«/¬/ *cascade08¬/­/*cascade08­/°/ *cascade08°/±/ *cascade08±/ø/*cascade08ø/ù/ *cascade08ù/ú/ *cascade08ú/ı/ *cascade08ı/¹0*cascade08¹0º0 *cascade08º0Ñ0*cascade08Ñ0Ò0 *cascade08Ò0ä0*cascade08ä0å0 *cascade08å0‚1*cascade08‚1ƒ1 *cascade08ƒ1‰1*cascade08‰1Š1 *cascade08Š1Ì1*cascade08Ì1Ô1 *cascade08Ô1×1 *cascade08×1ë1*cascade08ë1ì1 *cascade08ì1ñ1*cascade08ñ1ò1 *cascade08ò1ó1*cascade08ó1ô1 *cascade08ô1÷1*cascade08÷1ù1 *cascade08ù1ş1*cascade08ş1€2 *cascade08€2ƒ2*cascade08ƒ2†2 *cascade08†2Œ2*cascade08Œ2™2 *cascade08™2š2*cascade08š2›2 *cascade08›2œ2*cascade08œ22 *cascade082Ÿ2*cascade08Ÿ2 2 *cascade08 2¡2 *cascade08¡2¤2*cascade08¤2¥2 *cascade08¥2«2*cascade08«2®2*cascade08®2¯2*cascade08¯2°2*cascade08°2±2*cascade08±2²2 *cascade08²2³2 *cascade08³2¼2*cascade08¼2Æ2 *cascade08Æ2Ê2*cascade08Ê2Ì2*cascade08Ì2Î2 *cascade08Î2Ğ2*cascade08Ğ2Ó2 *cascade08Ó2Ö2*cascade08Ö2×2 *cascade08×2Ø2*cascade08Ø2Ù2 *cascade08Ù2Ü2*cascade08Ü2İ2 *cascade08İ2Ş2*cascade08Ş2ß2 *cascade08ß2ã2*cascade08ã2å2 *cascade08å2è2 *cascade08è2û2*cascade08û2ş2 *cascade08ş2ÿ2 *cascade08ÿ2ƒ3*cascade08ƒ3„3 *cascade08„3‡3 *cascade08‡33*cascade0833 *cascade0833*cascade083š3 *cascade08š3§3*cascade08§3±3*cascade08±3²3 *cascade08²3·3*cascade08·3¸3 *cascade08¸3¹3 *cascade08¹3È3*cascade08È3É3 *cascade08É3Ê3*cascade08Ê3Ë3 *cascade08Ë3ï3*cascade08ï3ğ3 *cascade08ğ3ò3*cascade08ò3õ3 *cascade08õ3ö3 *cascade08ö3ø3*cascade08ø3ú3 *cascade08ú3™4*cascade08™4š4 *cascade08š4›4*cascade08›4œ4 *cascade08œ44 *cascade0844*cascade084Ÿ4*cascade08Ÿ4¡4*cascade08¡4¢4 *cascade08¢4¤4 *cascade08¤4¦4*cascade08¦4°4 *cascade08°4Â4*cascade08Â4Ì4 *cascade08Ì4Ö4*cascade08Ö4×4 *cascade08×4Ø4 *cascade08Ø4Ü4*cascade08Ü4á4 *cascade08á4â4 *cascade08â4ã4*cascade08ã4‰5*cascade08‰5Š5 *cascade08Š5Œ5*cascade08Œ55 *cascade085’5*cascade08’5“5*cascade08“5ª5*cascade08ª5«5 *cascade08«5°5*cascade08°5±5*cascade08±5Ç5*cascade08Ç5È5 *cascade08È5Ë5*cascade08Ë5Ì5 *cascade08Ì5ï5*cascade08ï5ñ5 *cascade08ñ5ò5*cascade08ò5ÿ5*cascade08ÿ5€6 *cascade08€66 *cascade086Š6*cascade08Š6‹6 *cascade08‹6”6*cascade08”6•6 *cascade08•6Ÿ6*cascade08Ÿ6 6 *cascade08 6ú6*cascade08ú6„7 *cascade08„77*cascade087‘7 *cascade08‘7’7*cascade08’7“7 *cascade08“7˜7*cascade08˜7š7 *cascade08š77*cascade0877 *cascade087Ÿ7*cascade08Ÿ7¤7 *cascade08¤7©7*cascade08©7¬7 *cascade08¬7·7*cascade08·7¹7 *cascade08¹7»7*cascade08»7½7 *cascade08½7¾7*cascade08¾7È7 *cascade08È7É7 *cascade08É7Ò7*cascade08Ò7×7 *cascade08×7Û7*cascade08Û7Ü7 *cascade08Ü7Ş7*cascade08Ş7ß7 *cascade08ß7á7*cascade08á7â7 *cascade08â7ê7*cascade08ê7ë7 *cascade08ë7ì7*cascade08ì7í7 *cascade08í7ˆ8*cascade08ˆ8‰8 *cascade08‰8Š8*cascade08Š8‹8 *cascade08‹8‘8*cascade08‘8’8 *cascade08’8›8*cascade08›8œ8 *cascade08œ8¨8*cascade08¨8©8 *cascade08©8±8*cascade08±8²8 *cascade08²8³8*cascade08³8´8 *cascade08´8Ì8*cascade08Ì8Î8 *cascade08Î8Ö8*cascade08Ö8×8 *cascade08×8ì8*cascade08ì8÷8*cascade08÷8›9*cascade08›9œ9 *cascade08œ99*cascade089 9 *cascade08 9¦9*cascade08¦9§9 *cascade08§9¨9*cascade08¨9©9 *cascade08©9«9*cascade08«9¬9 *cascade08¬9­9*cascade08­9®9 *cascade08®9±9*cascade08±9²9 *cascade08²9³9*cascade08³9´9 *cascade08´9µ9 *cascade08µ9¶9*cascade08¶9·9 *cascade08·9¸9*cascade08¸9¹9 *cascade08¹9º9 *cascade08º9»9 *cascade08»9¯:*cascade08¯:³: *cascade08³:µ: *cascade08µ:¸:*cascade08¸:¹: *cascade08¹:¼: *cascade08¼:Ã:*cascade08Ã:Ê: *cascade08Ê:Ë: *cascade08Ë:×: *cascade08×:â:*cascade08â:ã: *cascade08ã:½;*cascade08½;¾; *cascade08¾;¿;*cascade08¿;Á; *cascade08Á;ê;*cascade08ê;ì; *cascade08ì;÷;*cascade08÷;ø; *cascade08ø;€<*cascade08€<‚< *cascade08‚<¨<*cascade08¨<©< *cascade08©<«< *cascade08«<¶<*cascade08¶<·<*cascade08·<¹< *cascade08¹<Â<*cascade08Â<Ê< *cascade08Ê<Î<*cascade08Î<Ï< *cascade08Ï<Û<*cascade08Û<İ< *cascade08İ<à<*cascade08à<á< *cascade08á<ã<*cascade08ã<ä< *cascade08ä<å<*cascade08å<æ< *cascade08æ<ú< *cascade08ú<‹=*cascade08‹== *cascade08== *cascade08==*cascade08=‘= *cascade08‘=”=*cascade08”=•=*cascade08•=—= *cascade08—=™=*cascade08™=Ÿ= *cascade08Ÿ=¢=*cascade08¢=£= *cascade08£=¤= *cascade08¤=¥=*cascade08¥=¦= *cascade08¦=©=*cascade08©=ª= *cascade08ª=¬= *cascade08¬=­= *cascade08­=®= *cascade08®=¯=*cascade08¯=°= *cascade08°=¸= *cascade08¸=¹= *cascade08¹=Ç= *cascade08Ç=‹>*cascade08‹>Œ> *cascade08Œ>’>*cascade08’>”> *cascade08”>±>*cascade08±>²> *cascade08²>¶>*cascade08¶>¹> *cascade08¹>¼>*cascade08¼>¾> *cascade08¾>Ê>*cascade08Ê>Ì> *cascade08Ì>Ğ>*cascade08Ğ>Ø>*cascade08Ø>Š?*cascade08Š?Ó? *cascade08Ó?Ç@*cascade08Ç@È@*cascade08È@É@ *cascade08É@Ê@*cascade08Ê@Ë@ *cascade08Ë@Ì@*cascade08Ì@Õ@ *cascade08Õ@Ö@*cascade08Ö@×@ *cascade08×@Ø@*cascade08Ø@Ù@ *cascade08Ù@Ú@*cascade08Ú@à@ *cascade08à@¯A*cascade08¯AÇA *cascade08ÇAÉA*cascade08ÉAÊA *cascade08ÊAÏA*cascade08ÏAÔA *cascade08ÔAÖA*cascade08ÖA×A *cascade08×AÜA*cascade08ÜAòA *cascade08òAóA*cascade08óAøA *cascade08øAıA*cascade08ıA€B *cascade08€BB*cascade08B†B *cascade08†BˆB*cascade08ˆB”D *cascade08”D‰E*cascade08‰EªG *cascade08ªGøL *cascade08øLO *cascade08O¡O*cascade08¡OÕP *cascade08ÕPŒQ*cascade08ŒQ¤Q *cascade08¤Q¦Q*cascade08¦Q¸Q *cascade08¸QÕQ*cascade08ÕQ€R *cascade08€R‚R*cascade08‚R—R *cascade08—R®R*cascade08®RÙR *cascade08ÙRÛR*cascade08ÛRíR *cascade08íRŠS*cascade08ŠS°S *cascade08°SÚS*cascade08ÚSƒT *cascade08ƒT‰T*cascade08‰TT *cascade08TT*cascade08T‘T *cascade08‘T”T*cascade08”T•T *cascade08•T—T*cascade08—T„U *cascade08„U¼U *cascade08¼UîU*cascade08îU«V *cascade08«VÇW *cascade08ÇW„X*cascade08„XX *cascade08X—[ *cascade08—[˜[*cascade08˜[Ú\ *cascade08Ú\Û\*cascade08Û\â\ *cascade08â\ã\*cascade08ã\æ\ *cascade08æ\ç\*cascade08ç\ê\ *cascade08ê\î\*cascade08î\ò\ *cascade08ò\ó\*cascade08ó\ô\ *cascade08ô\õ\*cascade08õ\ö\ *cascade08ö\ø\*cascade08ø\ú\ *cascade08ú\ı\*cascade08ı\] *cascade08]ƒ]*cascade08ƒ]„] *cascade08„]ˆ]*cascade08ˆ]] *cascade08]›]*cascade08›]ª] *cascade08ª]¬]*cascade08¬]­] *cascade08­]®]*cascade08®]Ä] *cascade08Ä]È]*cascade08È]É] *cascade08É]Ë]*cascade08Ë]Î] *cascade08Î]Ï]*cascade08Ï]Ğ] *cascade08Ğ]Ó]*cascade08Ó]Ô] *cascade08Ô]Õ]*cascade08Õ]×] *cascade08×]Ø]*cascade08Ø]Ù] *cascade08Ù]Ú]*cascade08Ú]İ] *cascade08İ]Ş]*cascade08Ş]à] *cascade08à]â]*cascade08â]ã] *cascade08ã]ä]*cascade08ä]å] *cascade08å]é]*cascade08é]ø] *cascade08ø]ú]*cascade08ú]ü] *cascade08ü]ı]*cascade08ı]ş] *cascade08ş]€^*cascade08€^^ *cascade08^‡^*cascade08‡^‹^ *cascade08‹^“^*cascade08“^•^ *cascade08•^–^*cascade08–^—^ *cascade08—^˜^*cascade08˜^™^ *cascade08™^š^*cascade08š^›^ *cascade08›^^*cascade08^Ÿ^ *cascade08Ÿ^¤^*cascade08¤^¦^ *cascade08¦^ª^*cascade08ª^²^ *cascade08²^¶^*cascade08¶^¼^ *cascade08¼^À^*cascade08À^Â^ *cascade08Â^Ã^*cascade08Ã^Ï^ *cascade08Ï^Ğ^*cascade08Ğ^Ñ^ *cascade08Ñ^Ø^*cascade08Ø^Ù^ *cascade08Ù^Ú^*cascade08Ú^Ü^ *cascade08Ü^á^*cascade08á^ä^ *cascade08ä^å^*cascade08å^ç^ *cascade08ç^è^*cascade08è^ë^ *cascade08ë^ì^*cascade08ì^í^ *cascade08í^ï^*cascade08ï^ğ^ *cascade08ğ^ó^*cascade08ó^õ^ *cascade08õ^÷^*cascade08÷^ù^ *cascade08ù^û^*cascade08û^ü^ *cascade08ü^ı^*cascade08ı^ƒ_ *cascade08ƒ_„_*cascade08„_“_ *cascade08“_—_ *cascade08—_™_*cascade08™_š_ *cascade08š_›_*cascade08›_œ_ *cascade08œ_Ÿ_*cascade08Ÿ_ _ *cascade08 _£_*cascade08£_§_ *cascade08§_¨_*cascade08¨_©_ *cascade08©_«_*cascade08«_¬_ *cascade08¬_®_*cascade08®_¯_ *cascade08¯_°_*cascade08°_±_ *cascade08±_³_ *cascade08³_´_*cascade08´_µ_ *cascade08µ_·_*cascade08·_Å_ *cascade08Å_É_*cascade08É_ß_ *cascade08ß_â_*cascade08â_ó_ *cascade08ó_ô_*cascade08ô_”` *cascade08”`•`*cascade08•`œ` *cascade08œ`û` *cascade08û`­a *cascade08­a®a*cascade08®a¯a *cascade08¯a°a*cascade08°a³a *cascade08³aµa*cascade08µa¶a *cascade08¶a·a*cascade08·a¼a *cascade08¼a½a*cascade08½a¿a *cascade08¿aÁa*cascade08ÁaÂa *cascade08ÂaÃa*cascade08ÃaÅa *cascade08ÅaÈa*cascade08ÈaÉa *cascade08ÉaËa*cascade08ËaÏa *cascade08ÏaÒa*cascade08ÒaÖa *cascade08Öa×a*cascade08×aÚa *cascade08ÚaÛa*cascade08ÛaŞa *cascade08Şaãa*cascade08ãaåa *cascade08åaæa*cascade08æaèa *cascade08èaìa*cascade08ìa‚b *cascade08‚bƒb*cascade08ƒb„b *cascade08„b…b*cascade08…b‡b *cascade08‡b‰b*cascade08‰bŠb *cascade08Šbb*cascade08bb *cascade08b‘b*cascade08‘b’b *cascade08’b•b*cascade08•b—b *cascade08—b˜b*cascade08˜bŸb *cascade08Ÿb b*cascade08 b¢b *cascade08¢b£b*cascade08£b¥b *cascade08¥bÓb *cascade08ÓbÔb*cascade08Ôb†e *cascade08†e‰e*cascade08‰e f *cascade08 f«f*cascade08«f­f *cascade08­fäf*cascade08äf†g *cascade08†gg*cascade08gşg *cascade08şg¶i*cascade08¶iÖi *cascade08ÖiÇk*cascade08Çkúk *cascade08úkşk*cascade08şk±l *cascade08±lµl*cascade08µlÒl *cascade08Òlíl*cascade08ílÏm*cascade08ÏmÓm*cascade08Ómˆn *cascade08ˆn‰n*cascade08‰n™n *cascade08™nœn*cascade08œnÕn *cascade08ÕnØn*cascade08Ønèn *cascade08ènén*cascade08én«o *cascade08«oìo *cascade08
ìoóo óoûo*cascade08
ûo£p £p»p *cascade08»pôp*cascade08ôp“q *cascade08“qçq *cascade08çqëq*cascade08ëq¢r *cascade08¢r¦r*cascade08¦r±r *cascade08±rÃr *cascade08ÃrŞr*cascade08Şr²s *cascade08²s´s *cascade08´s¶s*cascade08¶sÆs *cascade08ÆsÈs*cascade08Ès€t *cascade08€t„t*cascade08„tát *cascade08átåt*cascade08åtu *cascade08uÆu *cascade08Æuöu *cascade08öuşu*cascade08şu€v *cascade08€v¿v *cascade08¿vûv*cascade08ûvw *cascade08w¼w *cascade08¼wÚw*cascade08ÚwŸy *cascade08Ÿy¡y*cascade08¡y¢y *cascade08¢y£y*cascade08£y¤y *cascade08¤y­y*cascade08­y®y *cascade08®y°y*cascade08°y±y *cascade08±y²y*cascade08²y³y *cascade08³y´y*cascade08´yµy *cascade08µyÏy*cascade08Ïyâz *cascade08âz…{*cascade08…{Î~ *cascade08Î~İ~*cascade08İ~å~ *cascade08å~æ~*cascade08æ~Ïƒ *cascade08Ïƒ´…*cascade08´…Á… *cascade08Á…Å…*cascade08Å…ô… *cascade08ô…ø…*cascade08ø……† *cascade08…†’† *cascade08’†ª†*cascade08ª†ü† *cascade08ü†‰‡ *cascade08‰‡‡*cascade08‡Á‡ *cascade08Á‡Â‡*cascade08Â‡Ï‡ *cascade08Ï‡Ò‡*cascade08Ò‡˜ˆ *cascade08˜ˆœˆ*cascade08œˆÒˆ *cascade08Òˆ™‰ *cascade08™‰ ‰  ‰¨‰*cascade08¨‰Í‰ Í‰å‰ *cascade08å‰›Š*cascade08›Š«Š *cascade08«ŠÍŠ *cascade08ÍŠÑŠ*cascade08ÑŠ„‹ *cascade08„‹ˆ‹*cascade08ˆ‹“‹ *cascade08“‹¢‹ *cascade08¢‹º‹*cascade08º‹Œ *cascade08ŒŒ *cascade08Œ¡Œ*cascade08¡ŒÙŒ *cascade08ÙŒÜŒ*cascade08ÜŒéŒ *cascade08éŒêŒ*cascade08êŒ´ *cascade08´¸*cascade08¸ğ *cascade08ğ– *cascade08–Â *cascade08ÂÊ*cascade08ÊÌ *cascade08Ì‡ *cascade08‡¿*cascade08¿Ñ *cascade08ÑÌ *cascade08ÌÍ*cascade08ÍÑÄ *cascade08ÑÄßÄ *cascade082pfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/DeliveryController.java