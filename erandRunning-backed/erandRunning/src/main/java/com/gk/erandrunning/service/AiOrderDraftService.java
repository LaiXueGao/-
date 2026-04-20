package com.gk.erandrunning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gk.erandrunning.entity.AiOrderDraft;
import com.gk.erandrunning.service.impl.AiChatServiceImpl.OrderCollectState;

import java.util.Map;

public interface AiOrderDraftService extends IService<AiOrderDraft> {

    /**
     * 使用 AI 从自然语言中解析并生成订单草稿（旧接口，保留兼容）
     *
     * @param content    用户自然语言指令
     * @param sessionId  所属会话ID（可选）
     * @param userId     用户ID
     * @return 生成的草稿数据 Map
     */
    Map<String, Object> generateDraft(String content, Long sessionId, Long userId);

    /**
     * 从多轮信息收集状态中保存草稿到数据库
     *
     * @param state     已收集完整的订单信息状态
     * @param sessionId 会话ID
     * @param userId    用户ID
     * @return 草稿数据 Map（含 draftId 等字段，供前端渲染确认卡片）
     */
    Map<String, Object> saveDraftFromState(OrderCollectState state, Long sessionId, Long userId);

    /**
     * 根据草稿确认下单，创建真实订单
     *
     * @param draftId 草稿ID
     * @param userId  操作用户ID（校验归属）
     * @return 创建成功的订单ID
     */
    Long confirmOrder(Long draftId, Long userId);
}
