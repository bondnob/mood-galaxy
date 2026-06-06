package com.moodgalaxy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.moodgalaxy.dto.GalaxyData;
import com.moodgalaxy.dto.Result;
import com.moodgalaxy.entity.User;
import com.moodgalaxy.exception.BusinessException;
import com.moodgalaxy.mapper.UserMapper;
import com.moodgalaxy.service.GalaxyService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/galaxy")
@RequiredArgsConstructor
public class GalaxyController {

    private final GalaxyService galaxyService;
    private final UserMapper userMapper;

    @GetMapping
    public Result<GalaxyData> getMyGalaxy(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(galaxyService.getGalaxyData(userId));
    }

    @GetMapping("/public")
    public Result<GalaxyData> getPublicGalaxy() {
        return Result.success(galaxyService.getPublicGalaxyData());
    }

    @GetMapping("/{userId}")
    public Result<GalaxyData> getUserGalaxy(@PathVariable Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !user.getIsPublic()) {
            throw new BusinessException("该星系为私密状态，无法访问");
        }
        return Result.success(galaxyService.getGalaxyData(userId));
    }

    @PutMapping("/visibility")
    public Result<Map<String, Object>> toggleVisibility(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        user.setIsPublic(!user.getIsPublic());
        userMapper.updateById(user);
        Map<String, Object> result = new HashMap<>();
        result.put("isPublic", user.getIsPublic());
        return Result.success(result);
    }
}
