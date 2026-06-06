package com.moodgalaxy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.moodgalaxy.dto.GalaxyData;
import com.moodgalaxy.entity.Mood;
import com.moodgalaxy.entity.User;
import com.moodgalaxy.mapper.MoodMapper;
import com.moodgalaxy.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GalaxyService {

    private final MoodService moodService;
    private final MoodMapper moodMapper;
    private final UserMapper userMapper;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public GalaxyData getGalaxyData(Long userId) {
        List<Mood> moods = moodService.getAllMoods(userId);
        return buildGalaxyData(moods);
    }

    public GalaxyData getPublicGalaxyData() {
        // 查询所有公开星系的用户
        List<User> publicUsers = userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getIsPublic, true));
        if (publicUsers.isEmpty()) {
            return buildGalaxyData(Collections.emptyList());
        }
        List<Long> userIds = publicUsers.stream().map(User::getId).collect(Collectors.toList());
        List<Mood> moods = moodMapper.selectList(
                new LambdaQueryWrapper<Mood>()
                        .in(Mood::getUserId, userIds)
                        .orderByDesc(Mood::getCreatedAt)
                        .last("LIMIT 2000"));
        return buildGalaxyData(moods);
    }

    private GalaxyData buildGalaxyData(List<Mood> moods) {
        GalaxyData data = new GalaxyData();
        data.setTotalStars(moods.size());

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

        Map<String, Long> distribution = moods.stream()
                .collect(Collectors.groupingBy(Mood::getMoodType, Collectors.counting()));
        data.setMoodDistribution(distribution);

        return data;
    }
}
