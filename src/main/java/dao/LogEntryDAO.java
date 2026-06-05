package dao;

import model.LogEntry;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class LogEntryDAO {

    public LogEntryDAO() {}

    public boolean create(LogEntry entry) {
        String sql = "INSERT INTO log_entries (file_id, timestamp, level, message, source_host, raw_line) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, entry.getFileId());
            ps.setTimestamp(2, entry.getTimestamp());
            ps.setString(3, entry.getLevel());
            ps.setString(4, entry.getMessage());
            ps.setString(5, entry.getSourceHost());
            ps.setString(6, entry.getRawLine());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean createBatch(List<LogEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return true;
        }
        String sql = "INSERT INTO log_entries (file_id, timestamp, level, message, source_host, raw_line) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            ps = conn.prepareStatement(sql);
            
            int count = 0;
            for (LogEntry entry : entries) {
                ps.setInt(1, entry.getFileId());
                ps.setTimestamp(2, entry.getTimestamp());
                ps.setString(3, entry.getLevel());
                ps.setString(4, entry.getMessage());
                ps.setString(5, entry.getSourceHost());
                ps.setString(6, entry.getRawLine());
                ps.addBatch();
                
                count++;
                if (count % 1000 == 0) {
                    ps.executeBatch();
                }
            }
            ps.executeBatch();
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    public List<LogEntry> search(String keyword, Timestamp start, Timestamp end, String level, int limit, int offset) {
        List<LogEntry> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM log_entries WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (message ILIKE ? OR raw_line ILIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (start != null) {
            sql.append(" AND timestamp >= ?");
            params.add(start);
        }
        if (end != null) {
            sql.append(" AND timestamp <= ?");
            params.add(end);
        }
        if (level != null && !level.trim().isEmpty() && !"ALL".equalsIgnoreCase(level)) {
            sql.append(" AND level = ?");
            params.add(level.trim().toUpperCase());
        }
        
        sql.append(" ORDER BY timestamp DESC, id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new LogEntry(
                        rs.getInt("id"),
                        rs.getInt("file_id"),
                        rs.getTimestamp("timestamp"),
                        rs.getString("level"),
                        rs.getString("message"),
                        rs.getString("source_host"),
                        rs.getString("raw_line")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countSearch(String keyword, Timestamp start, Timestamp end, String level) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM log_entries WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (message ILIKE ? OR raw_line ILIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (start != null) {
            sql.append(" AND timestamp >= ?");
            params.add(start);
        }
        if (end != null) {
            sql.append(" AND timestamp <= ?");
            params.add(end);
        }
        if (level != null && !level.trim().isEmpty() && !"ALL".equalsIgnoreCase(level)) {
            sql.append(" AND level = ?");
            params.add(level.trim().toUpperCase());
        }
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
