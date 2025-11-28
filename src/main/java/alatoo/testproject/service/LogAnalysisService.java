package alatoo.testproject.service;

import alatoo.testproject.Entity.Log;
import alatoo.testproject.config.StorageConfig;
import alatoo.testproject.dto.SummaryResults;
import alatoo.testproject.dto.TopMessage;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LogAnalysisService {
    private final FileStateService stateService;
    private final StorageConfig config;

    public LogAnalysisService(FileStateService stateService, StorageConfig config) {
        this.stateService = stateService;
        this.config = config;
    }

    public SummaryResults analyzeSummary() throws IOException {
        Path file = stateService.getCurrentFile();
        if (file == null || !Files.exists(file)) {
            throw new IllegalStateException("File not uploaded");
        }

        Map<String, Long> levelCounts = new HashMap<>();
        LocalDateTime first = null;
        LocalDateTime last = null;
        try (BufferedReader br = Files.newBufferedReader(file)) {
            String line;
            while ((line = br.readLine()) != null) {
                Optional<Log> maybe = LinesParser.parse(line);
                if (maybe.isPresent()) {
                    Log e = maybe.get();
                    String level = e.getLevel();
                    levelCounts.put(level, levelCounts.getOrDefault(level, 0L) + 1);
                    if (first == null || e.getTimestamp().isBefore(first)) first = e.getTimestamp();
                    if (last == null || e.getTimestamp().isAfter(last)) last = e.getTimestamp();
                }
            }
        }

        long durationMillis = 0;
        if (first != null && last != null) {
            durationMillis = Duration.between(first, last).toMillis();
        }

        String fileName = file.getFileName().toString();
        return new SummaryResults(fileName, first, last, durationMillis, levelCounts);

    }
    public List<TopMessage> topMessages(int limit) throws IOException {
        Path file = stateService.getCurrentFile();
        if (file == null || !Files.exists(file)) {
            throw new IllegalStateException("No log file uploaded yet.");
        }

        Map<String, Long> messageCount = new HashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Optional<Log> maybe = LinesParser.parse(line);
                if (maybe.isPresent()) {
                    String message = maybe.get().getMessage();
                    messageCount.put(message, messageCount.getOrDefault(message, 0L) + 1);
                }
            }
        }

        return messageCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(e -> new TopMessage(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }
}
