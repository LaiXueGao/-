ıpackage com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.Coupon;
import com.gk.erandrunning.entity.UserCoupon;
import com.gk.erandrunning.service.CouponService;
import com.gk.erandrunning.service.UserCouponService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coupon")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @Autowired
    private UserCouponService userCouponService;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue();
    }

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> my(@RequestParam(required = false) String status, HttpServletRequest request) {
        Long userId = getUserId(request);
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId);
        if(status != null && !status.equals("null") && !status.trim().isEmpty()) {
            try {
                wrapper.eq(UserCoupon::getStatus, Integer.valueOf(status));
            } catch (NumberFormatException e) {
                // Ignore invalid status
            }
        }
        
        List<UserCoupon> userCoupons = userCouponService.list(wrapper);
        List<Map<String, Object>> resultList = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (UserCoupon uc : userCoupons) {
            Coupon coupon = couponService.getById(uc.getCouponId());
            if (coupon != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", uc.getId().toString()); // Return UserCoupon ID as the main ID for frontend list key
                map.put("name", coupon.getName());
                
                // Description and Condition logic
                BigDecimal min = coupon.getMinSpend();
                if (min != null && min.compareTo(BigDecimal.ZERO) > 0) {
                     map.put("condition", "Êª°" + min + "ÂÖÉÂèØÁî®");
                     map.put("desc", "Êª°ÂáèÂà∏");
                } else {
                     map.put("condition", "Êó†Èó®Êßõ");
                     map.put("desc", "Êó†Èó®Êßõ‰ΩøÁî®");
                }
                
                map.put("value", coupon.getAmount());
                if(coupon.getEndTime() != null) {
                    map.put("expireDate", coupon.getEndTime().format(dtf));
                }
                
                // Keep original fields just in case
                map.put("status", uc.getStatus());
                
                resultList.add(map);
            }
        }
        
        return Result.success(resultList);
    }
}
î *cascade08î√*cascade08√À *cascade08ÀÇ*cascade08Çˇ *cascade08ˇã *cascade08ã’*cascade08’Å *cascade08Åô *cascade08ô∞*cascade08∞¬ *cascade08¬Ü	*cascade08Ü	ç *cascade08çè*cascade08èê *cascade08êï*cascade08ïñ *cascade08ñ†*cascade08†≥ *cascade08≥≈*cascade08≈∆ *cascade08∆ *cascade08 ∫ *cascade08∫æ*cascade08æÄ *cascade08ÄÑ*cascade08Ñ∫ *cascade08∫*cascade08Å *cascade08Åò*cascade08ò£ *cascade08£ß*cascade08ß∫ *cascade08∫ *cascade08 — *cascade08—“*cascade08“” *cascade08”Ω*cascade08Ω“ *cascade08“‰*cascade08‰Â *cascade08ÂÔ*cascade08Ô *cascade08ê*cascade08êë *cascade08ë¬*cascade08¬√ *cascade08√—*cascade08—“ *cascade08“Ë *cascade08Ë¨*cascade08¨ƒ *cascade08ƒ∆ *cascade08∆Õ*cascade08ÕŒ *cascade08Œ’*cascade08’÷ *cascade08÷º*cascade08ºæ *cascade08æŸ*cascade08Ÿ⁄ *cascade08⁄ì*cascade08ìî *cascade08î® *cascade08®≥*cascade08≥π *cascade08π¿*cascade08¿¡ *cascade08¡¬ *cascade08¬∆*cascade08∆« *cascade08«Œ *cascade08Œ›*cascade08›· *cascade08·Ï*cascade08ÏÌ *cascade08Ì*cascade08Ò *cascade08ÒÚ*cascade08Úç *cascade08çé *cascade08éë*cascade08ëî *cascade08îï *cascade08ïú*cascade08úù *cascade08ùû *cascade08û¢*cascade08¢∏ *cascade08∏”*cascade08”’ *cascade08’◊*cascade08◊ÿ *cascade08ÿŸ*cascade08Ÿ⁄ *cascade08⁄Ö*cascade08ÖÜ *cascade08Üé*cascade08éô *cascade08ô∫*cascade08∫ª *cascade08ª”*cascade08”‘ *cascade08‘÷*cascade08÷◊ *cascade08◊Ê*cascade08ÊÁ *cascade08ÁÎ*cascade08ÎÏ *cascade08ÏÓ*cascade08ÓÄ *cascade08ÄÖ*cascade08Öé *cascade08éè*cascade08èë *cascade08ëì*cascade08ìî *cascade08îó*cascade08óö *cascade08ö¢*cascade08¢£ *cascade08£§*cascade08§• *cascade08•≥*cascade08≥∑ *cascade08∑º*cascade08º” *cascade08”‘ *cascade08‘÷ *cascade08÷Ÿ*cascade08Ÿ‹ *cascade08‹ú*cascade08úù *cascade08ù§*cascade08§¶ *cascade08¶®*cascade08®™ *cascade08™´*cascade08´¨ *cascade08¨’*cascade08’÷*cascade08÷⁄*cascade08⁄€ *cascade08€Ù*cascade08Ùà *cascade08à≠*cascade08≠∂ *cascade08∂∑*cascade08∑∏ *cascade08∏∫*cascade08∫æ *cascade08æø *cascade08ø∆*cascade08∆« *cascade08«» *cascade08»Õ*cascade08ÕŒ *cascade08Œ*cascade08Ò *cascade08ÒÙ*cascade08Ù˙ *cascade08˙Ç*cascade08ÇÉ *cascade08ÉÖ*cascade08Öá *cascade08áã*cascade08ãû *cascade08ûü *cascade08ü• *cascade08•ß*cascade08ß® *cascade08®≠*cascade08≠ƒ *cascade08ƒ–*cascade08–‰ *cascade08‰ø*cascade08ø» *cascade08»  *cascade08 ›*cascade08›ﬁ *cascade08ﬁÛ *cascade08ÛÁ *cascade08Áı *cascade082nfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/CouponController.java