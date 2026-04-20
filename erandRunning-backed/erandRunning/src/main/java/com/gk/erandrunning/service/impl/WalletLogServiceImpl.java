package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.WalletLog;
import com.gk.erandrunning.mapper.WalletLogMapper;
import com.gk.erandrunning.service.WalletLogService;
import org.springframework.stereotype.Service;

@Service
public class WalletLogServiceImpl extends ServiceImpl<WalletLogMapper, WalletLog> implements WalletLogService {
}
