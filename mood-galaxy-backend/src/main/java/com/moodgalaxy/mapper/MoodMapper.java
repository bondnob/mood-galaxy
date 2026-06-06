package com.moodgalaxy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.moodgalaxy.entity.Mood;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MoodMapper extends BaseMapper<Mood> {

    @Select("SELECT mood_type, COUNT(*) as count FROM mood WHERE user_id = #{userId} GROUP BY mood_type")
    List<Map<String, Object>> countByMoodType(@Param("userId") Long userId);

    @Select("SELECT DATE_FORMAT(created_at, '%Y-%m-%d') as date, mood_type, AVG(intensity) as avg_intensity, COUNT(*) as count " +
            "FROM mood WHERE user_id = #{userId} AND created_at >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE_FORMAT(created_at, '%Y-%m-%d'), mood_type ORDER BY date")
    List<Map<String, Object>> dailyTrend(@Param("userId") Long userId, @Param("days") int days);

    @Select("SELECT mood_type, AVG(intensity) as avg_intensity FROM mood WHERE user_id = #{userId} GROUP BY mood_type")
    List<Map<String, Object>> avgIntensityByType(@Param("userId") Long userId);

    @Select("SELECT DISTINCT DATE_FORMAT(created_at, '%Y-%m-%d') as date FROM mood WHERE user_id = #{userId} ORDER BY date DESC")
    List<String> recordDates(@Param("userId") Long userId);
}
