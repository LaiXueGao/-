package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI 订单草稿实体
 */
@Data
@TableName("ai_order_drafts")
public class AiOrderDraft implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属会话ID（可选） */
    @TableField("session_id")
    private Long sessionId;

    /** 用户ID */
    @TableField("user_id")
    private Long userId;

    /** 服务类型 1:帮我买 2:取快递 3:其它 */
    @TableField("service_type")
    private Integer serviceType;

    /** 取件地址草稿JSON */
    @TableField("pickup_address_json")
    private String pickupAddressJson;

    /** 送达地址草稿JSON */
    @TableField("delivery_address_json")
    private String deliveryAddressJson;

    /** 重量(kg) */
    @TableField("weight")
    private BigDecimal weight;

    /** 备注 */
    @TableField("remark")
    private String remark;

    /** 图片URL数组JSON */
    @TableField("images")
    private String images;

    /** 预估金额 */
    @TableField("estimated_amount")
    private BigDecimal estimatedAmount;

    /**
     * 草稿状态 0:未完成 1:已确认 2:已生成订单 3:已取消
     */
    @TableField("status")
    private Integer status;

    /** 生成的真实订单ID（可选） */
    @TableField("generated_order_id")
    private Long generatedOrderId;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
