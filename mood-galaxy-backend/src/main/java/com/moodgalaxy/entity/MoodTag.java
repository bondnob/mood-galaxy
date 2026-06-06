package com.moodgalaxy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("mood_tag")
public class MoodTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long moodId;
    private String tag;
}
