package com.campus.lostfound.dao;

import com.campus.lostfound.model.SysUser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class UserDao {
    private final JdbcTemplate jdbc;

    public UserDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<SysUser> mapper = (rs, i) -> new SysUser(
            rs.getLong("id"), rs.getString("username"), rs.getString("password_hash"),
            rs.getString("nickname"), rs.getInt("status"),
            rs.getTimestamp("created_at") == null ? null : rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at") == null ? null : rs.getTimestamp("updated_at").toLocalDateTime());

    public SysUser findById(Long id) {
        List<SysUser> list = jdbc.query("SELECT * FROM sys_user WHERE id = ?", mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public SysUser findByUsername(String username) {
        List<SysUser> list = jdbc.query("SELECT * FROM sys_user WHERE username = ?", mapper, username);
        return list.isEmpty() ? null : list.get(0);
    }

    public Long insert(String username, String passwordHash, String nickname) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO sys_user(username, password_hash, nickname) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, nickname);
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public List<SysUser> page(String keyword, int offset, int size) {
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return jdbc.query("SELECT * FROM sys_user WHERE username LIKE ? OR nickname LIKE ? ORDER BY id LIMIT ? OFFSET ?",
                mapper, like, like, size, offset);
    }

    public long count(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM sys_user WHERE username LIKE ? OR nickname LIKE ?",
                Long.class, like, like);
        return n == null ? 0 : n;
    }

    public void updateNickname(Long id, String nickname) {
        jdbc.update("UPDATE sys_user SET nickname = ? WHERE id = ?", nickname, id);
    }

    public void updateStatus(Long id, int status) {
        jdbc.update("UPDATE sys_user SET status = ? WHERE id = ?", status, id);
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM sys_user_role WHERE user_id = ?", id);
        jdbc.update("DELETE FROM sys_user WHERE id = ?", id);
    }

    public List<String> findRoleCodes(Long userId) {
        return jdbc.queryForList(
                "SELECT r.code FROM sys_role r JOIN sys_user_role ur ON ur.role_id = r.id WHERE ur.user_id = ?",
                String.class, userId);
    }

    public List<Long> findRoleIds(Long userId) {
        return jdbc.queryForList("SELECT role_id FROM sys_user_role WHERE user_id = ?", Long.class, userId);
    }

    public List<String> findPermissionCodes(Long userId) {
        return jdbc.queryForList(
                "SELECT DISTINCT p.code FROM sys_permission p "
                        + "JOIN sys_role_permission rp ON rp.permission_id = p.id "
                        + "JOIN sys_user_role ur ON ur.role_id = rp.role_id WHERE ur.user_id = ?",
                String.class, userId);
    }

    public void replaceRoles(Long userId, List<Long> roleIds) {
        jdbc.update("DELETE FROM sys_user_role WHERE user_id = ?", userId);
        for (Long roleId : roleIds) {
            jdbc.update("INSERT INTO sys_user_role(user_id, role_id) VALUES (?, ?)", userId, roleId);
        }
    }

    public void addRoleByCode(Long userId, String roleCode) {
        jdbc.update("INSERT INTO sys_user_role(user_id, role_id) SELECT ?, id FROM sys_role WHERE code = ?",
                userId, roleCode);
    }
}
