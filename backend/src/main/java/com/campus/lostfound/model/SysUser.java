package com.campus.lostfound.model;

import java.time.LocalDateTime;

public record SysUser(Long id, String username, String passwordHash, String nickname,
                      int status, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
