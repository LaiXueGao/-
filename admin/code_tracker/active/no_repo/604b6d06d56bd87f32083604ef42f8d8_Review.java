¶package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Fastjson2TypeHandler;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName(value = "reviews", autoResultMap = true)
public class Review implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_id")
    private Long orderId;
    
    @TableField("user_id")
    private Long userId;

    @TableField("runner_id")
    private Long runnerId;

    @TableField("star")
    private Integer star;

    @TableField("content")
    private String content;

    @TableField(value = "images", typeHandler = Fastjson2TypeHandler.class)
    private Object images; // List of strings or JSON

    @TableField("created_at")
    private LocalDateTime createTime;
}
¶*cascade082`file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/Review.java