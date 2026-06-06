package com.moodgalaxy.controller;

import com.moodgalaxy.dto.LoginRequest;
import com.moodgalaxy.dto.RegisterRequest;
import com.moodgalaxy.dto.Result;
import com.moodgalaxy.dto.UpdateUserRequest;
import com.moodgalaxy.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> getCurrentUser(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(authService.getUserInfo(userId));
    }

    @PutMapping("/me")
    public Result<Map<String, Object>> updateUser(Authentication auth, @RequestBody UpdateUserRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(authService.updateUser(userId, request));
    }
}
