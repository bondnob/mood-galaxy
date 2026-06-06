package com.moodgalaxy.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.moodgalaxy.dto.MoodRequest;
import com.moodgalaxy.dto.Result;
import com.moodgalaxy.entity.Mood;
import com.moodgalaxy.service.MoodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mood")
@RequiredArgsConstructor
public class MoodController {

    private final MoodService moodService;

    @PostMapping
    public Result<Mood> createMood(Authentication auth, @Valid @RequestBody MoodRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(moodService.createMood(userId, request));
    }

    @GetMapping("/list")
    public Result<Page<Mood>> getMoodList(Authentication auth,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(moodService.getMoodList(userId, page, size));
    }

    @GetMapping("/all")
    public Result<List<Mood>> getAllMoods(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(moodService.getAllMoods(userId));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteMood(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        moodService.deleteMood(userId, id);
        return Result.success(null);
    }
}
