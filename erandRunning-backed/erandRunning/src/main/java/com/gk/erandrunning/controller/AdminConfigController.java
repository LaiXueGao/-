package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.*;
import com.gk.erandrunning.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminConfigController {

    @Autowired
    private FeeRuleService feeRuleService;

    @Autowired
    private PickupPointService pickupPointService;

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private CouponService couponService;

    @Autowired
    private UserCouponService userCouponService;

    @Autowired
    private UserService userService;

    // ========== 1. 计费规则模块 ==========
    @GetMapping("/fee-rules/list")
    public Result<Page<FeeRule>> getFeeRules(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<FeeRule> pageInfo = feeRuleService.page(new Page<>(current, size));
        return Result.success(pageInfo);
    }

    @PostMapping("/fee-rules")
    public Result<String> addFeeRule(@RequestBody FeeRule feeRule) {
        feeRule.setCreatedAt(LocalDateTime.now());
        return feeRuleService.save(feeRule) ? Result.success("保存成功") : Result.error("保存失败");
    }

    // ========== 2. 取件点地址薄 ==========
    @GetMapping("/config/pickup-points")
    public Result<Page<PickupPoint>> getPickupPoints(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<PickupPoint> pageInfo = pickupPointService.page(new Page<>(current, size));
        return Result.success(pageInfo);
    }

    // ========== 3. 优惠券派发 ==========
    @PostMapping("/coupons/issue")
    public Result<String> issueCoupons(@RequestBody Map<String, Object> payload) {
        Long couponId = Long.valueOf(payload.get("couponId").toString());
        List<Integer> userIdsRaw = (List<Integer>) payload.get("userIds");
        
        if (userIdsRaw != null && !userIdsRaw.isEmpty()) {
            List<UserCoupon> list = new ArrayList<>();
            for (Integer uidRaw : userIdsRaw) {
                UserCoupon uc = new UserCoupon();
                uc.setUserId(uidRaw.longValue());
                uc.setCouponId(couponId);
                uc.setStatus(0); 
                list.add(uc);
            }
            userCouponService.saveBatch(list);
            return Result.success("派发成功");
        }
        return Result.error("未指定用户");
    }

    @PostMapping("/coupons/issue-batch")
    public Result<String> issueCouponsBatch(@RequestBody Map<String, Object> payload) {
        Long couponId = Long.valueOf(payload.get("couponId").toString());
        
        List<User> allUsers = userService.list();
        if (allUsers.isEmpty()) {
            return Result.error("暂无用户");
        }

        List<UserCoupon> list = new ArrayList<>();
        for (User user : allUsers) {
            UserCoupon uc = new UserCoupon();
            uc.setUserId(user.getId());
            uc.setCouponId(couponId);
            uc.setStatus(0);
            list.add(uc);
        }
        userCouponService.saveBatch(list);
        return Result.success("一键发放成功，共发放 " + list.size() + " 张");
    }
}
