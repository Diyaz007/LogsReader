package alatoo.testproject.service;

import alatoo.testproject.Entity.Log;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LinesParser {
    private static final Pattern PATTERN = Pattern.compile(
            "^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3})\\s+(\\S+)\\s+\\[(.+?)]\\s+(\\S+)\\s+-\\s+(.*)$"
    );
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public static Optional<Log> parse(String line) {
        if (line == null) return Optional.empty();
        Matcher m = PATTERN.matcher(line);
        if (!m.find()) {
            return Optional.empty();
        }
        try {
            String ts = m.group(1);
            String level = m.group(2);
            String thread = m.group(3);
            String logger = m.group(4);
            String message = m.group(5);

            LocalDateTime time = LocalDateTime.parse(ts, FORMATTER);
            return Optional.of(new Log(time, level, thread, logger, message));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
