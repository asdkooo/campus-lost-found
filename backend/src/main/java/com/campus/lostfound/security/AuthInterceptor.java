package com.campus.lostfound.security;

import com.campus.lostfound.common.ApiResult;
import com.campus.lostfound.dao.TokenBlacklistDao;
import com.campus.lostfound.dao.UserDao;
import com.campus.lostfound.model.SysUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashSet;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final JwtUtil jwtUtil;
    private final UserDao userDao;
    private final TokenBlacklistDao blacklistDao;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuthInterceptor(JwtUtil jwtUtil, UserDao userDao, TokenBlacklistDao blacklistDao) {
        this.jwtUtil = jwtUtil;
        this.userDao = userDao;
        this.blacklistDao = blacklistDao;
    }

    public static String tokenHash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(response, 401, "未登录");
        }
        String token = header.substring(7);
        Claims claims;
        try {
            claims = jwtUtil.parse(token);
        } catch (Exception e) {
            return reject(response, 401, "登录已失效");
        }
        if (blacklistDao.exists(tokenHash(token))) {
            return reject(response, 401, "登录已失效");
        }
        Long userId = jwtUtil.getUserId(claims);
        SysUser user = userDao.findById(userId);
        if (user == null || user.status() != 1) {
            return reject(response, 401, "账号不可用");
        }
        AuthContext.set(new AuthContext.CurrentUser(
                user.id(), user.username(),
                new LinkedHashSet<>(userDao.findRoleCodes(userId)),
                new LinkedHashSet<>(userDao.findPermissionCodes(userId))));
        RequirePermission perm = method.getMethodAnnotation(RequirePermission.class);
        if (perm == null) {
            perm = method.getBeanType().getAnnotation(RequirePermission.class);
        }
        if (perm != null && !AuthContext.hasPermission(perm.value())) {
            return reject(response, 403, "无权限");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }

    private boolean reject(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ApiResult.error(code, message)));
        return false;
    }
}
