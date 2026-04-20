package com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("fee_rules")
public class FeeRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 服务类型 1:帮忙取 2:帮忙送 3:校外服务 4:打印服务 5:行李代搬 6:驿站代取 */
    private Integer serviceType;
    
    /** 计费模式 1:按重量 2:按件数 3:按页数 4:固定价 */
    private Integer chargeMode;
    
    /** 品类(可选，如:文件/食品/易碎) */
    private String category;
    
    /** 子类型(可选，如:黑白/彩色/小件/大件) */
    private String serviceSubtype;
    
    private BigDecimal weightMin;
    private BigDecimal weightMax;
    
    private Integer qtyMin;
    private Integer qtyMax;
    
    private BigDecimal baseFee;
    private BigDecimal perKgFee;
    private BigDecimal perUnitFee;
    private BigDecimal multiplier;
    
    private Integer isActive;
    private LocalDateTime effectiveStart;
    private LocalDateTime effectiveEnd;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
