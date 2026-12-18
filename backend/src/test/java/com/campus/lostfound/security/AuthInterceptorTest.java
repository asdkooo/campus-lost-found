package com.campus.lostfound.security;

import com.campus.lostfound.controller.LostItemController;
import com.campus.lostfound.dao.TokenBlacklistDao;
import com.campus.lostfound.dao.UserDao;
import com.campus.lostfound.model.SysUser;
import com.campus.lostfound.service.LostItemService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.method.HandlerMethod;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthInterceptorTest {
    private JwtUtil jwtUtil;
    private UserDao userDao;
    private TokenBlacklistDao blacklistDao;
    private AuthInterceptor interceptor;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        jwtUtil = mock(JwtUtil.class);
        userDao = mock(UserDao.class);
        blacklistDao = mock(TokenBlacklistDao.class);
        interceptor = new AuthInterceptor(jwtUtil, userDao, blacklistDao);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        body = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(body));
        when(request.getHeader("Authorization")).thenReturn("Bearer token-abc");
        Claims claims = mock(Claims.class);
        when(jwtUtil.parse("token-abc")).thenReturn(claims);
        when(jwtUtil.getUserId(claims)).thenReturn(1L);
        when(userDao.findById(1L)).thenReturn(new SysUser(1L, "student", "hash", "学生", 1, null, null));
    }

    private HandlerMethod handler() throws Exception {
        LostItemController controller = new LostItemController(mock(LostItemService.class));
        return new HandlerMethod(controller,
                LostItemController.class.getMethod("create",
                        com.campus.lostfound.dto.ItemDtos.ItemRequest.class));
    }

    @Test
    void blacklistedTokenRejected401() throws Exception {
        when(blacklistDao.exists(anyString())).thenReturn(true);
        boolean ok = interceptor.preHandle(request, response, handler());
        assertFalse(ok);
        verify(response).setStatus(401);
        assertTrue(body.toString().contains("\"code\":401"));
    }

    @Test
    void missingPermissionRejected403() throws Exception {
        when(blacklistDao.exists(anyString())).thenReturn(false);
        when(userDao.findRoleCodes(1L)).thenReturn(List.of("auditor"));
        when(userDao.findPermissionCodes(1L)).thenReturn(List.of("lost:view"));
        boolean ok = interceptor.preHandle(request, response, handler());
        assertFalse(ok);
        verify(response).setStatus(403);
        assertTrue(body.toString().contains("\"code\":403"));
    }

    @Test
    void validTokenWithPermissionPasses() throws Exception {
        when(blacklistDao.exists(anyString())).thenReturn(false);
        when(userDao.findRoleCodes(1L)).thenReturn(List.of("student"));
        when(userDao.findPermissionCodes(1L)).thenReturn(List.of("lost:create"));
        boolean ok = interceptor.preHandle(request, response, handler());
        assertTrue(ok);
    }
}
