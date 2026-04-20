package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.PointsLog;
import com.gk.erandrunning.mapper.PointsLogMapper;
import com.gk.erandrunning.service.PointsLogService;
import org.springframework.stereotype.Service;

@Service
public class PointsLogServiceImpl extends ServiceImpl<PointsLogMapper, PointsLog> implements PointsLogService {
}
