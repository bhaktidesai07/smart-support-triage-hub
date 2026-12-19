package com.winnoviz.triage.repository;

import com.winnoviz.triage.model.Inquiry;
import java.sql.Timestamp;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/** All SQL lives here. Uses plain JDBC (JdbcTemplate) so every query is easy to read. */
@Repository
public class InquiryRepository {

    private final JdbcTemplate jdbc;

    public InquiryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Inquiry> MAPPER = (rs, rowNum) -> {
        Inquiry i = new Inquiry();
        i.setId(rs.getLong("id"));
        i.setName(rs.getString("name"));
        i.setContact(rs.getString("contact"));
        i.setMessage(rs.getString("message"));
        i.setCategory(rs.getString("category"));
        i.setUrgency(rs.getString("urgency"));
        i.setSummary(rs.getString("summary"));
        i.setSuggestedReply(rs.getString("suggested_reply"));
        i.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("created_at");
        i.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        return i;
    };

    public Inquiry save(Inquiry i) {
        Long id = jdbc.queryForObject(
                "INSERT INTO inquiries (name, contact, message, category, urgency, summary, suggested_reply, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, 'New') RETURNING id",
                Long.class,
                i.getName(), i.getContact(), i.getMessage(), i.getCategory(),
                i.getUrgency(), i.getSummary(), i.getSuggestedReply());
        i.setId(id);
        i.setStatus("New");
        return i;
    }

    /** status == null means "all". */
    public List<Inquiry> findAll(String status) {
        if (status == null) {
            return jdbc.query("SELECT * FROM inquiries ORDER BY created_at DESC, id DESC", MAPPER);
        }
        return jdbc.query("SELECT * FROM inquiries WHERE status = ? ORDER BY created_at DESC, id DESC", MAPPER, status);
    }

    public boolean updateStatus(long id, String status) {
        return jdbc.update("UPDATE inquiries SET status = ? WHERE id = ?", status, id) > 0;
    }

    public Inquiry findById(long id) {
        List<Inquiry> list = jdbc.query("SELECT * FROM inquiries WHERE id = ?", MAPPER, id);
        return list.isEmpty() ? null : list.get(0);
    }
}
