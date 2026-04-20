package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.Withdrawal;
import com.gk.erandrunning.mapper.WithdrawalMapper;
import com.gk.erandrunning.service.WithdrawalService;
import org.springframework.stereotype.Service;

@Service
public class WithdrawalServiceImpl extends ServiceImpl<WithdrawalMapper, Withdrawal> implements WithdrawalService {
}
