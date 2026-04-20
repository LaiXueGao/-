¦	package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("users")
public class User implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("openid")
    private String openid;

    @TableField("nickname")
    private String nickname;
    
    @TableField("password")
    private String password;

    @TableField("avatar_url")
    private String avatarUrl;

    @TableField("phone")
    private String phone;

    @TableField("gender")
    private Integer gender; // 0:unknown, 1:male, 2:female

    @TableField("school")
    private String school;

    @TableField("student_id")
    private String studentId;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
‹ *cascade08‹Ã*cascade08Ã§ *cascade08§¨*cascade08¨‘ *cascade08‘®*cascade08®Á *cascade08Áİ*cascade08İå *cascade08åç*cascade08çı *cascade08ıƒ*cascade08ƒ‹ *cascade08‹®*cascade08®È *cascade08Èé*cascade08éõ *cascade08õù*cascade08ùú *cascade08úÿ*cascade08ÿ€ *cascade08€“*cascade08“” *cascade08”–*cascade08–— *cascade08—©*cascade08©ª *cascade08ª¯*cascade08¯° *cascade08°µ*cascade08µ¶ *cascade08¶º*cascade08º½ *cascade08½¿*cascade08¿Ú *cascade08Úè *cascade08èğ*cascade08ğò *cascade08òˆ*cascade08ˆ‹ *cascade08‹*cascade08 *cascade08“*cascade08“• *cascade08• *cascade08 ¡ *cascade08¡£*cascade08£¤ *cascade08¤« *cascade08«µ *cascade08µÑ *cascade08Ñä *cascade08äë *cascade08ëí*cascade08íî *cascade08îğ*cascade08ğ… *cascade08…‰*cascade08‰‹ *cascade08‹*cascade08— *cascade08—š*cascade08šœ *cascade08œ*cascade08Ÿ *cascade08Ÿ *cascade08 ¡ *cascade08¡¦*cascade08¦ª *cascade08ª« *cascade08«¬ *cascade08¬¯*cascade08¯°*cascade08°· *cascade08·¾*cascade08¾¿ *cascade08¿Ì*cascade08ÌÍ *cascade08ÍÎ*cascade08ÎĞ *cascade08ĞÑ*cascade08ÑÓ *cascade08ÓÔ*cascade08ÔÕ *cascade08ÕÜ*cascade08Üà *cascade08àå*cascade08åæ *cascade08æç*cascade08çè *cascade08èê*cascade08êë *cascade08ëî*cascade08îï *cascade08ïô *cascade08ôõ *cascade08õø*cascade08øù*cascade08ù€	 *cascade08€	¡	*cascade08¡	¦	 *cascade082^file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/User.java