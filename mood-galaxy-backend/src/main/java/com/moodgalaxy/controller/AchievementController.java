package com.moodgalaxy.controller;

import com.moodgalaxy.dto.Result;
import com.moodgalaxy.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/achievement")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;

    @GetMapping
    public Result<List<Map<String, Object>>> getAchievements(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(achievementService.getUserAchievements(userId));
    }
}
