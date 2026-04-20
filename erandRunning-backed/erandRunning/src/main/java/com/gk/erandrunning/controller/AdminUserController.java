package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.RunnerProfile;
import com.gk.erandrunning.entity.User;
import com.gk.erandrunning.service.RunnerProfileService;
import com.gk.erandrunning.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private RunnerProfileService runnerProfileService;

    // 1. 获取用户列表
    @GetMapping("/users/list")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String school,
            @RequestParam(required = false) String studentId) {
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (phone != null && !phone.isEmpty()) wrapper.like(User::getPhone, phone);
        if (school != null && !school.isEmpty()) wrapper.like(User::getSchool, school);
        if (studentId != null && !studentId.isEmpty()) wrapper.like(User::getStudentId, studentId);
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> pageInfo = userService.page(new Page<>(current, size), wrapper);
        return Result.success(pageInfo);
    }

    // 2. 获取黑名单
    @GetMapping("/users/blacklist")
    public Result<Page<User>> getBlacklist(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 0为封禁（黑名单）
        wrapper.eq(User::getStatus, 0);
        wrapper.orderByDesc(User::getUpdateTime);

        Page<User> pageInfo = userService.page(new Page<>(current, size), wrapper);
        return Result.success(pageInfo);
    }

    // 3. 封禁用户
    @PutMapping("/users/{id}/block")
    public Result<String> blockUser(@PathVariable Long id) {
        User user = new User();
        user.setId(id);
        user.setStatus(0); // 封禁
        boolean success = userService.updateById(user);
        return success ? Result.success("该用户已被成功封禁！") : Result.error("封禁失败");
    }

    // 4. 解封用户
    @PutMapping("/users/{id}/unblock")
    public Result<String> unblockUser(@PathVariable Long id) {
        User user = new User();
        user.setId(id);
        user.setStatus(1); // 正常
        boolean success = userService.updateById(user);
        return success ? Result.success("用户已解封") : Result.error("解封失败");
    }

    // 5. 待审核骑手列表
    @GetMapping("/runners/audit/list")
    public Result<Page<RunnerProfile>> getRunnerAuditList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        
        LambdaQueryWrapper<RunnerProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RunnerProfile::getStatus, 1); // 1: 审核中
        wrapper.orderByAsc(RunnerProfile::getCreatedAt);

        Page<RunnerProfile> pageInfo = runnerProfileService.page(new Page<>(current, size), wrapper);
        return Result.success(pageInfo);
    }

    // 6. 审核通过骑手
    @PutMapping("/runners/audit/{id}/pass")
    public Result<String> passRunnerAudit(@PathVariable Long id) {
        RunnerProfile profile = new RunnerProfile();
        profile.setId(id);
        profile.setStatus(2); // 2: 已认证
        boolean success = runnerProfileService.updateById(profile);
        return success ? Result.success("审核已通过") : Result.error("操作失败");
    }

    // 7. 驳回骑手申请 (接收JSON body或参数)
    @PutMapping("/runners/audit/{id}/reject")
    public Result<String> rejectRunnerAudit(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        RunnerProfile profile = new RunnerProfile();
        profile.setId(id);
        profile.setStatus(3); // 3: 审核驳回
        // 建议：未来如果要存reject_reason可以扩展RunnerProfile字段
        boolean success = runnerProfileService.updateById(profile);
        return success ? Result.success("审核已驳回") : Result.error("操作失败");
    }
}
