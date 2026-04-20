package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AI 消息实体
 */
@Data
@TableName("ai_messages")
public class AiMessage implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属会话ID */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 角色：1:用户 2:助手 3:系统
     */
    @TableField("role")
    private Integer role;

    /** 消息文本内容 */
    @TableField("content")
    private String content;

    /**
     * 扩展元数据JSON，存储 type、content 对象等信息
     * 格式：{"type":"order","content":{...}}
     */
    @TableField("meta_json")
    private String metaJson;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
