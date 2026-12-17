package com.campus.lostfound.dao;

import com.campus.lostfound.model.LostItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Repository
public class LostItemDao {
    private final JdbcTemplate jdbc;

    public LostItemDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<LostItem> mapper = (rs, i) -> new LostItem(
            rs.getLong("id"), rs.getLong("publisher_id"), rs.getString("name"), rs.getString("category"),
            rs.getString("place"),
            rs.getTimestamp("event_time") == null ? null : rs.getTimestamp("event_time").toLocalDateTime(),
            rs.getString("description"), rs.getString("image"), rs.getString("status"),
            rs.getTimestamp("created_at") == null ? null : rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at") == null ? null : rs.getTimestamp("updated_at").toLocalDateTime());

    public Long insert(LostItem item) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO lost_item(publisher_id, name, category, place, event_time, description, image, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, item.publisherId());
            ps.setString(2, item.name());
            ps.setString(3, item.category());
            ps.setString(4, item.place());
            ps.setTimestamp(5, item.eventTime() == null ? null : Timestamp.valueOf(item.eventTime()));
            ps.setString(6, item.description());
            ps.setString(7, item.image());
            ps.setString(8, item.status());
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public LostItem findById(Long id) {
        List<LostItem> list = jdbc.query("SELECT * FROM lost_item WHERE id = ?", mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void update(LostItem item) {
        jdbc.update("UPDATE lost_item SET name = ?, category = ?, place = ?, event_time = ?, description = ?, image = ? WHERE id = ?",
                item.name(), item.category(), item.place(),
                item.eventTime() == null ? null : Timestamp.valueOf(item.eventTime()),
                item.description(), item.image(), item.id());
    }

    public void updateStatus(Long id, String status) {
        jdbc.update("UPDATE lost_item SET status = ? WHERE id = ?", status, id);
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM lost_item WHERE id = ?", id);
    }

    public List<LostItem> page(String status, String keyword, int offset, int size) {
        StringBuilder sql = new StringBuilder("SELECT * FROM lost_item WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            args.add(status);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND name LIKE ?");
            args.add("%" + keyword + "%");
        }
        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        args.add(size);
        args.add(offset);
        return jdbc.query(sql.toString(), mapper, args.toArray());
    }

    public long count(String status, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM lost_item WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            args.add(status);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND name LIKE ?");
            args.add("%" + keyword + "%");
        }
        Long n = jdbc.queryForObject(sql.toString(), Long.class, args.toArray());
        return n == null ? 0 : n;
    }
}
