package com.moodgalaxy.service;

import com.moodgalaxy.dto.GalaxyData;
import com.moodgalaxy.entity.Mood;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GalaxyService {

    private final MoodService moodService;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public GalaxyData getGalaxyData(Long userId) {
        List<Mood> moods = moodService.getAllMoods(userId);

        GalaxyData data = new GalaxyData();
        data.setTotalStars(moods.size());

        // 转换为StarData
        List<GalaxyData.StarData> stars = moods.stream().map(mood -> {
            GalaxyData.StarData star = new GalaxyData.StarData();
            star.setId(mood.getId());
            star.setMoodType(mood.getMoodType());
            star.setIntensity(mood.getIntensity());
            star.setNote(mood.getNote());
            star.setX(mood.getPositionX());
            star.setY(mood.getPositionY());
            star.setZ(mood.getPositionZ());
            star.setColor(mood.getColor());
            star.setSize(mood.getSize());
            star.setCreatedAt(mood.getCreatedAt() != null ? mood.getCreatedAt().format(FORMATTER) : "");
            return star;
        }).collect(Collectors.toList());

        data.setStars(stars);

        // 情绪分布统计
        Map<String, Long> distribution = moods.stream()
                .collect(Collectors.groupingBy(Mood::getMoodType, Collectors.counting()));
        data.setMoodDistribution(distribution);

        return data;
    }
}
