package com.moodgalaxy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.moodgalaxy.entity.*;
import com.moodgalaxy.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AchievementService {

    private final AchievementMapper achievementMapper;
    private final UserAchievementMapper userAchievementMapper;
    private final MoodMapper moodMapper;

    public List<Map<String, Object>> getUserAchievements(Long userId) {
        List<Achievement> all = achievementMapper.selectList(null);
        Set<Long> unlocked = userAchievementMapper.selectList(
                new LambdaQueryWrapper<UserAchievement>().eq(UserAchievement::getUserId, userId)
        ).stream().map(UserAchievement::getAchievementId).collect(Collectors.toSet());

        return all.stream().map(a -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("name", a.getName());
            map.put("description", a.getDescription());
            map.put("icon", a.getIcon());
            map.put("unlocked", unlocked.contains(a.getId()));
            return map;
        }).collect(Collectors.toList());
    }

    public void checkAchievements(Long userId) {
        List<Achievement> all = achievementMapper.selectList(null);
        Set<Long> unlocked = userAchievementMapper.selectList(
                new LambdaQueryWrapper<UserAchievement>().eq(UserAchievement::getUserId, userId)
        ).stream().map(UserAchievement::getAchievementId).collect(Collectors.toSet());

        // 总记录数
        long totalMoods = moodMapper.selectCount(
                new LambdaQueryWrapper<Mood>().eq(Mood::getUserId, userId));

        // 各情绪类型计数
        List<Map<String, Object>> typeCounts = moodMapper.countByMoodType(userId);
        Map<String, Long> moodTypeMap = new HashMap<>();
        for (Map<String, Object> row : typeCounts) {
            moodTypeMap.put((String) row.get("mood_type"), ((Number) row.get("count")).longValue());
        }

        for (Achievement a : all) {
            if (unlocked.contains(a.getId())) continue;

            boolean earned = switch (a.getConditionType()) {
                case "total" -> totalMoods >= a.getConditionValue();
                case "streak" -> false; // streak需要其他逻辑，此处简化
                case "all_types" -> moodTypeMap.size() >= a.getConditionValue();
                case "specific_joy" -> moodTypeMap.getOrDefault("joy", 0L) >= a.getConditionValue();
                case "specific_calm" -> moodTypeMap.getOrDefault("calm", 0L) >= a.getConditionValue();
                case "specific_hope" -> moodTypeMap.getOrDefault("hope", 0L) >= a.getConditionValue();
                default -> false;
            };

            if (earned) {
                UserAchievement ua = new UserAchievement();
                ua.setUserId(userId);
                ua.setAchievementId(a.getId());
                ua.setUnlockedAt(LocalDateTime.now());
                userAchievementMapper.insert(ua);
            }
        }
    }
}
