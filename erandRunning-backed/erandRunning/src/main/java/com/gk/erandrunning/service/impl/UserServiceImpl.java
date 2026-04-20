package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.User;
import com.gk.erandrunning.mapper.UserMapper;
import com.gk.erandrunning.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${wechat.mini-program.appid}")
    private String wechatAppId;

    @Value("${wechat.mini-program.secret}")
    private String wechatSecret;

    @Override
    public Result login(Map<String, String> loginMap) {
        String type = loginMap.get("loginType");
        User user = null;

        if ("phone".equals(type)) {
            String phone = loginMap.get("phone");
            String code = loginMap.get("code");
            
            // 模拟验证码校验
            if (!"123456".equals(code)) {
                return Result.error("验证码错误");
            }
            
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getPhone, phone);
            user = this.getOne(wrapper);
            
            if (user == null) {
                // 自动注册新用户
                user = new User();
                user.setPhone(phone);
                user.setNickname("用户_" + phone.substring(7));
                user.setAvatarUrl("/static/default-avatar.png");
                user.setStatus(1);
                user.setCreateTime(LocalDateTime.now());
                this.save(user);
            }
        } else if ("wechat".equals(type)) {
            // Real WeChat login calling jscode2session
            String code = loginMap.get("code");
            
            String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + wechatAppId +
                         "&secret=" + wechatSecret + "&js_code=" + code + "&grant_type=authorization_code";
            
            try {
                String response = restTemplate.getForObject(url, String.class);
                com.alibaba.fastjson2.JSONObject jsonObject = com.alibaba.fastjson2.JSON.parseObject(response);
                
                String openid = jsonObject.getString("openid");
                if (openid == null) {
                    log.error("微信登录失败: {}", response);
                    return Result.error("微信授权失败");
                }

                LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(User::getOpenid, openid);
                user = this.getOne(wrapper);
                
                if (user == null) {
                    // Register new user
                    user = new User();
                    user.setOpenid(openid);
                    user.setNickname("微信用户_" + code.substring(0, 4)); // 临时昵称
                    user.setAvatarUrl("/static/default-avatar.png"); // 默认头像
                    user.setStatus(1); // 正常
                    user.setCreateTime(LocalDateTime.now());
                    this.save(user); // Save to get ID
                }
            } catch (Exception e) {
                log.error("微信登录异常", e);
                return Result.error("微信服务端异常");
            }
        } else {
            return Result.error("不支持的登录方式");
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
        // 手机号查重
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, user.getPhone());
        if (this.count(wrapper) > 0) {
            return Result.error("该手机号已注册");
        }

        user.setCreateTime(LocalDateTime.now());
        user.setStatus(1);
        boolean success = this.save(user);
        return success ? Result.success() : Result.error("注册失败");
    }
}
