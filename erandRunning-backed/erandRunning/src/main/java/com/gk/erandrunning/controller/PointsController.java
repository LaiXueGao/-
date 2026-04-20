package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.PointsAccount;
import com.gk.erandrunning.entity.PointsLog;
import com.gk.erandrunning.service.PointsAccountService;
import com.gk.erandrunning.service.PointsLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/api/points")
public class PointsController {

    @Autowired
    private PointsAccountService pointsAccountService;

    @Autowired
    private PointsLogService pointsLogService;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue();
    }

    @GetMapping("/account")
    public Result<Map<String, Object>> getAccount(HttpServletRequest request) {
        Long userId = getUserId(request);
        PointsAccount account = pointsAccountService.getByUserId(userId);

        // 获取本月起止时间
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime firstDayOfMonth = now.with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0).withSecond(0);
        
        // 查询本月获得和消耗
        LambdaQueryWrapper<PointsLog> earnedWrapper = new LambdaQueryWrapper<>();
        earnedWrapper.eq(PointsLog::getUserId, userId)
                .ge(PointsLog::getCreatedAt, firstDayOfMonth)
                .and(w -> w.eq(PointsLog::getType, 1).or().gt(PointsLog::getChangePoints, 0));
        
        List<PointsLog> earnedLogs = pointsLogService.list(earnedWrapper);
        int monthlyEarned = earnedLogs.stream().mapToInt(v -> Math.abs(v.getChangePoints())).sum();

        LambdaQueryWrapper<PointsLog> usedWrapper = new LambdaQueryWrapper<>();
        usedWrapper.eq(PointsLog::getUserId, userId)
                .ge(PointsLog::getCreatedAt, firstDayOfMonth)
                .and(w -> w.eq(PointsLog::getType, 2).or().lt(PointsLog::getChangePoints, 0));
        
        List<PointsLog> usedLogs = pointsLogService.list(usedWrapper);
        int monthlyUsed = usedLogs.stream().mapToInt(v -> Math.abs(v.getChangePoints())).sum();

        Map<String, Object> data = new HashMap<>();
        data.put("points", account.getPoints());
        data.put("monthlyEarned", monthlyEarned);
        data.put("monthlyUsed", monthlyUsed);

        return Result.success(data);
    }

    @GetMapping("/logs")
    public Result<List<PointsLog>> getLogs(HttpServletRequest request) {
        Long userId = getUserId(request);
        LambdaQueryWrapper<PointsLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsLog::getUserId, userId)
                .orderByDesc(PointsLog::getCreatedAt);
        return Result.success(pointsLogService.list(wrapper));
    }

    @PostMapping("/exchange")
    public Result exchange(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        Long couponId = Long.valueOf(body.get("couponId").toString());
        Integer points = Integer.valueOf(body.get("points").toString());

        boolean success = pointsAccountService.exchangeCoupon(userId, couponId, points);
        if (success) {
            return Result.success();
        } else {
            return Result.error("积分不足或兑换失败");
        }
    }
}
