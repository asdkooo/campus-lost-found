package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.dao.RoleDao;
import com.campus.lostfound.dto.RoleDtos.PermissionVO;
import com.campus.lostfound.dto.RoleDtos.RoleVO;
import com.campus.lostfound.model.SysPermission;
import com.campus.lostfound.model.SysRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RoleServiceTest {
    private RoleDao dao;
    private RoleService service;

    @BeforeEach
    void setUp() {
        dao = mock(RoleDao.class);
        service = new RoleService(dao);
    }

    private SysRole role(Long id, String code) {
        return new SysRole(id, code, "名称" + code, "描述");
    }

    @Test
    void listRolesIncludesPermissions() {
        when(dao.findAllRoles()).thenReturn(List.of(role(1L, "admin"), role(3L, "student")));
        when(dao.findPermissionCodesByRole(1L)).thenReturn(List.of("user:manage", "role:manage"));
        when(dao.findPermissionCodesByRole(3L)).thenReturn(List.of("lost:create"));
        List<RoleVO> roles = service.listRoles();
        assertEquals(2, roles.size());
        assertEquals("admin", roles.get(0).code());
        assertEquals(List.of("user:manage", "role:manage"), roles.get(0).permissions());
        assertEquals(List.of("lost:create"), roles.get(1).permissions());
    }

    @Test
    void listPermissionsOk() {
        when(dao.findAllPermissions()).thenReturn(List.of(
                new SysPermission(1L, "lost:create", "发布失物"),
                new SysPermission(2L, "claim:review", "审核认领")));
        List<PermissionVO> perms = service.listPermissions();
        assertEquals(2, perms.size());
        assertEquals("claim:review", perms.get(1).code());
    }

    @Test
    void createOk() {
        when(dao.findRoleByCode("auditor")).thenReturn(null);
        when(dao.insertRole("auditor", "审核员", "负责审核")).thenReturn(2L);
        Long id = service.create("auditor", "审核员", "负责审核");
        assertEquals(2L, id);
    }

    @Test
    void createDuplicateCode() {
        when(dao.findRoleByCode("admin")).thenReturn(role(1L, "admin"));
        BizException e = assertThrows(BizException.class, () -> service.create("admin", "管理员", null));
        assertEquals(400, e.getCode());
        verify(dao, never()).insertRole("admin", "管理员", null);
    }

    @Test
    void updateOk() {
        when(dao.findRoleById(2L)).thenReturn(role(2L, "auditor"));
        service.update(2L, "审核员Pro", "新描述");
        verify(dao).updateRole(2L, "审核员Pro", "新描述");
    }

    @Test
    void updateNotFound() {
        when(dao.findRoleById(99L)).thenReturn(null);
        BizException e = assertThrows(BizException.class, () -> service.update(99L, "x", null));
        assertEquals(404, e.getCode());
        verify(dao, never()).updateRole(99L, "x", null);
    }

    @Test
    void deleteOk() {
        when(dao.findRoleById(2L)).thenReturn(role(2L, "auditor"));
        service.delete(2L);
        verify(dao).deleteRole(2L);
    }

    @Test
    void deleteNotFound() {
        when(dao.findRoleById(99L)).thenReturn(null);
        BizException e = assertThrows(BizException.class, () -> service.delete(99L));
        assertEquals(404, e.getCode());
        verify(dao, never()).deleteRole(99L);
    }

    @Test
    void assignPermissionsOk() {
        when(dao.findRoleById(3L)).thenReturn(role(3L, "student"));
        service.assignPermissions(3L, List.of(5L, 6L));
        verify(dao).replacePermissions(3L, List.of(5L, 6L));
    }

    @Test
    void assignPermissionsNullBecomesEmpty() {
        when(dao.findRoleById(3L)).thenReturn(role(3L, "student"));
        service.assignPermissions(3L, null);
        verify(dao).replacePermissions(3L, List.of());
    }
}
