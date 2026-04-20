åpackage com.gk.erandrunning.entity;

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
    private Integer serviceType; // 1: buy, 2: delivery, 3: other

    @TableField("status")
    private Integer status; // 1: pending, 2: accepted, 3: picked up, 4: delivered, 5: cancelled

    @TableField(value = "pickup_address_json")
    private String pickupAddressJson;
    
    @TableField(value = "delivery_address_json")
    private String deliveryAddressJson;
    
    @TableField("remark")
    private String remark;
    
    @TableField("weight")
    private BigDecimal weight; // Changed to BigDecimal as per SQL
    
    @TableField("start_time")
    private LocalDateTime startTime;
    
    @TableField("auto_cancel_minutes")
    private Integer autoCancelMinutes;
    
    @TableField("gender_limit")
    private Integer genderLimit;

    @TableField(value = "images", typeHandler = Fastjson2TypeHandler.class)
    private Object images; // List of strings or JSON object
    
    @TableField("base_fee")
    private BigDecimal baseFee;
    
    @TableField("coupon_discount")
    private BigDecimal couponDiscount;
    
    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("created_at")
    private LocalDateTime createTime;
    
    @TableField("accepted_at")
    private LocalDateTime acceptedAt;
    
    @TableField("picked_up_at")
    private LocalDateTime pickedUpAt;
    
    @TableField("completed_at")
    private LocalDateTime completedAt;
    
    @TableField("cancelled_at")
    private LocalDateTime cancelledAt;
}
ˆ *cascade08ˆî*cascade08î≤ *cascade08≤÷*cascade08÷ﬁ *cascade08ﬁ‡*cascade08‡‚ *cascade08‚Á*cascade08ÁÈ *cascade08È*cascade08Ò *cascade08ÒÅ*cascade08ÅÇ *cascade08Çâ*cascade08âä *cascade08äô*cascade08ôõ *cascade08õ•*cascade08•¶ *cascade08¶∞*cascade08∞∏ *cascade08∏∫*cascade08∫¿ *cascade08¿¡*cascade08¡¬ *cascade08¬√*cascade08√ƒ *cascade08ƒ≈*cascade08≈∆ *cascade08∆»*cascade08»Õ *cascade08ÕŒ*cascade08Œœ *cascade08œ–*cascade08–— *cascade08—÷*cascade08÷⁄ *cascade08⁄‹*cascade08‹› *cascade08›‚*cascade08‚Â *cascade08ÂÔ*cascade08ÔÜ *cascade08Üî*cascade08îï *cascade08ïó*cascade08óò *cascade08ò°*cascade08°§ *cascade08§•*cascade08•¶ *cascade08¶®*cascade08®© *cascade08©´*cascade08´¨ *cascade08¨≤*cascade08≤≥ *cascade08≥∂*cascade08∂∑ *cascade08∑”*cascade08”Â *cascade08ÂÇ *cascade08Ç¬ *cascade08¬· *cascade08·ì	 *cascade08ì	§	 *cascade08§	Æ	 *cascade08Æ	Œ	 *cascade08Œ	Ô	*cascade08Ô	˜	 *cascade08˜	˙	*cascade08˙	¸	 *cascade08¸	Å
*cascade08Å
â
 *cascade08â
“
*cascade08“
˛
 *cascade08˛
¨*cascade08¨‘ *cascade08‘÷*cascade08÷◊ *cascade08◊ﬂ*cascade08ﬂ‡ *cascade08‡‚*cascade08‚„ *cascade08„Á*cascade08ÁÌ *cascade08ÌÔ*cascade08ÔÛ *cascade08Ûı*cascade08ıÉ *cascade08ÉÑ*cascade08ÑÖ *cascade08Öá*cascade08áà *cascade08àä*cascade08äã *cascade08ãç*cascade08çè *cascade08èñ*cascade08ñ´ *cascade08´Ω*cascade08Ωï *cascade08ï§*cascade08§∞ *cascade08∞Õ*cascade08Õ‡ *cascade08‡·*cascade08·‚ *cascade08‚‰ *cascade08‰å *cascade08åê *cascade08êí*cascade08í† *cascade08†Ø*cascade08Ø± *cascade08±º*cascade08ºΩ *cascade08Ω‹*cascade08‹ﬁ *cascade08ﬁÉ*cascade08ÉÑ *cascade08Ñì*cascade08ìî *cascade08îú*cascade08úù *cascade08ù°*cascade08°¢ *cascade08¢ß*cascade08ß‘ *cascade08‘˙*cascade08˙ê *cascade08êî*cascade08îï *cascade08ï©*cascade08©™ *cascade08™Ÿ*cascade08Ÿ› *cascade08›Ë*cascade08ËÔ *cascade08Ôñ*cascade08ñ¨ *cascade08¨À*cascade08ÀÃ *cascade08Ã”*cascade08”‘ *cascade08‘Á*cascade08ÁË *cascade08Ëˆ*cascade08ˆ˙ *cascade08˙Ü*cascade08Üå *cascade082`file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/Orders.java