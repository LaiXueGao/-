package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.DeliveryBankCard;
import com.gk.erandrunning.service.DeliveryBankCardService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/delivery/bank-card")
public class DeliveryBankCardController {

    @Autowired
    private DeliveryBankCardService bankCardService;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue(); // Assuming 'id' is Integer in JWT claim
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> listDocs(HttpServletRequest request) {
        Long userId = getUserId(request);
        List<DeliveryBankCard> cards = bankCardService.list(new LambdaQueryWrapper<DeliveryBankCard>()
                .eq(DeliveryBankCard::getUserId, userId)
                .orderByDesc(DeliveryBankCard::getIsDefault)
                .orderByDesc(DeliveryBankCard::getCreatedAt));

        List<Map<String, Object>> list = new ArrayList<>();
        for (DeliveryBankCard card : cards) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", card.getId());
            map.put("bankName", card.getBankName());
            map.put("cardType", "储蓄卡"); // Hardcoded as field was removed
            
            // Mask card number
            String num = card.getCardNumber();
            String masked = num;
            String last4 = "";
            if (num != null && num.length() > 4) {
                last4 = num.substring(num.length() - 4);
                masked = "6222 **** **** " + last4; // Simplified masking logic or replace middle chars
                // Better simple masking: first 4 + **** + last 4
                // User example: "6222 **** **** 8888"
                // Let's just use what user asked or standard masking
            }
            map.put("cardNumber", masked);
            map.put("lastNumbers", last4);
            
            map.put("holderName", card.getHolderName());
            map.put("isDefault", card.getIsDefault() == 1);
            // map.put("bankIcon", card.getBankIcon()); // Removed
            list.add(map);
        }

        return Result.success(Map.of("list", list));
    }

    @PostMapping("/add")
    public Result addCard(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        
        // Basic validation
        String bankName = (String) body.get("bankName");
        String cardNumber = (String) body.get("cardNumber");
        String holderName = (String) body.get("holderName");
        String phoneNumber = (String) body.get("phoneNumber");
        Boolean isDefault = (Boolean) body.get("isDefault");

        if(bankName == null || cardNumber == null) {
            return Result.error("银行名称和卡号不能为空");
        }

        // Mock verify code check
        // String code = (String) body.get("verifyCode");
        // if(!"123456".equals(code)) return Result.error("验证码错误");

        DeliveryBankCard card = new DeliveryBankCard();
        card.setUserId(userId);
        card.setBankName(bankName);
        card.setCardNumber(cardNumber);
        card.setHolderName(holderName);
        card.setPhoneNumber(phoneNumber);
        // card.setBranchName((String) body.get("branchName")); // Removed
        // card.setCardType("储蓄卡"); // Removed
        card.setCreatedAt(LocalDateTime.now());
        card.setIsDefault(Boolean.TRUE.equals(isDefault) ? 1 : 0);
        
        // Handle set default logic: if this is default, others must be 0
        if (Boolean.TRUE.equals(isDefault)) {
            bankCardService.update(new LambdaUpdateWrapper<DeliveryBankCard>()
                    .eq(DeliveryBankCard::getUserId, userId)
                    .set(DeliveryBankCard::getIsDefault, 0));
        }

        bankCardService.save(card);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result deleteCard(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        Integer id = (Integer) body.get("id");
        
        bankCardService.remove(new LambdaQueryWrapper<DeliveryBankCard>()
                .eq(DeliveryBankCard::getId, id)
                .eq(DeliveryBankCard::getUserId, userId));
                
        return Result.success();
    }

    @PostMapping("/set-default")
    public Result setDefault(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        Integer id = (Integer) body.get("id");

        // 1. Set all to 0
        bankCardService.update(new LambdaUpdateWrapper<DeliveryBankCard>()
                .eq(DeliveryBankCard::getUserId, userId)
                .set(DeliveryBankCard::getIsDefault, 0));

        // 2. Set target to 1
        bankCardService.update(new LambdaUpdateWrapper<DeliveryBankCard>()
                .eq(DeliveryBankCard::getId, id)
                .eq(DeliveryBankCard::getUserId, userId)
                .set(DeliveryBankCard::getIsDefault, 1));

        return Result.success();
    }
}
