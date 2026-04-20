¹package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.WalletLog;
import com.gk.erandrunning.service.WalletLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryCommonController {
    
    @Autowired
    private WalletLogService walletLogService;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue();
    }

    @GetMapping("/violations")
    public Result<Map<String, Object>> getViolations(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        List<Map<String, Object>> list = new ArrayList<>();
        // Mock data for violations list
        Map<String, Object> violation = new HashMap<>();
        violation.put("id", 1);
        violation.put("type", "è¶…æ—¶é€è¾¾");
        violation.put("severity", "medium");
        violation.put("status", "processed");
        violation.put("time", "2023-05-18 14:30");
        violation.put("reason", "è®¢å•è¶…è¿‡é¢„è®¡é€è¾¾æ—¶é—´30åˆ†é’Ÿä»¥ä¸Š");
        violation.put("penalty", "æ‰£é™¤5ç§¯åˆ†");
        violation.put("canAppeal", false);
        list.add(violation);
        
        return Result.success(Map.of(
            "list", list,
            "total", 1
        ));
    }

    @GetMapping("/violation/stats")
    public Result<Map<String, Object>> getViolationStats() {
        return Result.success(Map.of(
            "totalViolations", 1,
            "penaltyPoints", 5,
            "appealCount", 0
        ));
    }

    @PostMapping("/violation/appeal")
    public Result appealViolation(@RequestBody Map<String, Object> body) {
        // Mock appeal logic
        return Result.success();
    }
}
6 *cascade086ò*cascade08ò™ *cascade08™î*cascade08î¨ *cascade08¨Æ*cascade08ÆË *cascade08ËÌ*cascade08ÌÍ *cascade08ÍÏ*cascade08ÏĞ *cascade08ĞÒ*cascade08ÒÚ *cascade08Úã*cascade08ã« *cascade08«É*cascade08Éÿ
 *cascade08ÿ
‚*cascade08‚ƒ *cascade08ƒ*cascade08 *cascade08”*cascade08”œ *cascade08œ§*cascade08§¨ *cascade08¨¯*cascade08¯° *cascade08°¹*cascade08¹º *cascade08º»*cascade08»¼ *cascade08¼¿*cascade08¿À *cascade08ÀÂ*cascade08ÂÃ *cascade08ÃÄ*cascade08ÄÇ *cascade08ÇÉ*cascade08ÉÊ *cascade08ÊÌ*cascade08ÌÖ *cascade08Öä*cascade08äë *cascade08ëí*cascade08í÷ *cascade08÷ü*cascade08üş *cascade08şƒ*cascade08ƒ„ *cascade08„‰*cascade08‰— *cascade08—š*cascade08š› *cascade08›*cascade08§ *cascade08§Í*cascade08ÍÑ *cascade08ÑÜ*cascade08ÜŞ *cascade08Şá*cascade08áâ *cascade08âò*cascade08òó *cascade08óŒ*cascade08Œ *cascade08*cascade08‘ *cascade08‘—*cascade08—Ÿ *cascade08Ÿ *cascade08 ¢ *cascade08¢ª*cascade08ª« *cascade08«×*cascade08×Ú *cascade08Úé*cascade08éì *cascade08ìï*cascade08ï÷ *cascade08÷ı*cascade08ış *cascade08ş€*cascade08€Š *cascade08Š¶*cascade08¶º *cascade08ºÃ*cascade08ÃÅ *cascade08ÅÓ*cascade08ÓÔ *cascade08ÔÖ*cascade08ÖÙ *cascade08ÙÚ*cascade08ÚÜ *cascade08Üİ*cascade08İŞ *cascade08Şë*cascade08ëì *cascade08ìî*cascade08îï *cascade08ïõ*cascade08õö *cascade08öù*cascade08ùú *cascade08úû*cascade08ûü *cascade08ü•*cascade08•– *cascade08–›*cascade08›œ *cascade08œ¦*cascade08¦¨ *cascade08¨¯*cascade08¯¾ *cascade08¾À*cascade08ÀÂ *cascade08ÂÈ*cascade08ÈÊ *cascade08ÊÌ*cascade08ÌĞ *cascade08Ğâ*cascade08âõ *cascade08õú*cascade08úş *cascade08ş‹*cascade08‹Œ *cascade08Œ*cascade08£ *cascade08£©*cascade08©ª *cascade08ª¼*cascade08¼½ *cascade08½Å*cascade08ÅÆ *cascade08ÆÙ*cascade08ÙÚ *cascade08ÚÛ*cascade08Û‘ *cascade08‘•*cascade08•– *cascade08–—*cascade08—˜ *cascade08˜›*cascade08›œ *cascade08œ *cascade08 £ *cascade08£¸*cascade08¸¹ *cascade08¹½*cascade08½¾ *cascade08¾À*cascade08ÀÁ *cascade08Áß*cascade08ßà *cascade08àá*cascade08áâ *cascade08âä*cascade08äî *cascade08îó*cascade08ó÷ *cascade08÷*cascade08 *cascade08”*cascade08”• *cascade08•–*cascade08–— *cascade08—³*cascade08³´ *cascade08´¹*cascade08¹» *cascade08»Ü*cascade08ÜŞ *cascade08Ş‹*cascade08‹• *cascade08•«*cascade08«¹ *cascade082vfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/DeliveryCommonController.java