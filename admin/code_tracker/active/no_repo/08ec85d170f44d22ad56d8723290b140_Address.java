Ìpackage com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("addresses")
public class Address implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("contact_name")
    private String contactName;

    @TableField("contact_phone")
    private String contactPhone;

    @TableField("detail_address")
    private String detailAddress;

    @TableField("is_default")
    private Integer isDefault; // 1: yes, 0: no

    @TableField("created_at")
    private LocalDateTime createTime;

    @TableField("updated_at")
    private LocalDateTime updateTime;
}
‹ *cascade08‹Ã*cascade08Ã¾ *cascade08¾¾¾Ó *cascade08Óï *cascade08ïñ*cascade08ñÝ *cascade08Ýû*cascade08û• *cascade08•¸*cascade08¸Ù *cascade08Ùý*cascade08ýŸ *cascade08Ÿ² *cascade08²Â *cascade08Âç *cascade08çú *cascade08úˆ *cascade08ˆ· *cascade08·Ê *cascade08ÊË *cascade08ËÏ*cascade08ÏÐ *cascade08Ðñ*cascade08ñò *cascade08ò•*cascade08•– *cascade08–˜*cascade08˜™ *cascade08™¨*cascade08¨© *cascade08©¯*cascade08¯° *cascade08°Ç*cascade08ÇÌ *cascade082afile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/Address.java