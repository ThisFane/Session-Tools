package art.merls.sessiontoolmaven.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Utility class for repairing corrupted JSON files and restoring from backups.
 */
public class JsonRecoveryUtil {
    
    private static final DateTimeFormatter RECOVERY_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    
    /**
     * Tries to fix common JSON issues in the given content.
     * Returns the fixed content or null if it cannot be fixed.
     */
    public static String tryFixJson(String content) {
        if (content == null || content.trim().isEmpty()) {
            return null;
        }
        
        String trimmed = content.trim();
        
        // First try: parse as-is
        try {
            JsonParser.parseString(trimmed);
            return content; // Already valid
        } catch (JsonParseException e) {
            // Continue to fix attempts
        }
        
        String fixed = trimmed;
        
        // Fix 0: Replace C# template syntax like {1.ToString('D2')} with placeholder values
        // This handles corrupted JSON that contains C# string format expressions
        fixed = fixCSharpTemplateSyntax(fixed);
        
        // Fix 1: Remove trailing commas before ] or }
        // Handle multiple trailing commas
        fixed = fixTrailingCommas(fixed);
        
        // Fix 2: Try to balance brackets
        fixed = balanceBrackets(fixed);
        
        // Fix 3: Remove BOM if present
        if (fixed.startsWith("\uFEFF")) {
            fixed = fixed.substring(1);
        }
        
        // Fix 4: Handle null bytes
        fixed = fixed.replace("\u0000", "");
        
        // Fix 5: Fix unescaped control characters in strings
        fixed = fixUnescapedControlChars(fixed);
        
        // Try to parse the fixed content
        try {
            JsonParser.parseString(fixed.trim());
            return fixed;
        } catch (JsonParseException e) {
            // Try more aggressive fixes
        }
        
        // Fix 6: Try to find the last valid JSON array/object
        String aggressiveFix = findLastValidJson(trimmed);
        if (aggressiveFix != null) {
            return aggressiveFix;
        }
        
        return null; // Cannot fix
    }
    
    /**
     * Replaces C# template syntax like {0}, {1:D2}, {1.ToString('D2')} with placeholder values.
     * This handles corrupted JSON that contains C# string format expressions instead of actual values.
     * Since these are inside JSON strings, we replace with unquoted placeholder text.
     */
    private static String fixCSharpTemplateSyntax(String json) {
        String result = json;
        
        // Match patterns like {1.ToString('D2')}, {0:yyyy-MM-dd}, {1}, {0:D2}, etc.
        // These are inside JSON strings, so replace with plain text (no quotes needed)
        // Pattern: { followed by digits, optionally followed by .ToString('...') or :format }
        result = result.replaceAll("\\{\\d+\\.ToString\\s*\\(\\s*'[^']*'\\s*\\)\\}", "TEMPLATE_PLACEHOLDER");
        result = result.replaceAll("\\{\\d+:[^}]*\\}", "TEMPLATE_PLACEHOLDER");
        result = result.replaceAll("\\{\\d+\\}", "TEMPLATE_PLACEHOLDER");
        
        return result;
    }
    
    /**
     * Removes trailing commas before ] or } characters.
     * Handles nested structures and multiple trailing commas.
     */
    private static String fixTrailingCommas(String json) {
        // Remove trailing commas before ] and }
        // This regex handles commas followed by whitespace before closing brackets
        String result = json;
        
        // Keep fixing until no more changes
        boolean changed = true;
        while (changed) {
            changed = false;
            String before = result;
            
            // Remove comma followed by optional whitespace and closing bracket
            result = result.replaceAll(",\\s*]", "]");
            result = result.replaceAll(",\\s*}", "}");
            
            if (!result.equals(before)) {
                changed = true;
            }
        }
        
        return result;
    }
    
    /**
     * Tries to balance unmatched brackets by adding missing closing brackets.
     */
    private static String balanceBrackets(String json) {
        int braceCount = 0;
        int bracketCount = 0;
        boolean inString = false;
        boolean escaped = false;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (escaped) {
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                escaped = true;
                continue;
            }
            
            if (c == '"' && !escaped) {
                inString = !inString;
                continue;
            }
            
            if (inString) {
                continue;
            }
            
            if (c == '{') braceCount++;
            else if (c == '}') braceCount--;
            else if (c == '[') bracketCount++;
            else if (c == ']') bracketCount--;
        }
        
        StringBuilder sb = new StringBuilder(json);
        
        // Add missing closing brackets at the end
        while (bracketCount > 0) {
            sb.append(']');
            bracketCount--;
        }
        while (braceCount > 0) {
            sb.append('}');
            braceCount--;
        }
        
        return sb.toString();
    }
    
    /**
     * Fixes unescaped control characters in JSON strings.
     */
    private static String fixUnescapedControlChars(String json) {
        StringBuilder sb = new StringBuilder();
        boolean inString = false;
        boolean escaped = false;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (escaped) {
                sb.append(c);
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                sb.append(c);
                escaped = true;
                continue;
            }
            
            if (c == '"') {
                inString = !inString;
                sb.append(c);
                continue;
            }
            
            if (inString && c < 0x20 && c != '\n' && c != '\r' && c != '\t') {
                // Escape control characters
                switch (c) {
                    case '\b': sb.append("\\b"); break;
                    case '\f': sb.append("\\f"); break;
                    default: sb.append(String.format("\\u%04x", (int) c)); break;
                }
            } else {
                sb.append(c);
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Tries to find the last valid JSON structure in the content.
     * This is an aggressive fix that may lose some data.
     */
    private static String findLastValidJson(String json) {
        // Try to find the start of a JSON array or object
        int startIdx = -1;
        boolean inString = false;
        boolean escaped = false;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (escaped) {
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                escaped = true;
                continue;
            }
            
            if (c == '"') {
                inString = !inString;
                continue;
            }
            
            if (!inString && (c == '[' || c == '{')) {
                startIdx = i;
                break;
            }
        }
        
        if (startIdx == -1) {
            return null;
        }
        
        String fromStart = json.substring(startIdx);
        
        // Try to parse progressively shorter substrings
        char openChar = fromStart.charAt(0);
        char closeChar = openChar == '[' ? ']' : '}';
        
        int depth = 0;
        inString = false;
        escaped = false;
        int lastValidEnd = -1;
        
        for (int i = 0; i < fromStart.length(); i++) {
            char c = fromStart.charAt(i);
            
            if (escaped) {
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                escaped = true;
                continue;
            }
            
            if (c == '"') {
                inString = !inString;
                continue;
            }
            
            if (!inString) {
                if (c == openChar) depth++;
                else if (c == closeChar) {
                    depth--;
                    if (depth == 0) {
                        lastValidEnd = i + 1;
                    }
                }
            }
        }
        
        if (lastValidEnd > 0) {
            String candidate = fromStart.substring(0, lastValidEnd);
            try {
                JsonParser.parseString(candidate);
                return candidate;
            } catch (JsonParseException e) {
                // Try with bracket balancing
                String balanced = balanceBrackets(candidate);
                try {
                    JsonParser.parseString(balanced);
                    return balanced;
                } catch (JsonParseException e2) {
                    // Continue
                }
            }
        }
        
        return null;
    }
    
    /**
     * Gets a list of available backup files sorted by name (oldest first).
     */
    public static List<Path> getAvailableBackups() {
        List<Path> backups = new ArrayList<>();
        String backupDir = SaveUtil.getBackupLocation();
        Path backupPath = Paths.get(backupDir);
        
        if (!Files.exists(backupPath) || !Files.isDirectory(backupPath)) {
            return backups;
        }
        
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(backupPath, "backup-*.zip")) {
            for (Path entry : stream) {
                if (Files.isRegularFile(entry)) {
                    backups.add(entry);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading backup directory: " + e.getMessage());
        }
        
        // Sort by name (oldest first)
        backups.sort(Comparator.comparing(Path::getFileName));
        
        return backups;
    }
    
    /**
     * Restores the campaign data from a backup ZIP file.
     *
     * @param backupPath Path to the backup ZIP file
     * @return true if restoration was successful
     */
    public static boolean restoreFromBackup(Path backupPath) {
        String targetDir = SaveUtil.getSaveLocation();
        Path targetPath = Paths.get(targetDir);
        
        try {
            // Ensure target directory exists
            if (!Files.exists(targetPath)) {
                Files.createDirectories(targetPath);
            }
            
            // Extract ZIP to target directory
            try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(backupPath))) {
                ZipEntry entry;
                byte[] buffer = new byte[4096];
                
                while ((entry = zis.getNextEntry()) != null) {
                    Path entryPath = targetPath.resolve(entry.getName()).normalize();
                    
                    // Security check: prevent directory traversal
                    if (!entryPath.startsWith(targetPath)) {
                        System.err.println("Skipping suspicious zip entry: " + entry.getName());
                        zis.closeEntry();
                        continue;
                    }
                    
                    if (entry.isDirectory()) {
                        Files.createDirectories(entryPath);
                    } else {
                        // Ensure parent directory exists
                        Path parent = entryPath.getParent();
                        if (parent != null && !Files.exists(parent)) {
                            Files.createDirectories(parent);
                        }
                        
                        // Write file
                        try (FileOutputStream fos = new FileOutputStream(entryPath.toFile())) {
                            int len;
                            while ((len = zis.read(buffer)) > 0) {
                                fos.write(buffer, 0, len);
                            }
                        }
                    }
                    zis.closeEntry();
                }
            }
            
            System.out.println("Restored from backup: " + backupPath.getFileName());
            return true;
            
        } catch (IOException e) {
            System.err.println("Error restoring from backup: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Saves the corrupted JSON file to a recovery location.
     *
     * @param corruptedContent The corrupted JSON content
     * @param stage The parent stage for the file chooser dialog
     * @return true if the file was saved
     */
    public static boolean saveCorruptedFile(String corruptedContent, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Corrupted File");
        fileChooser.setInitialFileName("corrupted_data_" + LocalDateTime.now().format(RECOVERY_FORMAT) + ".json");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("JSON Files", "*.json"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return false;
        }
        
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(corruptedContent);
            System.out.println("Corrupted file saved to: " + file.getAbsolutePath());
            return true;
        } catch (IOException e) {
            System.err.println("Error saving corrupted file: " + e.getMessage());
            return false;
        }
    }
}
