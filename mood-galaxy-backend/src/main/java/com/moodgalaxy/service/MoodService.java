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

@Service
@RequiredArgsConstructor
public class MoodService {

    private final MoodMapper moodMapper;
    private final MoodTagMapper moodTagMapper;
    private final AchievementService achievementService;

    // 情绪类型 → 颜色映射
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

    // 情绪类型 → 角度 (均分360°)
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
        Mood mood = new Mood();
        mood.setUserId(userId);
        mood.setMoodType(request.getMoodType());
        mood.setIntensity(request.getIntensity());
        mood.setNote(request.getNote());

        // 设置星星属性
        mood.setColor(MOOD_COLORS.getOrDefault(request.getMoodType(), "#FFFFFF"));
        mood.setSize(0.5f + request.getIntensity() * 0.15f);

        // 计算3D位置
        calculatePosition(mood);

        moodMapper.insert(mood);

        // 保存标签
        if (request.getTags() != null) {
            for (String tag : request.getTags()) {
                MoodTag moodTag = new MoodTag();
                moodTag.setMoodId(mood.getId());
                moodTag.setTag(tag);
                moodTagMapper.insert(moodTag);
            }
        }

        // 检查成就
        achievementService.checkAchievements(userId);

        return mood;
    }

    public Page<Mood> getMoodList(Long userId, int page, int size) {
        return moodMapper.selectPage(
                new Page<>(page, size),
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
        Random random = new Random(mood.getId() != null ? mood.getId() : System.currentTimeMillis());

        // 距离: 随机偏移，但用intensity调整（高强度更靠近中心）
        double baseRadius = 3.0 + random.nextDouble() * 7.0;
        double radius = baseRadius * (1.0 - mood.getIntensity() * 0.03);

        // 加入随机偏移避免重叠
        double offsetX = (random.nextDouble() - 0.5) * 2.0;
        double offsetZ = (random.nextDouble() - 0.5) * 2.0;

        mood.setPositionX((float) (Math.cos(angle) * radius + offsetX));
        mood.setPositionY((float) ((mood.getIntensity() - 5) * 0.5 + (random.nextDouble() - 0.5)));
        mood.setPositionZ((float) (Math.sin(angle) * radius + offsetZ));
    }
}
