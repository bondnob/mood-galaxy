package com.moodgalaxy.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class GalaxyData {
    private List<StarData> stars;
    private Map<String, Long> moodDistribution;
    private int totalStars;

    @Data
    public static class StarData {
        private Long id;
        private String moodType;
        private Integer intensity;
        private String note;
        private Float x;
        private Float y;
        private Float z;
        private String color;
        private Float size;
        private String createdAt;
    }
}
