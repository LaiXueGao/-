package com.gk.erandrunning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gk.erandrunning.entity.AiSession;

public interface AiSessionService extends IService<AiSession> {

    /**
     * 根据用户ID创建新会话
     * @param userId 用户ID
     * @return 新建的会话对象
     */
    AiSession createSession(Long userId);
}
