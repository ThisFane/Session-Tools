package art.merls.sessiontools.util;

import art.merls.sessiontools.storage.SaveUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Utility class for managing automatic backups of the campaign data directory.
 * Creates zip archives with time-based throttling and automatic cleanup of old backups.
 */
public class BackupManager {
    
    private static final Duration MIN_BACKUP_INTERVAL = Duration.ofHours(1);
    private static final DateTimeFormatter BACKUP_NAME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    
    private static Instant lastBackupTime = null;
    
    /**
     * Checks if a backup is due based on the minimum interval and creates one if needed.
     * Backups are created only if at least 1 hour has passed since the last backup.
     */
    public static void backupIfDue() {
        // Check if enough time has passed since the last backup
        if (lastBackupTime != null) {
            Duration elapsed = Duration.between(lastBackupTime, Instant.now());
            if (elapsed.compareTo(MIN_BACKUP_INTERVAL) < 0) {
                return; // Not enough time has passed
            }
        }
        
        createBackup();
    }
    
    /**
     * Creates a zip archive of the campaign directory.
     */
    private static void createBackup() {
        String sourceDir = SaveUtil.getSaveLocation();
        String backupDir = getBackupDirectory();
        String backupFileName = "backup-" + LocalDateTime.now().format(BACKUP_NAME_FORMAT) + ".zip";
        String backupFilePath = backupDir + File.separator + backupFileName;
        
        try {
            // Ensure backup directory exists
            Path backupPath = Paths.get(backupDir);
            if (!Files.exists(backupPath)) {
                Files.createDirectories(backupPath);
            }
            
            // Create zip archive
            Path sourcePath = Paths.get(sourceDir);
            if (!Files.exists(sourcePath)) {
                System.out.println("Backup skipped: source directory does not exist: " + sourceDir);
                return;
            }
            
            try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(backupFilePath))) {
                zipDirectory(sourcePath, sourcePath, zos);
            }
            
            lastBackupTime = Instant.now();
            System.out.println("Backup created: " + backupFilePath);
            
        } catch (IOException e) {
            System.err.println("Error creating backup: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Recursively adds files and directories to the zip archive.
     *
     * @param basePath The base path of the directory being zipped
     * @param currentPath The current path being processed
     * @param zos The ZipOutputStream to write to
     * @throws IOException if an I/O error occurs
     */
    private static void zipDirectory(Path basePath, Path currentPath, ZipOutputStream zos) throws IOException {
        Files.walkFileTree(currentPath, new FileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                String entryName = basePath.relativize(dir).toString();
                if (!entryName.isEmpty()) {
                    ZipEntry entry = new ZipEntry(entryName + "/");
                    zos.putNextEntry(entry);
                    zos.closeEntry();
                }
                return FileVisitResult.CONTINUE;
            }
            
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String entryName = basePath.relativize(file).toString();
                ZipEntry entry = new ZipEntry(entryName);
                zos.putNextEntry(entry);
                try (FileInputStream fis = new FileInputStream(file.toFile())) {
                    byte[] buffer = new byte[4096];
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                }
                zos.closeEntry();
                return FileVisitResult.CONTINUE;
            }
            
            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) throws IOException {
                System.err.println("Failed to read file during backup: " + file);
                return FileVisitResult.CONTINUE;
            }
            
            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                return FileVisitResult.CONTINUE;
            }
        });
    }
    
    /**
     * Deletes the oldest backups when the number of backups exceeds the maximum limit.
     *
     * @param maxKeep The maximum number of backups to keep
     */
    public static void cleanupOldBackups(int maxKeep) {
        String backupDir = getBackupDirectory();
        File dir = new File(backupDir);
        
        if (!dir.exists() || !dir.isDirectory()) {
            return;
        }
        
        // Find all backup files
        File[] backupFiles = dir.listFiles((d, name) -> name.startsWith("backup-") && name.endsWith(".zip"));
        
        if (backupFiles == null || backupFiles.length <= maxKeep) {
            return; // No cleanup needed
        }
        
        // Sort by name (which includes timestamp) to get oldest first
        Arrays.sort(backupFiles, Comparator.comparing(File::getName));
        
        // Delete oldest backups beyond the limit
        int toDelete = backupFiles.length - maxKeep;
        for (int i = 0; i < toDelete; i++) {
            File fileToDelete = backupFiles[i];
            if (fileToDelete.delete()) {
                System.out.println("Deleted old backup: " + fileToDelete.getName());
            } else {
                System.err.println("Failed to delete old backup: " + fileToDelete.getName());
            }
        }
    }
    
    /**
     * Returns the backup directory path, respecting dev mode.
     * In production: ~/Session Tool/backups/
     * In dev mode: backups/
     *
     * @return The backup directory path
     */
    public static String getBackupDirectory() {
        return SaveUtil.getBackupLocation();
    }
    
    /**
     * Gets the time of the last backup.
     *
     * @return The Instant of the last backup, or null if no backup has been made
     */
    public static Instant getLastBackupTime() {
        return lastBackupTime;
    }
    
    /**
     * Sets the time of the last backup.
     *
     * @param time The Instant to set as the last backup time
     */
    public static void setLastBackupTime(Instant time) {
        lastBackupTime = time;
    }
}
