package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.Complaint;
import com.gk.erandrunning.entity.OrderLog;
import com.gk.erandrunning.entity.Orders;
import com.gk.erandrunning.entity.RunnerProfile;
import com.gk.erandrunning.service.ComplaintService;
import com.gk.erandrunning.service.OrderLogService;
import com.gk.erandrunning.service.OrderService;
import com.gk.erandrunning.service.RunnerProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderLogService orderLogService;

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private RunnerProfileService runnerProfileService;

    // 1. 查询所有订单
    @GetMapping("/orders/list")
    public Result<Page<Map<String, Object>>> getOrderList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Orders::getStatus, status);
        }
        wrapper.orderByDesc(Orders::getCreateTime);
        Page<Orders> pageInfo = orderService.page(new Page<>(current, size), wrapper);

        Page<Map<String, Object>> resultPage = new Page<>(pageInfo.getCurrent(), pageInfo.getSize(), pageInfo.getTotal());
        List<Map<String, Object>> records = new ArrayList<>();
        for (Orders order : pageInfo.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("serviceType", order.getServiceType());
            map.put("runnerId", order.getRunnerId());
            map.put("createTime", order.getCreateTime());
            map.put("status", order.getStatus());
            map.put("userId", order.getUserId());
            map.put("totalAmount", order.getTotalAmount());

            if (order.getRunnerId() != null) {
                RunnerProfile runner = runnerProfileService.getOne(
                        new LambdaQueryWrapper<RunnerProfile>().eq(RunnerProfile::getUserId, order.getRunnerId())
                );
                if (runner != null) {
                    map.put("runnerName", runner.getRealName());
                } else {
                    map.put("runnerName", null);
                }
            } else {
                map.put("runnerName", null);
            }

            records.add(map);
        }
        resultPage.setRecords(records);
        return Result.success(resultPage);
    }

    // 2. 订单详情快照 (包含日志等)
    @GetMapping("/orders/{id}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long id) {
        Orders order = orderService.getById(id);
        if (order == null) return Result.error("订单不存在");

        List<OrderLog> logs = orderLogService.list(
                new LambdaQueryWrapper<OrderLog>().eq(OrderLog::getOrderId, id).orderByAsc(OrderLog::getCreateTime)
        );

        Map<String, Object> data = new HashMap<>();
        data.put("order", order);
        data.put("logs", logs);
        // Payments 和 User/Runner 的详情按需补充或在前端调用独立API
        return Result.success(data);
    }

    // 3. 平台强制取消订单
    @PutMapping("/orders/{id}/cancel")
    public Result<String> cancelOrder(@PathVariable Long id) {
        Orders order = orderService.getById(id);
        if (order == null) return Result.error("订单不存在");
        
        if (order.getStatus() == 5 || order.getStatus() == 4) {
             return Result.error("该订单状态不支持取消");
        }

        order.setStatus(5);
        order.setCancelledAt(LocalDateTime.now());
        boolean success = orderService.updateById(order);
        
        if (success) {
            OrderLog log = new OrderLog();
            log.setOrderId(id);
            log.setStatus(5);
            log.setDescription("后台管理员强制取消了该订单");
            log.setCreateTime(LocalDateTime.now());
            orderLogService.save(log);
            return Result.success("订单已强制取消");
        }
        return Result.error("取消失败");
    }

    // 4. 投诉列表查询
    @GetMapping("/complaints/list")
    public Result<Page<Complaint>> getComplaintList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        
        LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Complaint::getStatus, status);
        wrapper.orderByDesc(Complaint::getCreatedAt);

        Page<Complaint> pageInfo = complaintService.page(new Page<>(current, size), wrapper);
        return Result.success(pageInfo);
    }

    // 5. 处理投诉
    @PutMapping("/complaints/{id}/process")
    public Result<String> processComplaint(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String resultNote = payload.get("result");
        Complaint complaint = new Complaint();
        complaint.setId(id);
        complaint.setStatus(2); // 2:已完成
        complaint.setResult(resultNote != null ? resultNote : "管理员已处理");
        
        boolean success = complaintService.updateById(complaint);
        return success ? Result.success("处理成功") : Result.error("处理失败");
    }

    // 6. 获取订单统计数据
    @GetMapping("/orders/stats")
    public Result<Map<String, Object>> getOrderStats() {
        Map<String, Object> result = new HashMap<>();

        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();

        LambdaQueryWrapper<Orders> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(Orders::getCreateTime, todayStart);
        Long todayTotal = orderService.count(todayWrapper);
        result.put("todayTotal", todayTotal);

        LambdaQueryWrapper<Orders> inProgressWrapper = new LambdaQueryWrapper<>();
        inProgressWrapper.eq(Orders::getStatus, 2);
        Long inProgress = orderService.count(inProgressWrapper);
        result.put("inProgress", inProgress);

        return Result.success(result);
    }
}
