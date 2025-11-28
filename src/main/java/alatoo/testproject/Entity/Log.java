package alatoo.testproject.Entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class Log {
    private LocalDateTime timestamp;
    private String level;
    private String thread;
    private String logger;
    private String message;

    public Log(LocalDateTime timestamp,
               String level,
               String thread,
               String logger,
               String message) {
        this.timestamp = timestamp;
        this.level = level;
        this.thread = thread;
        this.logger = logger;
        this.message = message;
    }

    public Log() {
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getLevel() {
        return level;
    }

    public String getThread() {
        return thread;
    }

    public String getLogger() {
        return logger;
    }

    public String getMessage() {
        return message;
    }
}
