package com.campus.lostfound.controller;

import com.campus.lostfound.security.AuthContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

final class TestAuth {
    private TestAuth() {
    }

    static HandlerInterceptor asUser(Long userId, String... permissions) {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                AuthContext.set(new AuthContext.CurrentUser(userId, "tester", Set.of("student"), Set.of(permissions)));
                return true;
            }

            @Override
            public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
                AuthContext.clear();
            }
        };
    }
}
