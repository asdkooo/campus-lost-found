package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.dao.TokenBlacklistDao;
import com.campus.lostfound.dao.UserDao;
import com.campus.lostfound.dto.AuthDtos.LoginResponse;
import com.campus.lostfound.dto.AuthDtos.MeVO;
import com.campus.lostfound.model.SysUser;
import com.campus.lostfound.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {
    private UserDao userDao;
    private TokenBlacklistDao blacklistDao;
    private JwtUtil jwtUtil;
    private BCryptPasswordEncoder encoder;
    private AuthService service;

    @BeforeEach
    void setUp() {
        userDao = mock(UserDao.class);
        blacklistDao = mock(TokenBlacklistDao.class);
        jwtUtil = mock(JwtUtil.class);
        encoder = new BCryptPasswordEncoder();
        service = new AuthService(userDao, blacklistDao, jwtUtil, encoder);
    }

    private SysUser user(String password) {
        return new SysUser(1L, "student", encoder.encode(password), "学生", 1, null, null);
    }

    @Test
    void registerSuccess() {
        when(userDao.findByUsername("newuser")).thenReturn(null);
        when(userDao.insert(eq("newuser"), anyString(), anyString())).thenReturn(10L);
        Long id = service.register("newuser", "abc123", "小新");
        assertEquals(10L, id);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(userDao).insert(eq("newuser"), captor.capture(), eq("小新"));
        assertTrue(encoder.matches("abc123", captor.getValue()));
        verify(userDao).addRoleByCode(10L, "student");
    }

    @Test
    void registerDuplicateUsername() {
        when(userDao.findByUsername("student")).thenReturn(user("Student@123"));
        BizException e = assertThrows(BizException.class,
                () -> service.register("student", "abc123", null));
        assertEquals(400, e.getCode());
    }

    @Test
    void registerPasswordWithoutDigit() {
        BizException e = assertThrows(BizException.class,
                () -> service.register("newuser", "abcdef", null));
        assertEquals(400, e.getCode());
    }

    @Test
    void registerPasswordTooShort() {
        BizException e = assertThrows(BizException.class,
                () -> service.register("newuser", "ab1", null));
        assertEquals(400, e.getCode());
    }

    @Test
    void loginSuccess() {
        when(userDao.findByUsername("student")).thenReturn(user("Student@123"));
        when(userDao.findRoleCodes(1L)).thenReturn(List.of("student"));
        when(userDao.findPermissionCodes(1L)).thenReturn(List.of("lost:create"));
        when(jwtUtil.generate(1L, "student")).thenReturn("token-abc");
        LoginResponse resp = service.login("student", "Student@123");
        assertEquals("token-abc", resp.token());
        assertEquals(List.of("student"), resp.roles());
        assertEquals(List.of("lost:create"), resp.permissions());
    }

    @Test
    void loginWrongPassword() {
        when(userDao.findByUsername("student")).thenReturn(user("Student@123"));
        BizException e = assertThrows(BizException.class,
                () -> service.login("student", "wrong1"));
        assertEquals(401, e.getCode());
        assertEquals("用户名或密码错误", e.getMessage());
    }

    @Test
    void loginUserNotFoundSameMessage() {
        when(userDao.findByUsername("ghost")).thenReturn(null);
        BizException e = assertThrows(BizException.class,
                () -> service.login("ghost", "abc123"));
        assertEquals(401, e.getCode());
        assertEquals("用户名或密码错误", e.getMessage());
    }

    @Test
    void loginDisabledUser() {
        SysUser disabled = new SysUser(2L, "bad", encoder.encode("abc123"), "x", 0, null, null);
        when(userDao.findByUsername("bad")).thenReturn(disabled);
        BizException e = assertThrows(BizException.class,
                () -> service.login("bad", "abc123"));
        assertEquals(403, e.getCode());
    }

    @Test
    void logoutAddsTokenToBlacklist() {
        Claims claims = mock(Claims.class);
        Date expiry = new Date(System.currentTimeMillis() + 60000);
        when(jwtUtil.parse("token-abc")).thenReturn(claims);
        when(jwtUtil.getExpiration(claims)).thenReturn(expiry);
        service.logout("token-abc");
        verify(blacklistDao).add(anyString(), eq(expiry));
    }

    @Test
    void meReturnsRolesAndPermissions() {
        when(userDao.findById(1L)).thenReturn(user("Student@123"));
        when(userDao.findRoleCodes(1L)).thenReturn(List.of("student"));
        when(userDao.findPermissionCodes(1L)).thenReturn(List.of("lost:view", "lost:create"));
        MeVO me = service.me(1L);
        assertEquals("student", me.username());
        assertEquals(2, me.permissions().size());
    }
}
