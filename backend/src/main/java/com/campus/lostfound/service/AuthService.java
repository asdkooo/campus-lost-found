package com.campus.lostfound.service;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.dao.TokenBlacklistDao;
import com.campus.lostfound.dao.UserDao;
import com.campus.lostfound.dto.AuthDtos.LoginResponse;
import com.campus.lostfound.dto.AuthDtos.MeVO;
import com.campus.lostfound.model.SysUser;
import com.campus.lostfound.security.AuthInterceptor;
import com.campus.lostfound.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class AuthService {
    private static final Pattern PASSWORD_RULE = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{6,}$");

    private final UserDao userDao;
    private final TokenBlacklistDao blacklistDao;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder;

    public AuthService(UserDao userDao, TokenBlacklistDao blacklistDao, JwtUtil jwtUtil,
                       BCryptPasswordEncoder encoder) {
        this.userDao = userDao;
        this.blacklistDao = blacklistDao;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    public Long register(String username, String password, String nickname) {
        if (password == null || !PASSWORD_RULE.matcher(password).matches()) {
            throw BizException.badRequest("密码至少 6 位且必须包含字母和数字");
        }
        if (userDao.findByUsername(username) != null) {
            throw BizException.badRequest("用户名已存在");
        }
        Long id = userDao.insert(username, encoder.encode(password),
                nickname == null || nickname.isBlank() ? username : nickname);
        userDao.addRoleByCode(id, "student");
        return id;
    }

    public LoginResponse login(String username, String password) {
        SysUser user = userDao.findByUsername(username);
        if (user == null || !encoder.matches(password, user.passwordHash())) {
            throw BizException.unauthorized("用户名或密码错误");
        }
        if (user.status() != 1) {
            throw BizException.forbidden("账号已被禁用");
        }
        String token = jwtUtil.generate(user.id(), user.username());
        return new LoginResponse(token, user.id(), user.username(),
                userDao.findRoleCodes(user.id()), userDao.findPermissionCodes(user.id()));
    }

    public void logout(String token) {
        Claims claims = jwtUtil.parse(token);
        blacklistDao.add(AuthInterceptor.tokenHash(token), jwtUtil.getExpiration(claims));
    }

    public MeVO me(Long userId) {
        SysUser user = userDao.findById(userId);
        if (user == null) {
            throw BizException.unauthorized("账号不可用");
        }
        return new MeVO(user.id(), user.username(), user.nickname(),
                userDao.findRoleCodes(userId), userDao.findPermissionCodes(userId));
    }
}
