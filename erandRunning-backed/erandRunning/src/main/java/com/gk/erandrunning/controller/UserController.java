package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.Complaint;
import com.gk.erandrunning.entity.Review;
import com.gk.erandrunning.entity.User;
import com.gk.erandrunning.service.ComplaintService;
import com.gk.erandrunning.service.PointsAccountService;
import com.gk.erandrunning.service.ReviewService;
import com.gk.erandrunning.service.UserService;
import com.gk.erandrunning.entity.PointsAccount;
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

    @Autowired
    private PointsAccountService pointsAccountService;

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
        
        // 获取真实积分
        PointsAccount pointsAccount = pointsAccountService.getByUserId(userId);
        data.put("points", pointsAccount.getPoints());
        
        // 计算会员等级 (简单逻辑)
        String level = "普通会员";
        if (pointsAccount.getPoints() >= 1000) level = "钻石会员";
        else if (pointsAccount.getPoints() >= 500) level = "黄金会员";
        else if (pointsAccount.getPoints() >= 200) level = "白银会员";
        data.put("memberLevel", level);
        
        // 统计各项数据
        long reviewCount = reviewService.count(new LambdaQueryWrapper<Review>().eq(Review::getUserId, userId));
        long complaintCount = complaintService.count(new LambdaQueryWrapper<Complaint>().eq(Complaint::getUserId, userId));
        // 假设状态为 0 或 1 的投诉计入“售后申请中”
        long activeAftersale = complaintService.count(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getUserId, userId)
                .in(Complaint::getStatus, 0, 1));
        
        data.put("reviewCount", reviewCount);
        data.put("complaintCount", complaintCount);
        data.put("aftersaleCount", activeAftersale);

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

    @GetMapping("/reviews")
    public Result getReviews(HttpServletRequest request) {
        Long userId = getUserId(request);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getUserId, userId)
               .orderByDesc(Review::getCreateTime);
        return Result.success(reviewService.list(wrapper));
    }
}
