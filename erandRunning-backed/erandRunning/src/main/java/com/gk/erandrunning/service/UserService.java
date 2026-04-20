package com.gk.erandrunning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.User;
import java.util.Map;

public interface UserService extends IService<User> {
    Result login(Map<String, String> loginMap);
    Result register(User user);
}
