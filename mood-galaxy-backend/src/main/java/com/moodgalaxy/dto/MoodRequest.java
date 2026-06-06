package com.moodgalaxy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class MoodRequest {
    @NotBlank(message = "情绪类型不能为空")
    private String moodType;
    @Min(1) @Max(10)
    private Integer intensity;
    private String note;
    private List<String> tags;
}
