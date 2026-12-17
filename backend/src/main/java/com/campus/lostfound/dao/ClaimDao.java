package com.campus.lostfound.dao;

import com.campus.lostfound.model.ClaimRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ClaimDao {
    private final JdbcTemplate jdbc;

    public ClaimDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<ClaimRecord> mapper = (rs, i) -> new ClaimRecord(
            rs.getLong("id"), rs.getString("item_type"), rs.getLong("item_id"), rs.getLong("applicant_id"),
            rs.getString("proof"), rs.getString("status"),
            rs.getObject("reviewer_id") == null ? null : rs.getLong("reviewer_id"),
            rs.getTimestamp("created_at") == null ? null : rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at") == null ? null : rs.getTimestamp("updated_at").toLocalDateTime());

    public Long insert(ClaimRecord claim) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO claim_record(item_type, item_id, applicant_id, proof, status) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, claim.itemType());
            ps.setLong(2, claim.itemId());
            ps.setLong(3, claim.applicantId());
            ps.setString(4, claim.proof());
            ps.setString(5, claim.status());
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public ClaimRecord findById(Long id) {
        List<ClaimRecord> list = jdbc.query("SELECT * FROM claim_record WHERE id = ?", mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void updateStatus(Long id, String status, Long reviewerId) {
        jdbc.update("UPDATE claim_record SET status = ?, reviewer_id = ? WHERE id = ?", status, reviewerId, id);
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM claim_record WHERE id = ?", id);
    }

    public List<ClaimRecord> page(Long applicantId, String status, int offset, int size) {
        StringBuilder sql = new StringBuilder("SELECT * FROM claim_record WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (applicantId != null) {
            sql.append(" AND applicant_id = ?");
            args.add(applicantId);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            args.add(status);
        }
        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        args.add(size);
        args.add(offset);
        return jdbc.query(sql.toString(), mapper, args.toArray());
    }

    public long count(Long applicantId, String status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM claim_record WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (applicantId != null) {
            sql.append(" AND applicant_id = ?");
            args.add(applicantId);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            args.add(status);
        }
        Long n = jdbc.queryForObject(sql.toString(), Long.class, args.toArray());
        return n == null ? 0 : n;
    }
}
