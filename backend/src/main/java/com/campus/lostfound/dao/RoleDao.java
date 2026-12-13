package com.campus.lostfound.dao;

import com.campus.lostfound.model.SysPermission;
import com.campus.lostfound.model.SysRole;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class RoleDao {
    private final JdbcTemplate jdbc;

    public RoleDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<SysRole> roleMapper = (rs, i) -> new SysRole(
            rs.getLong("id"), rs.getString("code"), rs.getString("name"), rs.getString("description"));

    private final RowMapper<SysPermission> permMapper = (rs, i) -> new SysPermission(
            rs.getLong("id"), rs.getString("code"), rs.getString("name"));

    public List<SysRole> findAllRoles() {
        return jdbc.query("SELECT * FROM sys_role ORDER BY id", roleMapper);
    }

    public SysRole findRoleById(Long id) {
        List<SysRole> list = jdbc.query("SELECT * FROM sys_role WHERE id = ?", roleMapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public SysRole findRoleByCode(String code) {
        List<SysRole> list = jdbc.query("SELECT * FROM sys_role WHERE code = ?", roleMapper, code);
        return list.isEmpty() ? null : list.get(0);
    }

    public Long insertRole(String code, String name, String description) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO sys_role(code, name, description) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, description);
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public void updateRole(Long id, String name, String description) {
        jdbc.update("UPDATE sys_role SET name = ?, description = ? WHERE id = ?", name, description, id);
    }

    public void deleteRole(Long id) {
        jdbc.update("DELETE FROM sys_role_permission WHERE role_id = ?", id);
        jdbc.update("DELETE FROM sys_user_role WHERE role_id = ?", id);
        jdbc.update("DELETE FROM sys_role WHERE id = ?", id);
    }

    public List<SysPermission> findAllPermissions() {
        return jdbc.query("SELECT * FROM sys_permission ORDER BY id", permMapper);
    }

    public List<String> findPermissionCodesByRole(Long roleId) {
        return jdbc.queryForList(
                "SELECT p.code FROM sys_permission p JOIN sys_role_permission rp ON rp.permission_id = p.id WHERE rp.role_id = ? ORDER BY p.id",
                String.class, roleId);
    }

    public void replacePermissions(Long roleId, List<Long> permissionIds) {
        jdbc.update("DELETE FROM sys_role_permission WHERE role_id = ?", roleId);
        for (Long pid : permissionIds) {
            jdbc.update("INSERT INTO sys_role_permission(role_id, permission_id) VALUES (?, ?)", roleId, pid);
        }
    }
}
