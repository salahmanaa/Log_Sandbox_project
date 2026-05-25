package model;

import java.sql.Timestamp;

public class LogFile {
    private int id;
    private int sourceId;
    private String filename;
    private Timestamp uploadDate;
    private long size;
    private String status; // 'UPLOADED', 'PARSING', 'DONE', 'FAILED'
    private int uploadedBy;

    public LogFile() {}

    public LogFile(int id, int sourceId, String filename, Timestamp uploadDate, long size, String status, int uploadedBy) {
        this.id = id;
        this.sourceId = sourceId;
        this.filename = filename;
        this.uploadDate = uploadDate;
        this.size = size;
        this.status = status;
        this.uploadedBy = uploadedBy;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSourceId() {
        return sourceId;
    }

    public void setSourceId(int sourceId) {
        this.sourceId = sourceId;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public Timestamp getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(Timestamp uploadDate) {
        this.uploadDate = uploadDate;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(int uploadedBy) {
        this.uploadedBy = uploadedBy;
    }
}
