package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dao.UserDao;
import com.campus.lostfound.dto.UserDtos.UserVO;
import com.campus.lostfound.model.SysUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {
    private UserDao dao;
    private BCryptPasswordEncoder encoder;
    private UserService service;

    @BeforeEach
    void setUp() {
        dao = mock(UserDao.class);
        encoder = new BCryptPasswordEncoder();
        service = new UserService(dao, encoder);
    }

    private SysUser user(Long id, String username) {
        return new SysUser(id, username, "hash", "昵称", 1, null, null);
    }

    @Test
    void createOkHashesPassword() {
        when(dao.findByUsername("newbie")).thenReturn(null);
        when(dao.insert(eq("newbie"), anyString(), eq("小新"))).thenReturn(7L);
        Long id = service.create("newbie", "abc123", "小新");
        assertEquals(7L, id);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(dao).insert(eq("newbie"), captor.capture(), eq("小新"));
        assertTrue(encoder.matches("abc123", captor.getValue()));
    }

    @Test
    void createDefaultsNicknameToUsername() {
        when(dao.findByUsername("newbie")).thenReturn(null);
        when(dao.insert(eq("newbie"), anyString(), eq("newbie"))).thenReturn(8L);
        Long id = service.create("newbie", "abc123", null);
        assertEquals(8L, id);
    }

    @Test
    void createDuplicateUsername() {
        when(dao.findByUsername("admin")).thenReturn(user(1L, "admin"));
        BizException e = assertThrows(BizException.class, () -> service.create("admin", "abc123", null));
        assertEquals(400, e.getCode());
        verify(dao, never()).insert(anyString(), anyString(), anyString());
    }

    @Test
    void createWeakPasswordNoDigit() {
        BizException e = assertThrows(BizException.class, () -> service.create("u1", "abcdef", null));
        assertEquals(400, e.getCode());
        verify(dao, never()).insert(anyString(), anyString(), anyString());
    }

    @Test
    void createWeakPasswordTooShort() {
        BizException e = assertThrows(BizException.class, () -> service.create("u1", "ab1", null));
        assertEquals(400, e.getCode());
    }

    @Test
    void getReturnsVoWithRoles() {
        when(dao.findById(2L)).thenReturn(user(2L, "auditor"));
        when(dao.findRoleCodes(2L)).thenReturn(List.of("auditor"));
        UserVO vo = service.get(2L);
        assertEquals("auditor", vo.username());
        assertEquals(List.of("auditor"), vo.roles());
    }

    @Test
    void getNotFound() {
        when(dao.findById(99L)).thenReturn(null);
        BizException e = assertThrows(BizException.class, () -> service.get(99L));
        assertEquals(404, e.getCode());
    }

    @Test
    void pageReturnsTotalAndRecords() {
        when(dao.count("stu")).thenReturn(1L);
        when(dao.page("stu", 0, 10)).thenReturn(List.of(user(3L, "student")));
        when(dao.findRoleCodes(3L)).thenReturn(List.of("student"));
        PageResult<UserVO> result = service.page("stu", 1, 10);
        assertEquals(1L, result.total());
        assertEquals("student", result.records().get(0).username());
    }

    @Test
    void updateNicknameOk() {
        when(dao.findById(3L)).thenReturn(user(3L, "student"));
        service.updateNickname(3L, "新昵称");
        verify(dao).updateNickname(3L, "新昵称");
    }

    @Test
    void updateStatusValid() {
        when(dao.findById(3L)).thenReturn(user(3L, "student"));
        service.updateStatus(3L, 0);
        verify(dao).updateStatus(3L, 0);
    }

    @Test
    void updateStatusInvalid() {
        when(dao.findById(3L)).thenReturn(user(3L, "student"));
        BizException e = assertThrows(BizException.class, () -> service.updateStatus(3L, 5));
        assertEquals(400, e.getCode());
        verify(dao, never()).updateStatus(3L, 5);
    }

    @Test
    void deleteOk() {
        when(dao.findById(3L)).thenReturn(user(3L, "student"));
        service.delete(3L);
        verify(dao).delete(3L);
    }

    @Test
    void assignRolesOk() {
        when(dao.findById(3L)).thenReturn(user(3L, "student"));
        service.assignRoles(3L, List.of(1L, 2L));
        verify(dao).replaceRoles(3L, List.of(1L, 2L));
    }

    @Test
    void assignRolesNullBecomesEmpty() {
        when(dao.findById(3L)).thenReturn(user(3L, "student"));
        service.assignRoles(3L, null);
        verify(dao).replaceRoles(3L, List.of());
    }
}
