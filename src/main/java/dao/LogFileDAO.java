package dao;

import model.LogFile;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LogFileDAO {

    public LogFileDAO() {}

    private LogFile mapLogFile(ResultSet rs) throws SQLException {
        return new LogFile(
            rs.getInt("id"),
            rs.getObject("source_id") != null ? rs.getInt("source_id") : 0,
            rs.getString("filename"),
            rs.getTimestamp("upload_date"),
            rs.getLong("size"),
            rs.getString("status"),
            rs.getObject("uploaded_by") != null ? rs.getInt("uploaded_by") : 0
        );
    }

    public LogFile findById(int id) {
        String sql = "SELECT * FROM log_files WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapLogFile(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean create(LogFile logFile) {
        String sql = "INSERT INTO log_files (source_id, filename, upload_date, size, status, uploaded_by) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            if (logFile.getSourceId() > 0) {
                ps.setInt(1, logFile.getSourceId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, logFile.getFilename());
            ps.setTimestamp(3, logFile.getUploadDate() != null ? logFile.getUploadDate() : new java.sql.Timestamp(System.currentTimeMillis()));
            ps.setLong(4, logFile.getSize());
            ps.setString(5, logFile.getStatus());
            if (logFile.getUploadedBy() > 0) {
                ps.setInt(6, logFile.getUploadedBy());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        logFile.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE log_files SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<LogFile> findAll() {
        List<LogFile> list = new ArrayList<>();
        String sql = "SELECT * FROM log_files ORDER BY upload_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapLogFile(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
