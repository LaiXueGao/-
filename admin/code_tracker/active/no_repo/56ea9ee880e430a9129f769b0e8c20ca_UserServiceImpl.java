ıpackage com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.User;
import com.gk.erandrunning.mapper.UserMapper;
import com.gk.erandrunning.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public Result login(Map<String, String> loginMap) {
        String type = loginMap.get("loginType");
        User user = null;

        if ("phone".equals(type)) {
            String phone = loginMap.get("phone");
            String password = loginMap.get("password");
            
            // TODO: Implement password hashing check in real prod. Assuming plain text or handled by separate logic for now.
            // For simplicity, just find by phone
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getPhone, phone);
            user = this.getOne(wrapper);
            
            if (user == null) {
                return Result.error("ç”¨æˆ·ä¸å­˜åœ¨");
            }
            if (!password.equals(user.getPassword())) {
                return Result.error("å¯†ç é”™è¯¯");
            }
        } else if ("wechat".equals(type)) {
            // Mock WeChat login
            String code = loginMap.get("code");
            String openid = "mock_openid_" + code; // Real implementation calls WeChat API
            
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getOpenid, openid);
            user = this.getOne(wrapper);
            
            if (user == null) {
                // Register new user
                user = new User();
                user.setOpenid(openid);
                user.setNickname("User_" + System.currentTimeMillis());
                user.setCreateTime(LocalDateTime.now());
                this.save(user); // Save to get ID
            }
        } else {
            return Result.error("ä¸æ”¯æŒçš„ç™»å½•æ–¹å¼");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("nickname", user.getNickname());
        
        String token = JwtUtils.generateJwt(claims);
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", user);
        
        return Result.success(data);
    }

    @Override
    public Result register(User user) {
        // Check if phone exists
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, user.getPhone());
        if (this.count(wrapper) > 0) {
            return Result.error("è¯¥æ‰‹æœºå·å·²æ³¨å†Œ");
        }

        // Initialize user
        user.setCreateTime(LocalDateTime.now());
        // Balance field removed from Entity
        // if (user.getBalance() == null) {
        //      user.setBalance(new java.math.BigDecimal("0.00"));
        // }
        // Save
        boolean success = this.save(user);
        return success ? Result.success() : Result.error("æ³¨å†Œå¤±è´¥");
    }
}
¥ *cascade08¥«*cascade08«› *cascade08›ª*cascade08ªœ *cascade08œ¨*cascade08¨¯ *cascade08¯¾*cascade08¾È *cascade08Èé *cascade08é*cascade08› *cascade08›Æ *cascade08Æ÷*cascade08÷  *cascade08 £*cascade08£ä *cascade08äç*cascade08çï *cascade08ïı *cascade082ofile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/service/impl/UserServiceImpl.java