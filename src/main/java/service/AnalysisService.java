package service;

import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalysisService {

    public AnalysisService() {}

    /**
     * Detects log volume and error peaks based on the dynamic threshold: Mean + 2 * Standard Deviation.
     */
    public boolean detectPeakAnomalies(Map<String, Integer> errorCountsOverTime) {
        if (errorCountsOverTime == null || errorCountsOverTime.size() < 2) {
            return false;
        }
        
        double sum = 0;
        for (int count : errorCountsOverTime.values()) {
            sum += count;
        }
        double mean = sum / errorCountsOverTime.size();
        
        double sdSum = 0;
        for (int count : errorCountsOverTime.values()) {
            sdSum += Math.pow(count - mean, 2);
        }
        double stdDev = Math.sqrt(sdSum / errorCountsOverTime.size());
        
        double threshold = mean + 2 * stdDev;
        
        for (int count : errorCountsOverTime.values()) {
            if (count > threshold && count > 5) { // Ensure it is a significant count
                return true;
            }
        }
        return false;
    }

    /**
     * Generates general statistics from the logs (errors per hour, top errors, levels distribution).
     */
    public Map<String, Object> getGlobalStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try (Connection conn = DBConnection.getConnection()) {
            // 1. Total logs
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM log_entries");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("total_logs", rs.getInt(1));
                }
            }
            
            // 2. Total errors (ERROR + FATAL)
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM log_entries WHERE level IN ('ERROR', 'FATAL')");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("total_errors", rs.getInt(1));
                }
            }
            
            // 3. Total alerts (FATAL)
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM log_entries WHERE level = 'FATAL'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("total_alerts", rs.getInt(1));
                }
            }
            
            // 4. Total files
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM log_files");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("total_files", rs.getInt(1));
                }
            }
            
            // 5. Level distribution
            int levelInfo = 0, levelWarn = 0, levelError = 0, levelFatal = 0;
            try (PreparedStatement ps = conn.prepareStatement("SELECT level, COUNT(*) FROM log_entries GROUP BY level");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String lvl = rs.getString(1);
                    int count = rs.getInt(2);
                    if ("INFO".equalsIgnoreCase(lvl)) {
                        levelInfo = count;
                    } else if ("WARN".equalsIgnoreCase(lvl)) {
                        levelWarn = count;
                    } else if ("ERROR".equalsIgnoreCase(lvl)) {
                        levelError = count;
                    } else if ("FATAL".equalsIgnoreCase(lvl)) {
                        levelFatal = count;
                    }
                }
            }
            stats.put("level_info", levelInfo);
            stats.put("level_warn", levelWarn);
            stats.put("level_error", levelError);
            stats.put("level_fatal", levelFatal);
            
            // 6. Errors per day (last 7 days trend using ISO 8601 day index 1 to 7)
            int[] trend = new int[8];
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT CAST(to_char(timestamp, 'ID') AS INTEGER), COUNT(*) FROM log_entries " +
                    "WHERE level IN ('ERROR', 'FATAL') GROUP BY to_char(timestamp, 'ID')");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int day = rs.getInt(1);
                    int count = rs.getInt(2);
                    if (day >= 1 && day <= 7) {
                        trend[day] = count;
                    }
                }
            }
            for (int i = 1; i <= 7; i++) {
                stats.put("trend_" + i, trend[i]);
            }
            
            // 7. Top 10 errors
            List<Map<String, Object>> topErrors = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT message, source_host, COUNT(*) as qty, MAX(timestamp) as last_seen " +
                    "FROM log_entries WHERE level IN ('ERROR', 'FATAL') " +
                    "GROUP BY message, source_host ORDER BY qty DESC LIMIT 10");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> err = new HashMap<>();
                    err.put("message", rs.getString("message"));
                    err.put("host", rs.getString("source_host"));
                    err.put("count", rs.getInt("qty"));
                    err.put("last_occurrence", rs.getTimestamp("last_seen"));
                    topErrors.add(err);
                }
            }
            stats.put("top_errors", topErrors);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return stats;
    }
}
