package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单聊天消息实体类
 */
@Data
@TableName("order_chat_messages")
public class OrderChatMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private Long fromUserId;
    private Long toUserId;
    private String content;
    private String msgType;
    private Integer isRead; // 0-未读, 1-已读

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(exist = false)
    private String otherNickname;
    @TableField(exist = false)
    private String otherAvatar;
    @TableField(exist = false)
    private Integer unreadCount;
}
