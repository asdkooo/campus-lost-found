package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResult;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dto.UserDtos.AssignRolesRequest;
import com.campus.lostfound.dto.UserDtos.CreateUserRequest;
import com.campus.lostfound.dto.UserDtos.StatusRequest;
import com.campus.lostfound.dto.UserDtos.UpdateUserRequest;
import com.campus.lostfound.dto.UserDtos.UserVO;
import com.campus.lostfound.security.RequirePermission;
import com.campus.lostfound.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequirePermission("user:manage")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResult<PageResult<UserVO>> page(@RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return ApiResult.ok(userService.page(keyword, page, size));
    }

    @GetMapping("/{id}")
    public ApiResult<UserVO> get(@PathVariable Long id) {
        return ApiResult.ok(userService.get(id));
    }

    @PostMapping
    public ApiResult<Long> create(@Valid @RequestBody CreateUserRequest req) {
        return ApiResult.ok(userService.create(req.username(), req.password(), req.nickname()));
    }

    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req) {
        userService.updateNickname(id, req.nickname());
        return ApiResult.ok(null);
    }

    @PutMapping("/{id}/status")
    public ApiResult<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        userService.updateStatus(id, req.status());
        return ApiResult.ok(null);
    }

    @PutMapping("/{id}/roles")
    public ApiResult<Void> assignRoles(@PathVariable Long id, @Valid @RequestBody AssignRolesRequest req) {
        userService.assignRoles(id, req.roleIds());
        return ApiResult.ok(null);
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResult.ok(null);
    }
}
