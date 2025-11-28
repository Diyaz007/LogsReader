package alatoo.testproject.service;

import alatoo.testproject.Entity.Log;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SearchService {
    private final FileStateService stateService;

    public SearchService(FileStateService stateService) {
        this.stateService = stateService;
    }
    public List<Log> searchByMessage(String query, boolean caseSensitive) throws IOException {
        if (query == null || query.isEmpty()) {
            throw new IllegalArgumentException("Query must be provided");
        }
        Path file = stateService.getCurrentFile();
        if (file == null || !Files.exists(file)) {
            throw new IllegalStateException("No log file uploaded yet.");
        }

        String q = caseSensitive ? query : query.toLowerCase();
        List<Log> results = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(file)) {
            String line;
            while ((line = br.readLine()) != null) {
                Optional<Log> maybe = LinesParser.parse(line);
                if (maybe.isPresent()) {
                    Log log = maybe.get();
                    String message = log.getMessage();
                    String messageToCheck = caseSensitive ? message : message.toLowerCase();
                    if (messageToCheck.contains(q)) {
                        results.add(log);
                    }
                }
            }
        }

        return results;
    }
}
