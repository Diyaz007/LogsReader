package alatoo.testproject.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Component;
import java.nio.file.Path;
import java.nio.file.Paths;


@Component
public class StorageConfig {
    @Value("${logs.storage-dir}")
    private String storageDir;

    @Value("${logs.current-filename}")
    private String filename;

    @Value("${analysis.top-messages.default-limit}")
    private int defaultMassageLimit;

    public Path getStorageDirPath() {
        return Paths.get(storageDir);
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public int getDefaultMassageLimit() {
        return defaultMassageLimit;
    }

    public void setDefaultMassageLimit(int defaultMassageLimit) {
        this.defaultMassageLimit = defaultMassageLimit;
    }
}
