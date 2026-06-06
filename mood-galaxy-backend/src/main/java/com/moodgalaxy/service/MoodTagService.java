package com.moodgalaxy.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.moodgalaxy.entity.MoodTag;
import com.moodgalaxy.mapper.MoodTagMapper;
import org.springframework.stereotype.Service;

@Service
public class MoodTagService extends ServiceImpl<MoodTagMapper, MoodTag> {
}
