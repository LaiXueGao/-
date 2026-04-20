package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.Complaint;
import com.gk.erandrunning.entity.RunnerProfile;
import com.gk.erandrunning.entity.User;
import com.gk.erandrunning.service.ComplaintService;
import com.gk.erandrunning.service.RunnerProfileService;
import com.gk.erandrunning.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaint")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private UserService userService;

    @Autowired
    private RunnerProfileService runnerProfileService;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue();
    }
    
    // --- Helper for Type and Status string mapping ---
    private String getTypeStr(Integer type) {
        if (type == null) return "其他";
        switch (type) {
            case 1: return "配送超时";
            case 2: return "物品损坏";
            case 3: return "服务态度差";
            case 4: return "其他";
            default: return "其他";
        }
    }
    
    private Integer getTypeInt(String type) {
        if ("配送超时".equals(type)) return 1;
        if ("物品损坏".equals(type)) return 2;
        if ("服务态度差".equals(type)) return 3;
        return 4;
    }

    private String getStatusStr(Integer status) {
        if (status == null) return "unknown";
        switch (status) {
            case 0: return "cancelled";
            case 1: return "processing";
            case 2: return "resolved";
            default: return "unknown";
        }
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {

        Long userId = getUserId(request);
        Page<Complaint> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Complaint::getUserId, userId);
        wrapper.orderByDesc(Complaint::getCreatedAt);

        Page<Complaint> resultPage = complaintService.page(pageParam, wrapper);
        List<Map<String, Object>> list = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Complaint c : resultPage.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());

            // Target Name Resolution
            if (c.getTargetRunnerId() != null) {
                RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>()
                        .eq(RunnerProfile::getUserId, c.getTargetRunnerId()));
                if (profile != null && profile.getRealName() != null) {
                    map.put("target", profile.getRealName());
                } else {
                    User targetUser = userService.getById(c.getTargetRunnerId());
                    map.put("target", targetUser != null ? targetUser.getNickname() : "未知配送员");
                }
            } else {
                map.put("target", "平台/未知");
            }

            map.put("type", getTypeStr(c.getType()));
            map.put("content", c.getContent());
            map.put("images", c.getImages());
            map.put("status", getStatusStr(c.getStatus()));
            map.put("result", c.getResult());
            
            if (c.getCreatedAt() != null) {
                map.put("createTime", c.getCreatedAt().format(dtf));
            }

            list.add(map);
        }

        return Result.success(Map.of(
                "list", list,
                "total", resultPage.getTotal()
        ));
    }

    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(@RequestParam Long id) {
        Complaint c = complaintService.getById(id);
        if (c == null) return Result.error("Complaint not found");

        Map<String, Object> data = new HashMap<>();
        data.put("complaintId", c.getId());
        data.put("orderId", c.getOrderId());
        
        // Resolve Target
        String targetName = "平台/未知";
        if (c.getTargetRunnerId() != null) {
            RunnerProfile profile = runnerProfileService.getOne(new LambdaQueryWrapper<RunnerProfile>().eq(RunnerProfile::getUserId, c.getTargetRunnerId()));
            if(profile != null) targetName = profile.getRealName();
            else {
                User u = userService.getById(c.getTargetRunnerId());
                if(u != null) targetName = u.getNickname();
            }
        }
        data.put("target", targetName);
        data.put("type", getTypeStr(c.getType()));
        data.put("status", getStatusStr(c.getStatus()));
        
        if(c.getCreatedAt() != null) {
             data.put("createTime", c.getCreatedAt().toInstant(ZoneOffset.of("+8")).toEpochMilli()); // Timestamp
        }
        // updateTime missing in Entity/DB potentially, using createdAt or adding field. 
        // For now use mock or same time.
        data.put("updateTime", System.currentTimeMillis()); 

        data.put("content", c.getContent());
        data.put("images", c.getImages());
        
        // Mock Timeline
        List<Map<String, Object>> timeline = new ArrayList<>();
        timeline.add(Map.of("title", "提交投诉", "time", data.get("createTime"), "desc", "您提交了投诉", "completed", true));
        if (c.getStatus() > 0) {
             timeline.add(Map.of("title", "处理中", "time", System.currentTimeMillis(), "desc", "客服正在核实", "completed", true));
        }
        if (c.getStatus() == 2) {
             timeline.add(Map.of("title", "处理完成", "time", System.currentTimeMillis(), "desc", "投诉已处理", "completed", true));
        }
        data.put("timeline", timeline);
        
        data.put("result", c.getResult());
        data.put("resultImages", new ArrayList<>()); // Mock
        data.put("resultTime", null);
        data.put("contact", Map.of("phone", "400-123-4567", "email", "help@erand.com"));

        return Result.success(data);
    }

    @PostMapping("/create")
    public Result create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        Complaint c = new Complaint();
        c.setUserId(userId);
        if(body.get("orderId") != null) {
             // If orderId comes as string "ORD...", parse long or keep string? DB is Long.
             // Assuming parsed or pure ID. For safety try parse if string contains "ORD"
             String oidStr = body.get("orderId").toString();
             if(oidStr.startsWith("ORD")) oidStr = oidStr.replace("ORD", ""); // simplistic filter
             // Better: frontend sends real ID. Assuming real ID for now.
             try {
                 c.setOrderId(Long.valueOf(oidStr));
             } catch (Exception e) {}
        }
        
        c.setType(getTypeInt((String) body.get("type")));
        c.setContent((String) body.get("content"));
        c.setImages(body.get("images")); // FastJSON handler
        c.setStatus(1); // 1: Processing
        c.setCreatedAt(LocalDateTime.now());
        
        complaintService.save(c);
        return Result.success();
    }
    
    @PostMapping("/cancel")
    public Result cancel(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Complaint c = new Complaint();
        c.setId(id);
        c.setStatus(0); // 0: Cancelled
        complaintService.updateById(c);
        return Result.success();
    }

    @PostMapping("/evaluate")
    public Result evaluate(@RequestBody Map<String, Object> body) {
        // Logic to save satisfaction rating for complaint handling
        // Not in DB schema yet, mock success
        return Result.success();
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(HttpServletRequest request) {
        Long userId = getUserId(request);
        long total = complaintService.count(new LambdaQueryWrapper<Complaint>().eq(Complaint::getUserId, userId));
        long processing = complaintService.count(new LambdaQueryWrapper<Complaint>().eq(Complaint::getUserId, userId).eq(Complaint::getStatus, 1));
        long resolved = complaintService.count(new LambdaQueryWrapper<Complaint>().eq(Complaint::getUserId, userId).eq(Complaint::getStatus, 2));
        
        return Result.success(Map.of(
            "totalCount", total,
            "processingCount", processing,
            "resolvedCount", resolved
        ));
    }
}
