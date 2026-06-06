package com.moodgalaxy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.moodgalaxy.dto.Result;
import com.moodgalaxy.entity.User;
import com.moodgalaxy.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/explore")
@RequiredArgsConstructor
public class ExploreController {

    private final UserMapper userMapper;

    @GetMapping("/public")
    public Result<?> getPublicGalaxies(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "12") int size) {
        Page<User> userPage = userMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<User>()
                        .eq(User::getIsPublic, true)
                        .orderByDesc(User::getCreatedAt)
        );

        var records = userPage.getRecords().stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("nickname", user.getNickname());
            map.put("galaxyName", user.getGalaxyName());
            map.put("avatar", user.getAvatar());
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", userPage.getTotal());
        result.put("pages", userPage.getPages());
        return Result.success(result);
    }
}
