package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("runner_profiles")
public class RunnerProfile implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("real_name")
    private String realName;

    @TableField("id_card_no")
    private String idCardNo;

    @TableField("id_card_front")
    private String idCardFront;

    @TableField("id_card_back")
    private String idCardBack;

    @TableField("status")
    private Integer status; // 0:unverified, 1:pending, 2:verified, 3:rejected

    @TableField("level")
    private Integer level; // 1: bronze, 2: silver, 3: gold, 4: diamond

    @TableField("score")
    private BigDecimal score;

    @TableField("total_orders")
    private Integer totalOrders;

    @TableField("good_rate")
    private Integer goodRate;

    @TableField("created_at")
    private LocalDateTime createdAt; // User provided SQL uses created_at

    @TableField("last_latitude")
    private BigDecimal lastLatitude;

    @TableField("last_longitude")
    private BigDecimal lastLongitude;

    @TableField("location_updated_at")
    private LocalDateTime locationUpdatedAt;

    @TableField("phone")
    private String phone;

    @TableField("emergency_contact")
    private String emergencyContact;

    @TableField("emergency_phone")
    private String emergencyPhone;

    @TableField("student_card")
    private String studentCard;

    @TableField("is_working")
    private Integer isWorking; // 0: off, 1: on
}
