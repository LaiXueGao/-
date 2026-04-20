¾package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("wallet_logs")
public class WalletLog implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("type")
    private Integer type; // 1:order income, 2:withdraw, 3:bonus, 4:recharge

    @TableField("amount")
    private BigDecimal amount;

    @TableField("before_balance")
    private BigDecimal beforeBalance;

    @TableField("after_balance")
    private BigDecimal afterBalance;

    @TableField("related_id")
    private Long relatedId;

    @TableField("description")
    private String description;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
¾*cascade082cfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/WalletLog.java