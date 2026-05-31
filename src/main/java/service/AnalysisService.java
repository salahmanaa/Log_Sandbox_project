package service;

import dao.LogEntryDAO;
import dao.LogFileDAO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalysisService {

    private final LogEntryDAO logEntryDAO = new LogEntryDAO();
    private final LogFileDAO logFileDAO = new LogFileDAO();

    public Map<String, Object> getGlobalStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalLogs = logEntryDAO.countAll();
        long totalErrors = logEntryDAO.countByLevel("ERROR") + logEntryDAO.countByLevel("FATAL");
        long totalWarnings = logEntryDAO.countByLevel("WARN");
        long fileCount = logFileDAO.countAll();

        Map<String, Long> levels = logEntryDAO.getLevelDistribution();
        long infoCount = levels.getOrDefault("INFO", 0L);
        long warnCount = levels.getOrDefault("WARN", 0L);
        long errorCount = levels.getOrDefault("ERROR", 0L);
        long fatalCount = levels.getOrDefault("FATAL", 0L);

        stats.put("totalLogs", totalLogs);
        stats.put("totalErrors", totalErrors);
        stats.put("totalWarnings", totalWarnings);
        stats.put("fileCount", fileCount);
        stats.put("levelDistribution", levels);
        stats.put("infoCount", infoCount);
        stats.put("warnCount", warnCount);
        stats.put("errorCount", errorCount);
        stats.put("fatalCount", fatalCount);
        stats.put("topErrors", logEntryDAO.getTopErrors(10));
        stats.put("alertCount", totalErrors > 0 ? Math.min(totalErrors, 99) : 0);

        return stats;
    }
}
