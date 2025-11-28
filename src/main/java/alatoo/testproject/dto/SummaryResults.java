package alatoo.testproject.dto;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
public class SummaryResults {
    private final String fileName;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final long duration;
    private final Map<String, Long> levelCounts;

    public SummaryResults(String fileName,
                          LocalDateTime start,
                          LocalDateTime end,
                          long duration,
                          Map<String, Long> levelCounts) {
        this.fileName = fileName;
        this.start = start;
        this.end = end;
        this.duration = duration;
        this.levelCounts = levelCounts;
    }

    public String getFileName() {
        return fileName;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public long getDuration() {
        return duration;
    }

    public Map<String, Long> getLevelCounts() {
        return levelCounts;
    }

    @Override
    public String toString() {
        return "SummaryResults{" +
                "fileName='" + fileName + '\'' +
                ", start=" + start +
                ", end=" + end +
                ", duration=" + duration +
                ", levelCounts=" + levelCounts +
                '}';
    }
}
