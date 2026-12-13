package com.campus.lostfound.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.Date;

@Repository
public class TokenBlacklistDao {
    private final JdbcTemplate jdbc;

    public TokenBlacklistDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void add(String tokenHash, Date expiresAt) {
        jdbc.update("INSERT IGNORE INTO token_blacklist(token_hash, expires_at) VALUES (?, ?)",
                tokenHash, new Timestamp(expiresAt.getTime()));
    }

    public boolean exists(String tokenHash) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM token_blacklist WHERE token_hash = ?",
                Long.class, tokenHash);
        return n != null && n > 0;
    }
}
