package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.Coupon;
import com.gk.erandrunning.mapper.CouponMapper;
import com.gk.erandrunning.service.CouponService;
import org.springframework.stereotype.Service;

@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {
}
