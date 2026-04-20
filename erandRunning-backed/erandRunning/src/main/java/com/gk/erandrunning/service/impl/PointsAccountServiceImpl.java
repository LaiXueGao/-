package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.PointsAccount;
import com.gk.erandrunning.entity.PointsLog;
import com.gk.erandrunning.entity.UserCoupon;
import com.gk.erandrunning.mapper.PointsAccountMapper;
import com.gk.erandrunning.service.PointsAccountService;
import com.gk.erandrunning.service.PointsLogService;
import com.gk.erandrunning.service.UserCouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PointsAccountServiceImpl extends ServiceImpl<PointsAccountMapper, PointsAccount> implements PointsAccountService {
    
    @Autowired
    private PointsLogService pointsLogService;
    
    @Autowired
    private UserCouponService userCouponService;

    @Override
    public PointsAccount getByUserId(Long userId) {
        LambdaQueryWrapper<PointsAccount> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsAccount::getUserId, userId).last("LIMIT 1");
        PointsAccount account = this.getOne(wrapper);
        if (account == null) {
            account = new PointsAccount();
            account.setUserId(userId);
            account.setPoints(0);
            account.setTotalEarned(0);
            account.setTotalSpent(0);
            this.save(account);
        }
        return account;
    }

    @Override
    @Transactional
    public boolean exchangeCoupon(Long userId, Long couponId, Integer pointsRequired) {
        PointsAccount account = this.getByUserId(userId);
        if (account == null || account.getPoints() < pointsRequired) {
            return false;
        }

        int beforePoints = account.getPoints();
        int afterPoints = beforePoints - pointsRequired;

        account.setPoints(afterPoints);
        account.setTotalSpent(account.getTotalSpent() + pointsRequired);
        account.setUpdatedAt(LocalDateTime.now());
        this.updateById(account);

        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0); 
        userCouponService.save(userCoupon);

        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setType(2); 
        log.setChangePoints(-pointsRequired);
        log.setBeforePoints(beforePoints);
        log.setAfterPoints(afterPoints);
        log.setRelatedId(couponId);
        log.setDescription("积分兑换优惠券");
        log.setCreatedAt(LocalDateTime.now());
        pointsLogService.save(log);

        return true;
    }
}
