package art.merls.sessiontools.storage;

import java.nio.file.Path;

public class CorruptedSaveException extends RuntimeException {
    
    private final Path file;
    private final String content;
    
    public CorruptedSaveException(Path file, String content, Throwable cause) {
        super("Invalid JSON in " + file, cause);
        this.file = file;
        this.content = content;
    }
    
    public Path getFile() {
        return file;
    }
    
    public String getContent() {
        return content;
    }
}
