package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.Complaint;
import com.gk.erandrunning.entity.Review;
import com.gk.erandrunning.entity.User;
import com.gk.erandrunning.service.ComplaintService;
import com.gk.erandrunning.service.ReviewService;
import com.gk.erandrunning.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@CrossOrigin
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ComplaintService complaintService;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return ((Integer) JwtUtils.parseJWT(token).get("id")).longValue();
    }

    @GetMapping("/profile")
    public Result<Map<String, Object>> getProfile(HttpServletRequest request) {
        Long userId = getUserId(request);
        User user = userService.getById(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("nickname", user.getNickname());
        data.put("avatar", user.getAvatarUrl());
        data.put("phone", user.getPhone());
        
        // Mock levels and points
        data.put("memberLevel", "æ™®é€šä¼šå‘˜"); 
        data.put("points", 0);
        
        // Count stats
        long reviewCount = reviewService.count(new LambdaQueryWrapper<Review>().eq(Review::getUserId, userId));
        long complaintCount = complaintService.count(new LambdaQueryWrapper<Complaint>().eq(Complaint::getUserId, userId));
        
        data.put("reviewCount", reviewCount);
        data.put("complaintCount", complaintCount);
        data.put("aftersaleCount", complaintCount); // user didn't specify diff, assuming similar to complaint

        return Result.success(data);
    }

    @PutMapping("/profile")
    public Result updateProfile(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        User user = new User();
        user.setId(userId);
        
        if (body.containsKey("nickname")) {
            user.setNickname((String) body.get("nickname"));
        }
        if (body.containsKey("avatar")) {
            user.setAvatarUrl((String) body.get("avatar"));
        }
        
        boolean success = userService.updateById(user);
        return success ? Result.success() : Result.error("Update failed");
    }

    @PostMapping("/upload/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newName = UUID.randomUUID().toString() + extension;
        
        String uploadDir = "d:/erandRunning-backed/erandRunning/src/main/resources/static/images/";
        File dir = new File(uploadDir);
        if(!dir.exists()) dir.mkdirs();
        
        file.transferTo(new File(uploadDir + newName));
        
        String url = "http://localhost:8080/images/" + newName;
        return Result.success(Map.of("url", url));
    }
}
6 *cascade086®*cascade08®ğ *cascade08ğÉ*cascade08ÉÍ *cascade08Í¶*cascade08¶ü *cascade08ü—*cascade08—Æ *cascade08ÆÈ*cascade08ÈÔÔã *cascade08ãå*cascade08åç *cascade08çè*cascade08èé *cascade08éê*cascade08êë *cascade08ëî*cascade08îñ *cascade08ñò*cascade08òó *cascade08óô*cascade08ôõ *cascade08õö*cascade08öø *cascade08øù*cascade08ùú *cascade08úû*cascade08ûü *cascade08üı*cascade08ış *cascade08ş*cascade08ƒ *cascade08ƒ„*cascade08„… *cascade08…‡*cascade08‡Š *cascade08Š*cascade08 *cascade08’*cascade08’“ *cascade08“˜*cascade08˜ *cascade08Ÿ*cascade08Ÿ£ *cascade08£¤*cascade08¤§ *cascade08§¨*cascade08¨¯ *cascade08¯°*cascade08°± *cascade08±²*cascade08²´ *cascade08´µ*cascade08µ¶ *cascade08¶·*cascade08·¸ *cascade08¸º*cascade08º» *cascade08»¼*cascade08¼¿ *cascade08¿À*cascade08ÀÂ *cascade08ÂÄ*cascade08ÄÇ *cascade08ÇÈ*cascade08ÈË *cascade08ËÍ*cascade08ÍÎ *cascade08ÎÏ*cascade08ÏĞ *cascade08ĞÑ*cascade08ÑÓ *cascade08ÓÖ*cascade08Ö× *cascade08×Ú*cascade08Úà *cascade08àç*cascade08çé *cascade08éî*cascade08îğ *cascade08ğñ*cascade08ñò *cascade08òø*cascade08øû *cascade08ûü*cascade08üş *cascade08ş…	*cascade08…	†	 *cascade08†	‡	*cascade08‡	ˆ	 *cascade08ˆ	‰	*cascade08‰	‹	 *cascade08‹		*cascade08	‘	 *cascade08‘	”	*cascade08”		 *cascade08	Ÿ	*cascade08Ÿ	£	 *cascade08£	¤	*cascade08¤	§	 *cascade08§	¨	*cascade08¨	«	 *cascade08«	¬	*cascade08¬	¯	 *cascade08¯	°	*cascade08°	µ	 *cascade08µ	¶	*cascade08¶	·	 *cascade08·	½	*cascade08½	À	 *cascade08À	Å	*cascade08Å	Æ	 *cascade08Æ	Ë	*cascade08Ë	Í	 *cascade08Í	Ö	*cascade08Ö	Ø	 *cascade08Ø	Û	*cascade08Û	ç	 *cascade08ç	é	*cascade08é	ë	 *cascade08ë	í	*cascade08í	î	 *cascade08î	ğ	*cascade08ğ	ó	 *cascade08ó	ô	*cascade08ô	õ	 *cascade08õ	ø	*cascade08ø	ù	 *cascade08ù	û	*cascade08û	ü	 *cascade08ü	ı	*cascade08ı	ş	 *cascade08ş	„
*cascade08„
…
 *cascade08…
Œ
*cascade08Œ

 *cascade08

*cascade08

 *cascade08
‘
*cascade08‘
’
 *cascade08’
“
*cascade08“
•
 *cascade08•
—
*cascade08—
˜
 *cascade08˜

*cascade08

 *cascade08
Ÿ
*cascade08Ÿ
 
 *cascade08 
¢
*cascade08¢
£
 *cascade08£
¤
*cascade08¤
¦
 *cascade08¦
©
*cascade08©
¯
 *cascade08¯
²
*cascade08²
ã
 *cascade08ã
ò
*cascade08ò
ó
 *cascade08ó
ö
*cascade08ö
ª *cascade08ª«*cascade08«¯ *cascade08¯²*cascade08²³ *cascade08³·*cascade08·» *cascade08»¾*cascade08¾¿ *cascade08¿Â*cascade08ÂÉ *cascade08ÉÍ*cascade08ÍÕ *cascade08ÕÖ*cascade08ÖØ *cascade08ØÙ*cascade08ÙÚ *cascade08ÚŞ*cascade08Şß *cascade08ßà*cascade08àá *cascade08áã*cascade08ãå *cascade08åê*cascade08êì *cascade08ìï*cascade08ïğ *cascade08ğñ*cascade08ñò *cascade08ò÷*cascade08÷ø *cascade08øû*cascade08ûü *cascade08üı*cascade08ı‡ *cascade08‡‰*cascade08‰Š *cascade08Š*cascade08‘ *cascade08‘“*cascade08“” *cascade08”—*cascade08—› *cascade08›œ*cascade08œ *cascade08 *cascade08 ¡ *cascade08¡¤*cascade08¤¥ *cascade08¥«*cascade08«­ *cascade08­®*cascade08®¯ *cascade08¯¼*cascade08¼Æ *cascade08ÆÈ*cascade08ÈÉ *cascade08ÉØ*cascade08ØÙ *cascade08Ùø*cascade08øù *cascade08ùû*cascade08ûü *cascade08ü‡*cascade08‡ˆ *cascade08ˆ‰*cascade08‰Š *cascade08Š*cascade08 *cascade08‘*cascade08‘’ *cascade08’˜*cascade08˜™ *cascade08™œ*cascade08œ *cascade08¯*cascade08¯° *cascade08°³*cascade08³µ *cascade08µ·*cascade08·» *cascade08»½*cascade08½¾ *cascade08¾Â*cascade08ÂÃ *cascade08ÃÄ*cascade08ÄÅ *cascade08ÅÔ*cascade08ÔÖ *cascade08ÖÙ*cascade08ÙÚ *cascade08ÚŞ*cascade08Şà *cascade08àá*cascade08áâ *cascade08âä*cascade08äæ *cascade08æç*cascade08çè *cascade08èé*cascade08éê *cascade08êñ*cascade08ñò *cascade08òó*cascade08ó‰ *cascade08‰‹*cascade08‹Œ *cascade08Œ*cascade08‘ *cascade08‘—*cascade08—˜ *cascade08˜›*cascade08›œ *cascade08œ*cascade08 *cascade08Ÿ*cascade08Ÿ  *cascade08 ¦*cascade08¦§ *cascade08§ª*cascade08ª¬ *cascade08¬³*cascade08³´ *cascade08´·*cascade08·¸ *cascade08¸º*cascade08º¼ *cascade08¼Ò*cascade08ÒÓ *cascade08Óá*cascade08áâ *cascade08âã*cascade08ãå *cascade08åç*cascade08çè *cascade08èê*cascade08êë *cascade08ëì*cascade08ìî *cascade08îï*cascade08ïğ *cascade08ğó*cascade08óş *cascade08ş*cascade08† *cascade08†‹*cascade08‹Œ *cascade08Œ*cascade08 *cascade08’*cascade08’“ *cascade08“¦*cascade08¦§ *cascade08§±*cascade08±´ *cascade08´Ä*cascade08ÄÅ *cascade08ÅÔ*cascade08ÔÖ *cascade08ÖÜ*cascade08ÜŞ *cascade08Şá*cascade08áä *cascade08äè*cascade08èé *cascade08éô*cascade08ô÷ *cascade08÷û*cascade08ûı *cascade08ıÿ*cascade08ÿ† *cascade08†‡*cascade08‡’ *cascade08’–*cascade08–— *cascade08—¥*cascade08¥¦ *cascade08¦§*cascade08§¨ *cascade08¨²*cascade08²´ *cascade08´¸*cascade08¸¹ *cascade08¹À*cascade08ÀÂ *cascade08ÂÇ*cascade08ÇÈ *cascade08ÈÊ*cascade08ÊË *cascade08ËÚ*cascade08ÚÛ *cascade08ÛÜ*cascade08Üİ *cascade08İã*cascade08ãä *cascade08äé*cascade08éê *cascade08êë*cascade08ëì *cascade08ìõ*cascade08õö *cascade08öı*cascade08ış *cascade08şÿ*cascade08ÿ€ *cascade08€*cascade08‚ *cascade08‚…*cascade08…Œ *cascade08Œ‘*cascade08‘˜ *cascade08˜£*cascade08£¥ *cascade08¥«*cascade08«­ *cascade08­°*cascade08°± *cascade08±²*cascade08²³ *cascade08³¹*cascade08¹º *cascade08º»*cascade08»¼ *cascade08¼Ì*cascade08ÌÍ *cascade08ÍÎ*cascade08ÎÏ *cascade08ÏÒ*cascade08ÒÓ *cascade08Óã*cascade08ãä *cascade08äî*cascade08îï *cascade08ïñ*cascade08ñı *cascade08ı‡*cascade08‡ˆ *cascade08ˆ”*cascade08”• *cascade08•—*cascade08—™ *cascade08™›*cascade08›œ *cascade08œ *cascade08 ¡ *cascade08¡¢*cascade08¢£ *cascade08£¤*cascade08¤¥ *cascade08¥«*cascade08«¬ *cascade08¬®*cascade08®¯ *cascade08¯¿*cascade08¿À *cascade08ÀÅ*cascade08ÅÆ *cascade08ÆÎ*cascade08ÎÏ *cascade08ÏÖ*cascade08Ö× *cascade08×Ù*cascade08ÙÚ *cascade08Úç*cascade08çı *cascade08ı*cascade08‚ *cascade08‚„*cascade08„… *cascade08…ˆ*cascade08ˆà *cascade08àæ*cascade08æç *cascade08çë*cascade08ëì *cascade08ìï*cascade08ïğ *cascade08ğø*cascade08ø¡ *cascade08¡£*cascade08£¦ *cascade08¦¨*cascade08¨© *cascade08©¬*cascade08¬² *cascade08²´*cascade08´¶ *cascade08¶¸*cascade08¸¹ *cascade08¹¼*cascade08¼½ *cascade08½¿*cascade08¿Á *cascade08ÁÍ*cascade08ÍÎ *cascade08ÎÑ*cascade08ÑÓ *cascade08ÓÔ*cascade08ÔÕ *cascade08ÕØ*cascade08ØÙ *cascade08Ùà*cascade08àí *cascade08íø*cascade08øş *cascade08ş*cascade08‘ *cascade08‘–*cascade08–˜ *cascade08˜Ÿ*cascade08Ÿ¡ *cascade08¡¦*cascade08¦§ *cascade08§±*cascade08±² *cascade08²´*cascade08´µ *cascade08µÆ*cascade08ÆÇ *cascade08ÇÉ*cascade08ÉÍ *cascade08ÍĞ*cascade08ĞÑ *cascade08ÑÔ*cascade08ÔÕ *cascade08ÕÛ*cascade08ÛÜ *cascade08Üİ*cascade08İŞ *cascade08Şã*cascade08ãé *cascade08éê*cascade08êë *cascade08ëñ*cascade08ñô *cascade08ô’*cascade08’“ *cascade08“”*cascade08”– *cascade08–—*cascade08—˜ *cascade08˜œ*cascade08œ *cascade08*cascade08Ÿ *cascade08Ÿ¨*cascade08¨© *cascade08©«*cascade08«­ *cascade08­±*cascade08±Á *cascade08ÁÖ*cascade08Ö× *cascade08×Ü*cascade08Üİ *cascade08İã*cascade08ãä *cascade08äæ*cascade08æè *cascade08èı*cascade08ı‹ *cascade08‹‹*cascade08‹ *cascade082lfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/UserController.java