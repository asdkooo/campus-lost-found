package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResult;
import com.campus.lostfound.dto.RoleDtos.AssignPermissionsRequest;
import com.campus.lostfound.dto.RoleDtos.CreateRoleRequest;
import com.campus.lostfound.dto.RoleDtos.PermissionVO;
import com.campus.lostfound.dto.RoleDtos.RoleVO;
import com.campus.lostfound.dto.RoleDtos.UpdateRoleRequest;
import com.campus.lostfound.security.RequirePermission;
import com.campus.lostfound.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequirePermission("role:manage")
public class RoleController {
    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    public ApiResult<List<RoleVO>> list() {
        return ApiResult.ok(roleService.listRoles());
    }

    @GetMapping("/permissions")
    public ApiResult<List<PermissionVO>> permissions() {
        return ApiResult.ok(roleService.listPermissions());
    }

    @PostMapping
    public ApiResult<Long> create(@Valid @RequestBody CreateRoleRequest req) {
        return ApiResult.ok(roleService.create(req.code(), req.name(), req.description()));
    }

    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest req) {
        roleService.update(id, req.name(), req.description());
        return ApiResult.ok(null);
    }

    @PutMapping("/{id}/permissions")
    public ApiResult<Void> assignPermissions(@PathVariable Long id,
                                             @Valid @RequestBody AssignPermissionsRequest req) {
        roleService.assignPermissions(id, req.permissionIds());
        return ApiResult.ok(null);
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return ApiResult.ok(null);
    }
}
