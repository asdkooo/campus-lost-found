package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class UserDtos {
    private UserDtos() {
    }

    public record UserVO(Long id, String username, String nickname, int status,
                         List<String> roles) {
    }

    public record CreateUserRequest(
            @NotBlank @Size(min = 3, max = 30) String username,
            @NotBlank String password,
            @Size(max = 30) String nickname) {
    }

    public record UpdateUserRequest(@Size(max = 30) String nickname) {
    }

    public record StatusRequest(@NotNull Integer status) {
    }

    public record AssignRolesRequest(@NotNull List<Long> roleIds) {
    }
}
