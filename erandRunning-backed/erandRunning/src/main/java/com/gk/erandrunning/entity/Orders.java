package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Fastjson2TypeHandler;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@TableName(value = "orders", autoResultMap = true)
public class Orders implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;
    
    @TableField("runner_id")
    private Long runnerId;

    @TableField("service_type")
    private Integer serviceType; 

    @TableField("status")
    private Integer status; 

    @TableField("qty")
    private Integer qty;

    @TableField("service_subtype")
    private String serviceSubtype;

    @TableField("pickup_address_json")
    private String pickupAddressJson;
    
    @TableField("delivery_address_json")
    private String deliveryAddressJson;
    
    @TableField("remark")
    private String remark;
    
    @TableField("weight")
    private BigDecimal weight;
    
    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField(value = "images", typeHandler = Fastjson2TypeHandler.class)
    private Object images;
    
    @TableField("base_fee")
    private BigDecimal baseFee;
    
    @TableField("coupon_discount")
    private BigDecimal couponDiscount;
    
    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField(value = "created_at")
    private LocalDateTime createTime;
    
    @TableField(value = "accepted_at")
    private LocalDateTime acceptedAt;

    @TableField(value = "picked_up_at")
    private LocalDateTime pickedUpAt;

    @TableField(value = "completed_at")
    private LocalDateTime completedAt;

    @TableField(value = "cancelled_at")
    private LocalDateTime cancelledAt;

    @TableField(exist = false)
    private Boolean isEvaluated;
}
