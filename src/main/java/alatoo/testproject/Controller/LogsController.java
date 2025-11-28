package alatoo.testproject.Controller;

import alatoo.testproject.Entity.Log;
import alatoo.testproject.config.StorageConfig;
import alatoo.testproject.dto.SummaryResults;
import alatoo.testproject.dto.TopMessage;
import alatoo.testproject.service.FileStateService;
import alatoo.testproject.service.LogAnalysisService;
import alatoo.testproject.service.SearchService;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/logs")
public class LogsController {
    private final StorageConfig storageConfig;
    private final FileStateService stateService;
    private final LogAnalysisService analysisService;
    private final SearchService searchService;

    public LogsController(StorageConfig storageConfig,
                          FileStateService stateService,
                          LogAnalysisService analysisService,
                          SearchService searchService) {
        this.storageConfig = storageConfig;
        this.stateService = stateService;
        this.analysisService = analysisService;
        this.searchService = searchService;
    }

    @PostConstruct
    public void init() throws IOException {
        Path dir = storageConfig.getStorageDirPath();
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
    }
    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", "File is missing"));
        }

        String filename = StringUtils.cleanPath(storageConfig.getFilename());
        Path target = storageConfig.getStorageDirPath().resolve(filename);

        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        stateService.setCurrentFile(target.toAbsolutePath());

        return ResponseEntity.ok(Map.of("status", "success", "message", "File uploaded and saved.", "fileName", filename));
    }

    @GetMapping("/analysis/summary")
    public ResponseEntity<?> summary() {
        try {
            SummaryResults s = analysisService.analyzeSummary();
            // Build response map (convert LocalDateTime to ISO string)
            return ResponseEntity.ok(Map.of(
                    "fileName", s.getFileName(),
                    "timeRange", Map.of(
                            "start", s.getStart() != null ? s.getStart().toString() : null,
                            "end", s.getEnd() != null ? s.getEnd().toString() : null,
                            "durationMillis", s.getDuration()
                    ),
                    "levelCounts", s.getLevelCounts()
            ));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("status", "error", "message", ex.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("status", "error", "message", "Unable to read log file"));
        }
    }

    @GetMapping("/analysis/top-messages")
    public ResponseEntity<?> topMessages(@RequestParam(value = "limit", required = false) Integer limit) {
        try {
            int lim = (limit != null && limit > 0) ? limit : storageConfig.getDefaultMassageLimit();
            List<TopMessage> top = analysisService.topMessages(lim);
            return ResponseEntity.ok(top);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("status", "error", "message", ex.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("status", "error", "message", "Unable to read log file"));
        }
    }
    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam("query") String query,
                                    @RequestParam(value = "caseSensitive", required = false, defaultValue = "false") boolean caseSensitive) {
        try {
            List<Log> results = searchService.searchByMessage(query, caseSensitive);
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("status", "error", "message", ex.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("status", "error", "message", "Unable to read log file"));
        }
    }
}
