package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class RoleDtos {
    private RoleDtos() {
    }

    public record RoleVO(Long id, String code, String name, String description,
                         List<String> permissions) {
    }

    public record PermissionVO(Long id, String code, String name) {
    }

    public record CreateRoleRequest(
            @NotBlank @Size(max = 30) String code,
            @NotBlank @Size(max = 30) String name,
            @Size(max = 200) String description) {
    }

    public record UpdateRoleRequest(
            @NotBlank @Size(max = 30) String name,
            @Size(max = 200) String description) {
    }

    public record AssignPermissionsRequest(@NotNull List<Long> permissionIds) {
    }
}
