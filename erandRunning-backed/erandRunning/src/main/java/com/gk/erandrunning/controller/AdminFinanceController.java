package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.WalletLog;
import com.gk.erandrunning.entity.Withdrawal;
import com.gk.erandrunning.service.WalletLogService;
import com.gk.erandrunning.service.WithdrawalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminFinanceController {

    @Autowired
    private WalletLogService walletLogService;

    @Autowired
    private WithdrawalService withdrawalService;

    // 1. 平台资金流水查询 (wallet-logs)
    @GetMapping("/finance/wallet-logs")
    public Result<Page<WalletLog>> getWalletLogs(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type) {
        
        LambdaQueryWrapper<WalletLog> wrapper = new LambdaQueryWrapper<>();
        if (type != null) wrapper.eq(WalletLog::getType, type);
        wrapper.orderByDesc(WalletLog::getCreatedAt);

        Page<WalletLog> pageInfo = walletLogService.page(new Page<>(current, size), wrapper);
        return Result.success(pageInfo);
    }

    // 2. 提现申请列表查询
    @GetMapping("/withdrawals/list")
    public Result<Page<Withdrawal>> getWithdrawalList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        
        LambdaQueryWrapper<Withdrawal> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Withdrawal::getStatus, status);
        wrapper.orderByDesc(Withdrawal::getCreatedAt);

        Page<Withdrawal> pageInfo = withdrawalService.page(new Page<>(current, size), wrapper);
        return Result.success(pageInfo);
    }

    // 3. 处理提现 (打款/驳回)
    @PutMapping("/withdrawals/{id}/process")
    public Result<String> processWithdrawal(
            @PathVariable Long id, 
            @RequestBody Map<String, Object> payload) {
        
        Integer actionStatus = (Integer) payload.get("status"); // 1: 通过已打款, 2: 驳回
        String reason = (String) payload.get("rejectReason");

        Withdrawal withdrawal = withdrawalService.getById(id);
        if (withdrawal == null || withdrawal.getStatus() != 0) {
            return Result.error("无效的提现记录或已处理");
        }

        withdrawal.setStatus(actionStatus);
        if (actionStatus == 2) {
            withdrawal.setRejectReason(reason != null ? reason : "驳回申请");
            // 这里通常退还余额到钱包（需集成WalletService逻辑）
        }
        withdrawal.setCompletedAt(LocalDateTime.now());
        boolean success = withdrawalService.updateById(withdrawal);

        return success ? Result.success("处理提现请求成功") : Result.error("处理失败");
    }
}
