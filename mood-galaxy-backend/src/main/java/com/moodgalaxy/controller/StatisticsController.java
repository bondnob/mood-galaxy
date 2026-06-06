package com.moodgalaxy.controller;

import com.moodgalaxy.dto.Result;
import com.moodgalaxy.dto.StatisticsData;
import com.moodgalaxy.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping
    public Result<StatisticsData> getStatistics(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(statisticsService.getStatistics(userId));
    }
}
