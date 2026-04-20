package com.gk.erandrunning.controller;

import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginMap) {
        return userService.login(loginMap);
    }

    @PostMapping("/register")
    public Result register(@RequestBody com.gk.erandrunning.entity.User user) {
        return userService.register(user);
    }
}
