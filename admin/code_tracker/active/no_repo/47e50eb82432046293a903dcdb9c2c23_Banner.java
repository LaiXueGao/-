üpackage com.gk.erandrunning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("banners")
public class Banner implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("title")
    private String title;

    @TableField("image_url")
    private String imageUrl;

    @TableField("link_url")
    private String linkUrl;

    @TableField("type")
    private Integer type;

    @TableField("sort")
    private Integer sort;

    @TableField("is_show")
    private Boolean isShow;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
ü*cascade082`file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/Banner.java