package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dao.UserDao;
import com.campus.lostfound.dto.UserDtos.UserVO;
import com.campus.lostfound.model.SysUser;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class UserService {
    private static final Pattern PASSWORD_RULE = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{6,}$");

    private final UserDao userDao;
    private final BCryptPasswordEncoder encoder;

    public UserService(UserDao userDao, BCryptPasswordEncoder encoder) {
        this.userDao = userDao;
        this.encoder = encoder;
    }

    private UserVO toVO(SysUser u) {
        return new UserVO(u.id(), u.username(), u.nickname(), u.status(), userDao.findRoleCodes(u.id()));
    }

    public PageResult<UserVO> page(String keyword, int page, int size) {
        long total = userDao.count(keyword);
        List<UserVO> records = userDao.page(keyword, (page - 1) * size, size).stream().map(this::toVO).toList();
        return new PageResult<>(total, page, size, records);
    }

    public UserVO get(Long id) {
        SysUser u = userDao.findById(id);
        if (u == null) {
            throw BizException.notFound("用户不存在");
        }
        return toVO(u);
    }

    public Long create(String username, String password, String nickname) {
        if (password == null || !PASSWORD_RULE.matcher(password).matches()) {
            throw BizException.badRequest("密码至少 6 位且必须包含字母和数字");
        }
        if (userDao.findByUsername(username) != null) {
            throw BizException.badRequest("用户名已存在");
        }
        return userDao.insert(username, encoder.encode(password),
                nickname == null || nickname.isBlank() ? username : nickname);
    }

    public void updateNickname(Long id, String nickname) {
        get(id);
        userDao.updateNickname(id, nickname);
    }

    public void updateStatus(Long id, int status) {
        get(id);
        if (status != 0 && status != 1) {
            throw BizException.badRequest("status 只能为 0 或 1");
        }
        userDao.updateStatus(id, status);
    }

    public void delete(Long id) {
        get(id);
        userDao.delete(id);
    }

    public void assignRoles(Long id, List<Long> roleIds) {
        get(id);
        userDao.replaceRoles(id, roleIds == null ? List.of() : roleIds);
    }
}
