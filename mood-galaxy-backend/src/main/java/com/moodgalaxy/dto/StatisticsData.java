package com.moodgalaxy.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class StatisticsData {
    private Map<String, Long> moodDistribution;
    private List<DailyMood> dailyTrend;
    private Map<String, Double> averageIntensity;
    private int totalRecords;
    private int streakDays;
    private String mostFrequentMood;

    @Data
    public static class DailyMood {
        private String date;
        private String dominantMood;
        private Double avgIntensity;
        private Long count;
    }
}
