package model;

import java.sql.Timestamp;

public class LogEntry {
    private int id;
    private int fileId;
    private Timestamp timestamp;
    private String level; // 'INFO', 'WARN', 'ERROR', 'FATAL'
    private String message;
    private String sourceHost;
    private String rawLine;

    public LogEntry() {}

    public LogEntry(int id, int fileId, Timestamp timestamp, String level, String message, String sourceHost, String rawLine) {
        this.id = id;
        this.fileId = fileId;
        this.timestamp = timestamp;
        this.level = level;
        this.message = message;
        this.sourceHost = sourceHost;
        this.rawLine = rawLine;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFileId() {
        return fileId;
    }

    public void setFileId(int fileId) {
        this.fileId = fileId;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSourceHost() {
        return sourceHost;
    }

    public void setSourceHost(String sourceHost) {
        this.sourceHost = sourceHost;
    }

    public String getRawLine() {
        return rawLine;
    }

    public void setRawLine(String rawLine) {
        this.rawLine = rawLine;
    }
}
