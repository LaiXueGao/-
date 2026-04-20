package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.RunnerProfile;
import com.gk.erandrunning.mapper.RunnerProfileMapper;
import com.gk.erandrunning.service.RunnerProfileService;
import org.springframework.stereotype.Service;

@Service
public class RunnerProfileServiceImpl extends ServiceImpl<RunnerProfileMapper, RunnerProfile> implements RunnerProfileService {
}
