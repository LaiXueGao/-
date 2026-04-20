package com.gk.erandrunning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gk.erandrunning.entity.PointsAccount;

public interface PointsAccountService extends IService<PointsAccount> {
    PointsAccount getByUserId(Long userId);
    boolean exchangeCoupon(Long userId, Long couponId, Integer pointsRequired);
}
