œ	package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Fastjson2TypeHandler;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName(value = "complaints", autoResultMap = true)
public class Complaint implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("order_id")
    private Long orderId;

    @TableField("target_runner_id")
    private Long targetRunnerId;

    @TableField("type")
    private Integer type;

    @TableField("content")
    private String content;

    @TableField(value = "images", typeHandler = Fastjson2TypeHandler.class)
    private Object images;

    @TableField("status")
    private Integer status;

    @TableField("result")
    private String result;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
œ	*cascade082cfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/Complaint.java