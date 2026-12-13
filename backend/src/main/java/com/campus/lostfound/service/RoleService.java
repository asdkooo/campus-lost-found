package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.dao.RoleDao;
import com.campus.lostfound.dto.RoleDtos.PermissionVO;
import com.campus.lostfound.dto.RoleDtos.RoleVO;
import com.campus.lostfound.model.SysRole;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {
    private final RoleDao roleDao;

    public RoleService(RoleDao roleDao) {
        this.roleDao = roleDao;
    }

    public List<RoleVO> listRoles() {
        return roleDao.findAllRoles().stream()
                .map(r -> new RoleVO(r.id(), r.code(), r.name(), r.description(),
                        roleDao.findPermissionCodesByRole(r.id())))
                .toList();
    }

    public List<PermissionVO> listPermissions() {
        return roleDao.findAllPermissions().stream()
                .map(p -> new PermissionVO(p.id(), p.code(), p.name())).toList();
    }

    public Long create(String code, String name, String description) {
        if (roleDao.findRoleByCode(code) != null) {
            throw BizException.badRequest("角色编码已存在");
        }
        return roleDao.insertRole(code, name, description);
    }

    public void update(Long id, String name, String description) {
        mustExist(id);
        roleDao.updateRole(id, name, description);
    }

    public void delete(Long id) {
        mustExist(id);
        roleDao.deleteRole(id);
    }

    public void assignPermissions(Long id, List<Long> permissionIds) {
        mustExist(id);
        roleDao.replacePermissions(id, permissionIds == null ? List.of() : permissionIds);
    }

    private SysRole mustExist(Long id) {
        SysRole r = roleDao.findRoleById(id);
        if (r == null) {
            throw BizException.notFound("角色不存在");
        }
        return r;
    }
}
