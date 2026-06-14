package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.AuthDtos.LoginRequest;
import com.finallyhome.mall.dto.AuthDtos.LoginResponse;
import com.finallyhome.mall.dto.AuthDtos.RegisterRequest;
import com.finallyhome.mall.dto.AuthDtos.UserView;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ApiResponse<UserView> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me() {
        return ApiResponse.ok(authService.currentUser(SecurityUtils.currentUserId()));
    }

    @org.springframework.web.bind.annotation.PutMapping("/profile")
    public ApiResponse<UserView> updateProfile(@RequestBody com.finallyhome.mall.dto.AuthDtos.ProfileUpdateRequest request) {
        return ApiResponse.ok(authService.updateProfile(SecurityUtils.currentUserId(), request));
    }
}
