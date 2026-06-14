package com.finallyhome.mall.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record RegisterRequest(@NotBlank String username, @NotBlank String password, @NotBlank String nickname) {}
    public record UserView(Long id, String username, String nickname, String role, String status) {}
    public record LoginResponse(String token, UserView user) {}
    public record ProfileUpdateRequest(String nickname, String password) {}
}
