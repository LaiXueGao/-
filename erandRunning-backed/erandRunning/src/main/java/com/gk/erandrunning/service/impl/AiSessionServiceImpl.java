package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.AiSession;
import com.gk.erandrunning.mapper.AiSessionMapper;
import com.gk.erandrunning.service.AiSessionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AiSessionServiceImpl extends ServiceImpl<AiSessionMapper, AiSession> implements AiSessionService {

    @Override
    public AiSession createSession(Long userId) {
        AiSession session = new AiSession();
        session.setUserId(userId);
        // 生成唯一会话标识
        session.setSessionKey(UUID.randomUUID().toString().replace("-", ""));
        session.setStatus(1); // 1:进行中
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        save(session);
        return session;
    }
}
