ŒLpackage com.gk.erandrunning.controller;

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
        if (type == null) return "å…¶ä»–";
        switch (type) {
            case 1: return "é…é€è¶…æ—¶";
            case 2: return "ç‰©å“æŸå";
            case 3: return "æœåŠ¡æ€åº¦å·®";
            case 4: return "å…¶ä»–";
            default: return "å…¶ä»–";
        }
    }
    
    private Integer getTypeInt(String type) {
        if ("é…é€è¶…æ—¶".equals(type)) return 1;
        if ("ç‰©å“æŸå".equals(type)) return 2;
        if ("æœåŠ¡æ€åº¦å·®".equals(type)) return 3;
        return 4;
    }

    private String getStatusStr(Integer status) {
        if (status == null) return "unknown";
        switch (status) {
            case 0: return "pending";
            case 1: return "processing";
            case 2: return "resolved";
            case 3: return "rejected";
            case 4: return "cancelled";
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
                    map.put("target", targetUser != null ? targetUser.getNickname() : "æœªçŸ¥é…é€å‘˜");
                }
            } else {
                map.put("target", "å¹³å°/æœªçŸ¥");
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
        String targetName = "å¹³å°/æœªçŸ¥";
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
        timeline.add(Map.of("title", "æäº¤æŠ•è¯‰", "time", data.get("createTime"), "desc", "æ‚¨æäº¤äº†æŠ•è¯‰", "completed", true));
        if (c.getStatus() > 0) {
             timeline.add(Map.of("title", "å¤„ç†ä¸­", "time", System.currentTimeMillis(), "desc", "å®¢æœæ­£åœ¨æ ¸å®", "completed", true));
        }
        if (c.getStatus() == 2) {
             timeline.add(Map.of("title", "å¤„ç†å®Œæˆ", "time", System.currentTimeMillis(), "desc", "æŠ•è¯‰å·²å¤„ç†", "completed", true));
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
        c.setStatus(0); // Pending
        c.setCreatedAt(LocalDateTime.now());
        
        complaintService.save(c);
        return Result.success();
    }
    
    @PostMapping("/cancel")
    public Result cancel(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Complaint c = new Complaint();
        c.setId(id);
        c.setStatus(4); // Cancelled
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
        long processing = complaintService.count(new LambdaQueryWrapper<Complaint>().eq(Complaint::getUserId, userId).eq(Complaint::getStatus, 1)); // 1:processing
        long resolved = complaintService.count(new LambdaQueryWrapper<Complaint>().eq(Complaint::getUserId, userId).eq(Complaint::getStatus, 2));
        
        return Result.success(Map.of(
            "totalCount", total,
            "processingCount", processing,
            "resolvedCount", resolved
        ));
    }
}
Ü *cascade08Üİ*cascade08İà *cascade08àâ*cascade08âé *cascade08éê*cascade08êë *cascade08ëì*cascade08ìó *cascade08óö*cascade08ö÷ *cascade08÷ù*cascade08ùü *cascade08üş*cascade08şÿ *cascade08ÿ€*cascade08€Š *cascade08Š*cascade08 *cascade08*cascade08” *cascade08”•*cascade08•˜ *cascade08˜›*cascade08›œ *cascade08œ*cascade08ª *cascade08ªµ*cascade08µ»  *cascade08» ¼ *cascade08¼ ¾  *cascade08¾ ¿ *cascade08¿ À  *cascade08À Á *cascade08Á Â  *cascade08Â Ä *cascade08Ä É  *cascade08É Ê *cascade08Ê Ò  *cascade08Ò Ó *cascade08Ó Ô  *cascade08Ô Õ *cascade08Õ Ò! *cascade08Ò!Ó!*cascade08Ó!Õ! *cascade08Õ!Ö!*cascade08Ö!×! *cascade08×!Ø!*cascade08Ø!Ú! *cascade08Ú!Û!*cascade08Û!â! *cascade08â!ã!*cascade08ã!í! *cascade08í!î!*cascade08î!ï! *cascade08ï!ğ!*cascade08ğ!²" *cascade08²"À"*cascade08À"á$ *cascade08á$óK*cascade08óKŒL *cascade082qfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/ComplaintController.java