package com.moodgalaxy.service;

import com.moodgalaxy.dto.StatisticsData;
import com.moodgalaxy.mapper.MoodMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final MoodMapper moodMapper;

    public StatisticsData getStatistics(Long userId) {
        StatisticsData stats = new StatisticsData();

        // 情绪分布
        List<Map<String, Object>> distribution = moodMapper.countByMoodType(userId);
        Map<String, Long> moodDistribution = new LinkedHashMap<>();
        for (Map<String, Object> row : distribution) {
            moodDistribution.put((String) row.get("mood_type"), ((Number) row.get("count")).longValue());
        }
        stats.setMoodDistribution(moodDistribution);

        // 最常见情绪
        moodDistribution.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> stats.setMostFrequentMood(e.getKey()));

        // 总记录数
        stats.setTotalRecords(moodDistribution.values().stream().mapToInt(Long::intValue).sum());

        // 平均强度
        List<Map<String, Object>> avgList = moodMapper.avgIntensityByType(userId);
        Map<String, Double> avgIntensity = new LinkedHashMap<>();
        for (Map<String, Object> row : avgList) {
            avgIntensity.put((String) row.get("mood_type"), ((Number) row.get("avg_intensity")).doubleValue());
        }
        stats.setAverageIntensity(avgIntensity);

        // 连续打卡天数
        stats.setStreakDays(calculateStreak(userId));

        // 每日趋势（最近30天）
        List<Map<String, Object>> trend = moodMapper.dailyTrend(userId, 30);
        Map<String, List<Map<String, Object>>> groupedByDate = trend.stream()
                .collect(Collectors.groupingBy(m -> (String) m.get("date"), LinkedHashMap::new, Collectors.toList()));

        List<StatisticsData.DailyMood> dailyTrend = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : groupedByDate.entrySet()) {
            StatisticsData.DailyMood dm = new StatisticsData.DailyMood();
            dm.setDate(entry.getKey());
            // 取当天最多的mood_type作为dominant
            dm.setDominantMood(entry.getValue().stream()
                    .max(Comparator.comparingLong(m -> ((Number) m.get("count")).longValue()))
                    .map(m -> (String) m.get("mood_type"))
                    .orElse("unknown"));
            dm.setAvgIntensity(entry.getValue().stream()
                    .mapToDouble(m -> ((Number) m.get("avg_intensity")).doubleValue())
                    .average().orElse(0));
            dm.setCount(entry.getValue().stream()
                    .mapToLong(m -> ((Number) m.get("count")).longValue())
                    .sum());
            dailyTrend.add(dm);
        }
        stats.setDailyTrend(dailyTrend);

        return stats;
    }

    private int calculateStreak(Long userId) {
        List<String> dates = moodMapper.recordDates(userId);
        if (dates.isEmpty()) return 0;

        int streak = 0;
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (int i = 0; i < dates.size(); i++) {
            LocalDate date = LocalDate.parse(dates.get(i).substring(0, 10), formatter);
            LocalDate expected = today.minusDays(i);
            if (date.equals(expected)) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }
}
