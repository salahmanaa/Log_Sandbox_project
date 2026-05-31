package entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "log_entries")
public class LogEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 10)
    private String level;

    @Column(length = 2000)
    private String message;

    private LocalDateTime timestamp;

    @Column(length = 100)
    private String source;

    @Column(length = 4000)
    private String rawLine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "log_file_id")
    private LogFile logFile;

    public LogEntry() {}

    public LogEntry(String level, String message, String source, String rawLine, LocalDateTime timestamp) {
        this.level = level;
        this.message = message;
        this.source = source;
        this.rawLine = rawLine;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getRawLine() { return rawLine; }
    public void setRawLine(String rawLine) { this.rawLine = rawLine; }

    public LogFile getLogFile() { return logFile; }
    public void setLogFile(LogFile logFile) { this.logFile = logFile; }
}
