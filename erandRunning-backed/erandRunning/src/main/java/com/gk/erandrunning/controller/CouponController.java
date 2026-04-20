package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.Coupon;
import com.gk.erandrunning.entity.UserCoupon;
import com.gk.erandrunning.service.CouponService;
import com.gk.erandrunning.service.OrderService;
import com.gk.erandrunning.service.UserCouponService;
import com.gk.erandrunning.entity.Orders;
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
@RequestMapping("/api/coupon")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @Autowired
    private UserCouponService userCouponService;

    @Autowired
    private OrderService orderService;

    private Long getUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || authHeader.length() < 7) {
            throw new RuntimeException("登录信息缺失，请重新登录");
        }
        String token = authHeader.substring(7);
        Map<String, Object> claims = JwtUtils.parseJWT(token);
        if (claims == null || claims.get("id") == null) {
             throw new RuntimeException("登录已失效，请重新登录");
        }
        return ((Integer) claims.get("id")).longValue();
    }

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> my(@RequestParam(required = false) String status, HttpServletRequest request) {
        Long userId = getUserId(request);
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId);
        // 移除数据库层面的状态过滤，改为在下方循环中进行动态判定（处理自动过期逻辑）
        
        List<UserCoupon> userCoupons = userCouponService.list(wrapper);
        List<Map<String, Object>> resultList = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (UserCoupon uc : userCoupons) {
            Coupon coupon = couponService.getById(uc.getCouponId());
            if (coupon != null) {
                Map<String, Object> map = new HashMap<>();
                
                int effectiveStatus = uc.getStatus();
                LocalDateTime now = LocalDateTime.now();
                // 动态检查过期：如果不是已使用(1)状态，则根据当前时间与结束时间对比
                if (effectiveStatus != 1) {
                    if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
                        effectiveStatus = 2; // 已过期
                    } else if (coupon.getIsActive() != null && !coupon.getIsActive()) {
                        effectiveStatus = 2; // 已下架/停用也视为过期/失效
                    } else {
                        effectiveStatus = 0; // 还在有效期内且正常，强制设为未使用(可用)
                    }
                }
                
                // 如果前端请求的是特定状态，但动态判断后的状态与之不符，则跳过
                if (status != null && !status.equals("null") && !status.equals("undefined") && !status.trim().isEmpty()) {
                    try {
                        int requestedStatus = Integer.parseInt(status);
                        if (requestedStatus != effectiveStatus) {
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        // 如果解析失败，则不进行状态过滤
                    }
                }

                map.put("id", uc.getId().toString()); // Return UserCoupon ID as the main ID for frontend list key
                map.put("couponId", coupon.getId().toString()); // Added couponId for easier check
                map.put("name", coupon.getName());
                
                // Description and Condition logic
                BigDecimal min = coupon.getMinSpend();
                map.put("minSpend", min != null ? min : BigDecimal.ZERO);
                if (min != null && min.compareTo(BigDecimal.ZERO) > 0) {
                     map.put("condition", "满" + min + "元可用");
                     map.put("desc", "满减券");
                } else {
                     map.put("condition", "无门槛");
                     map.put("desc", "无门槛使用");
                }
                
                map.put("value", coupon.getAmount());
                if(coupon.getEndTime() != null) {
                    map.put("expireDate", coupon.getEndTime().format(dtf));
                }
                
                map.put("status", effectiveStatus);
                if (uc.getUsedAt() != null) {
                    map.put("usedTime", uc.getUsedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                } else {
                    map.put("usedTime", "");
                }
                
                resultList.add(map);
            }
        }
        
        return Result.success(resultList);
    }

    @PostMapping("/claim")
    public Result<String> claim(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        if (params == null || !params.containsKey("couponId")) {
            return Result.error("参数异常: couponId 缺失");
        }
        
        Long couponId;
        try {
            couponId = Long.valueOf(params.get("couponId").toString());
        } catch (Exception e) {
            return Result.error("参数异常: couponId 格式错误");
        }

        Long userId = getUserId(request);
        
        // 1. 检查优惠券是否存在
        Coupon coupon = couponService.getById(couponId);
        if (coupon == null || (coupon.getIsActive() != null && !coupon.getIsActive())) {
             return Result.error("优惠券不存在或已下架");
        }

        // 2. 规则校验：仅限未在平台下过单的新用户参与 (活动规则第1条)
        if (coupon.getName().contains("新人")) {
            LambdaQueryWrapper<Orders> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(Orders::getUserId, userId);
            if (orderService.count(orderWrapper) > 0) {
                return Result.error("本次活动仅限未下过单的新用户参与");
            }
        }

        // 3. 检查是否已经领取过
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId).eq(UserCoupon::getCouponId, couponId);
        if (userCouponService.count(wrapper) > 0) {
            return Result.error("您已领取过该优惠券");
        }
        
        // 4. 时间校验
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            return Result.error("活动尚未开始");
        }
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            return Result.error("活动已结束");
        }

        // 4. 执行领取
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0); // 未使用
        userCouponService.save(userCoupon);
        
        return Result.success("领取成功，已发放到账户");
    }
}
