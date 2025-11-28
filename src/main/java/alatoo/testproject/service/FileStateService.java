package alatoo.testproject.service;

import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class FileStateService {
    private final AtomicReference<Path> currentFile = new AtomicReference<>(null);

    public void setCurrentFile(Path path) {
        currentFile.set(path);
    }
    public Path getCurrentFile() {
        return currentFile.get();
    }
    public boolean hasFile() {
        return currentFile.get() != null;
    }
}
