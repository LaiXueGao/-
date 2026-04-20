Èpackage com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("withdrawals")
public class Withdrawal implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("amount")
    private BigDecimal amount;

    @TableField("status")
    private Integer status; // 0:pending, 1:paid, 2:rejected

    @TableField("account_type")
    private Integer accountType; // 1:wechat, 2:bank

    @TableField("account_info")
    private String accountInfo;

    @TableField("reject_reason")
    private String rejectReason;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("completed_at")
    private LocalDateTime completedAt;
}
È*cascade082dfile:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/Withdrawal.java