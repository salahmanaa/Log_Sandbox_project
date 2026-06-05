package model;

import java.sql.Timestamp;

public class LogSource {
    private int id;
    private String name;
    private String type;
    private String format;
    private String regexPattern;
    private int createdBy;
    private Timestamp createdAt;

    public LogSource() {}

    public LogSource(int id, String name, String type, String format, String regexPattern, int createdBy, Timestamp createdAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.format = format;
        this.regexPattern = regexPattern;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getRegexPattern() {
        return regexPattern;
    }

    public void setRegexPattern(String regexPattern) {
        this.regexPattern = regexPattern;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
