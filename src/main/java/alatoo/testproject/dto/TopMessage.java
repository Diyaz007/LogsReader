package alatoo.testproject.dto;

import lombok.Getter;

public class TopMessage {
    private final String message;
    private final long count;

    public TopMessage(String message, long count) {
        this.message = message;
        this.count = count;
    }

    public String getMessage() {
        return message;
    }

    public long getCount() {
        return count;
    }
}
