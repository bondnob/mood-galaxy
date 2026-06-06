package com.moodgalaxy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.moodgalaxy.dto.MoodRequest;
import com.moodgalaxy.entity.Mood;
import com.moodgalaxy.entity.MoodTag;
import com.moodgalaxy.exception.BusinessException;
import com.moodgalaxy.mapper.MoodMapper;
import com.moodgalaxy.mapper.MoodTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MoodService {

    private final MoodMapper moodMapper;
    private final MoodTagMapper moodTagMapper;
    private final MoodTagService moodTagService;
    private final AchievementService achievementService;

    // #13: 合法情绪类型枚举
    private static final Set<String> VALID_MOOD_TYPES = Set.of(
            "joy", "love", "calm", "sad", "angry", "anxious", "surprise", "hope"
    );

    private static final Map<String, String> MOOD_COLORS = Map.of(
            "joy", "#FFD700",
            "love", "#FF69B4",
            "calm", "#00CED1",
            "sad", "#4169E1",
            "angry", "#FF4500",
            "anxious", "#9370DB",
            "surprise", "#00FF7F",
            "hope", "#FFFFF0"
    );

    private static final Map<String, Double> MOOD_ANGLES = Map.of(
            "joy", 0.0,
            "love", 45.0,
            "calm", 90.0,
            "sad", 135.0,
            "angry", 180.0,
            "anxious", 225.0,
            "surprise", 270.0,
            "hope", 315.0
    );

    @Transactional
    public Mood createMood(Long userId, MoodRequest request) {
        // #13: 校验情绪类型
        if (!VALID_MOOD_TYPES.contains(request.getMoodType())) {
            throw new BusinessException("无效的情绪类型: " + request.getMoodType());
        }

        Mood mood = new Mood();
        mood.setUserId(userId);
        mood.setMoodType(request.getMoodType());
        mood.setIntensity(request.getIntensity());
        mood.setNote(request.getNote());
        mood.setColor(MOOD_COLORS.getOrDefault(request.getMoodType(), "#FFFFFF"));
        mood.setSize(0.5f + request.getIntensity() * 0.15f);
        calculatePosition(mood);

        moodMapper.insert(mood);

        // #3: 标签批量插入
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            List<MoodTag> tagEntities = request.getTags().stream()
                    .filter(t -> t != null && !t.trim().isEmpty())
                    .distinct()
                    .limit(5)
                    .map(tag -> {
                        MoodTag mt = new MoodTag();
                        mt.setMoodId(mood.getId());
                        mt.setTag(tag.trim());
                        return mt;
                    })
                    .collect(Collectors.toList());
            moodTagService.saveBatch(tagEntities);
        }

        achievementService.checkAchievements(userId);
        return mood;
    }

    public Page<Mood> getMoodList(Long userId, int page, int size) {
        return moodMapper.selectPage(
                new Page<>(page, Math.min(size, 50)),
                new LambdaQueryWrapper<Mood>()
                        .eq(Mood::getUserId, userId)
                        .orderByDesc(Mood::getCreatedAt)
        );
    }

    public List<Mood> getAllMoods(Long userId) {
        return moodMapper.selectList(
                new LambdaQueryWrapper<Mood>()
                        .eq(Mood::getUserId, userId)
                        .orderByAsc(Mood::getCreatedAt)
                        .last("LIMIT 5000")
        );
    }

    public void deleteMood(Long userId, Long moodId) {
        Mood mood = moodMapper.selectById(moodId);
        if (mood == null || !mood.getUserId().equals(userId)) {
            throw new BusinessException("记录不存在");
        }
        moodMapper.deleteById(moodId);
        moodTagMapper.delete(new LambdaQueryWrapper<MoodTag>().eq(MoodTag::getMoodId, moodId));
    }

    private void calculatePosition(Mood mood) {
        double angle = Math.toRadians(MOOD_ANGLES.getOrDefault(mood.getMoodType(), 0.0));
        // 用 userId + 时间戳确保不同记录坐标不同
        Random random = new Random(System.nanoTime());

        double baseRadius = 3.0 + random.nextDouble() * 7.0;
        double radius = baseRadius * (1.0 - mood.getIntensity() * 0.03);

        double offsetX = (random.nextDouble() - 0.5) * 2.0;
        double offsetZ = (random.nextDouble() - 0.5) * 2.0;

        mood.setPositionX((float) (Math.cos(angle) * radius + offsetX));
        mood.setPositionY((float) ((mood.getIntensity() - 5) * 0.5 + (random.nextDouble() - 0.5)));
        mood.setPositionZ((float) (Math.sin(angle) * radius + offsetZ));
    }
}
