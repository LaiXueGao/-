Ïpackage com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("delivery_bank_card")
public class DeliveryBankCard implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("bank_name")
    private String bankName;

    @TableField("card_number")
    private String cardNumber;

    @TableField("holder_name")
    private String holderName;

    @TableField("phone_number")
    private String phoneNumber;

    @TableField("is_default")
    private Integer isDefault; // 1: true, 0: false

    @TableField("created_at")
    private LocalDateTime createdAt;
}
Ã *cascade08ÃÃÃÏ *cascade082jfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/DeliveryBankCard.java