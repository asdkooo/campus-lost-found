package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 30) String username,
            @NotBlank String password,
            @Size(max = 30) String nickname) {
    }

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password) {
    }

    public record LoginResponse(String token, Long userId, String username,
                                List<String> roles, List<String> permissions) {
    }

    public record MeVO(Long userId, String username, String nickname,
                       List<String> roles, List<String> permissions) {
    }
}
