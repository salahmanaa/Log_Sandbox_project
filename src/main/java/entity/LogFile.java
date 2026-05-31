package entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "log_files")
public class LogFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    private long fileSize;

    private LocalDateTime uploadedAt;

    private String format;

    private int entryCount;

    public LogFile() {}

    public LogFile(String fileName, long fileSize, String format) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.format = format;
        this.uploadedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public int getEntryCount() { return entryCount; }
    public void setEntryCount(int entryCount) { this.entryCount = entryCount; }
}
