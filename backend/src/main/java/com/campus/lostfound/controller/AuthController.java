package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResult;
import com.campus.lostfound.dto.AuthDtos.LoginRequest;
import com.campus.lostfound.dto.AuthDtos.LoginResponse;
import com.campus.lostfound.dto.AuthDtos.MeVO;
import com.campus.lostfound.dto.AuthDtos.RegisterRequest;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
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

    @PostMapping("/register")
    public ApiResult<Long> register(@Valid @RequestBody RegisterRequest req) {
        return ApiResult.ok(authService.register(req.username(), req.password(), req.nickname()));
    }

    @PostMapping("/login")
    public ApiResult<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResult.ok(authService.login(req.username(), req.password()));
    }

    @PostMapping("/logout")
    public ApiResult<Void> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            authService.logout(header.substring(7));
        }
        return ApiResult.ok(null);
    }

    @GetMapping("/me")
    public ApiResult<MeVO> me() {
        return ApiResult.ok(authService.me(AuthContext.userId()));
    }
}
