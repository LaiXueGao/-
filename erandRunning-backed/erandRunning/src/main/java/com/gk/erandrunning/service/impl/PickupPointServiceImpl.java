package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.PickupPoint;
import com.gk.erandrunning.mapper.PickupPointMapper;
import com.gk.erandrunning.service.PickupPointService;
import org.springframework.stereotype.Service;

@Service
public class PickupPointServiceImpl extends ServiceImpl<PickupPointMapper, PickupPoint> implements PickupPointService {
}
