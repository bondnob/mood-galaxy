package com.moodgalaxy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("mood")
public class Mood {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String moodType;
    private Integer intensity;
    private String note;
    private Float positionX;
    private Float positionY;
    private Float positionZ;
    private String color;
    private Float size;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
