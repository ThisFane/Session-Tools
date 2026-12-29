package art.merls.sessiontools.storage;

import art.merls.sessiontools.SessionToolsController;
import art.merls.sessiontools.data.Campaign;
import art.merls.sessiontools.util.BackupManager;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StorageManager {
    private static boolean autoBackupEnabled = true;
    private static int maxBackups = 10;
    
    public static int getMaxBackups() {
        return maxBackups;
    }
    
    public static void setMaxBackups(int maxBackups) {
        StorageManager.maxBackups = maxBackups;
    }
    
    public static boolean isAutoBackupEnabled() {
        return autoBackupEnabled;
    }
    
    public static void setAutoBackupEnabled(boolean autoBackupEnabled) {
        StorageManager.autoBackupEnabled = autoBackupEnabled;
    }
    
    public static void save(ComboBox<Campaign> campaignComboBox) {
        // Create the campaigns directory if it doesn't exist
        SaveUtil.getCampaignsDirPath();
        
        var gson = new GsonBuilder()
                           .registerTypeAdapter(
                                   LocalDateTime.class, (JsonSerializer<LocalDateTime>)
                                                                (src, typeOfSrc, context) -> new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                           .setPrettyPrinting()
                           .create();
        
        var campaigns = campaignComboBox.getItems();
        
        // Write each campaign to its own file
        for (Campaign campaign : campaigns) {
            try (var writer = new FileWriter(SaveUtil.getCampaignFile(campaign))) {
                gson.toJson(campaign, writer);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        // Write the index file with all campaign names
        try (var writer = new FileWriter(SaveUtil.getCampaignIndexFile())) {
            List<String> campaignNames = new ArrayList<>();
            for (Campaign campaign : campaigns) {
                campaignNames.add(campaign.getName());
            }
            gson.toJson(campaignNames, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        // Auto backup if enabled
        if (autoBackupEnabled) {
            BackupManager.backupIfDue();
            BackupManager.cleanupOldBackups(maxBackups);
        }
    }
    
    
    public static void load(ComboBox<Campaign> campaignComboBox, VBox mainBox) {
        var gson = new GsonBuilder()
                           .registerTypeAdapter(
                                   LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                                                                                                  LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                           .create();
        
        // Check for new format first (campaigns.json index file)
        var indexFilePath = Paths.get(SaveUtil.getCampaignIndexFile());
        var oldDataFilePath = Paths.get(SaveUtil.getSaveFileLocation());
        
        // If new format exists, load from per-campaign files
        if (Files.exists(indexFilePath)) {
            loadFromNewFormat(gson, campaignComboBox);
            return;
        }
        
        // If old format exists, migrate to new format
        if (Files.exists(oldDataFilePath)) {
            migrateFromOldFormat(gson, campaignComboBox, mainBox);
            return;
        }
        
        // No save file found
        loadBackupSettings();
    }
    
    
    public static void deleteCampaign(SessionToolsController sessionToolsController, Campaign selectedCampaign, ComboBox<Campaign> campaignComboBox) {
        if (selectedCampaign == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Campaign Selected");
            alert.setHeaderText("Please select a campaign first.");
            alert.setContentText("No campaign is currently selected to delete.");
            alert.getDialogPane().getStylesheets().add(SessionToolsController.class.getResource(ResourceLocation.getStyleSheet()).toExternalForm());
            alert.showAndWait();
            return;
        }
        
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Campaign");
        confirmAlert.setHeaderText("Are you sure you want to delete \"" + selectedCampaign.getName() + "\"?");
        confirmAlert.setContentText("This will permanently delete the campaign \"" + selectedCampaign.getName() + "\" and all of its sessions and notes. This action cannot be undone.");
        confirmAlert.getDialogPane().getStylesheets().add(SessionToolsController.class.getResource(ResourceLocation.getStyleSheet()).toExternalForm());
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Delete the campaign's individual file
                try {
                    Path campaignFile = Paths.get(SaveUtil.getCampaignFile(selectedCampaign));
                    if (Files.exists(campaignFile)) {
                        Files.delete(campaignFile);
                    }
                } catch (IOException e) {
                    System.err.println("Warning: Could not delete campaign file: " + e.getMessage());
                }
                
                campaignComboBox.getItems().remove(selectedCampaign);
                sessionToolsController.clearSessionSelection();
                if (!campaignComboBox.getItems().isEmpty()) {
                    campaignComboBox.getSelectionModel().selectFirst();
                }
                sessionToolsController.reloadData();
            }
        });
    }
    
    /**
     * Loads campaigns from the new per-campaign file format.
     */
    private static void loadFromNewFormat(Gson gson, ComboBox<Campaign> campaignComboBox) {
        try {
            // Read the index file to get campaign names
            String indexContent = Files.readString(Paths.get(SaveUtil.getCampaignIndexFile()));
            Type listType = new TypeToken<ArrayList<String>>() {}.getType();
            List<String> campaignNames = gson.fromJson(indexContent, listType);
            
            if (campaignNames == null || campaignNames.isEmpty()) {
                loadBackupSettings();
                return;
            }
            
            List<Campaign> campaigns = new ArrayList<>();
            for (String name : campaignNames) {
                // Find the campaign file by scanning the campaigns directory
                Campaign campaign = loadCampaignByName(gson, name);
                if (campaign != null) {
                    campaigns.add(campaign);
                }
            }
            
            if (!campaigns.isEmpty()) {
                campaignComboBox.getItems().setAll(campaigns);
            }
        } catch (IOException e) {
            loadBackupSettings();
            return;
        }
        
        loadBackupSettings();
    }
    
    private static void loadBackupSettings() {
        var settingsPath = Paths.get(SaveUtil.getSaveLocation(), "settings.json");
        if (!Files.exists(settingsPath)) {
            return;
        }
        
        try (var reader = Files.newBufferedReader(settingsPath)) {
            var gson = new GsonBuilder().create();
            com.google.gson.JsonObject json = com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
            
            if (json.has("autoBackupEnabled")) {
                autoBackupEnabled = json.get("autoBackupEnabled").getAsBoolean();
            }
            if (json.has("maxBackups")) {
                maxBackups = json.get("maxBackups").getAsInt();
            }
            if (json.has("lastBackupTime")) {
                String timeStr = json.get("lastBackupTime").getAsString();
                try {
                    BackupManager.setLastBackupTime(Instant.parse(timeStr));
                } catch (Exception e) {
                    // Ignore parse errors
                }
            }
            
            System.out.println("Backup settings loaded: autoBackup=" + autoBackupEnabled + ", maxBackups=" + maxBackups);
        } catch (IOException e) {
            System.err.println("Error loading backup settings: " + e.getMessage());
        }
    }
    
    /**
     * Migrates from the old data.json format to the new per-campaign file format.
     */
    private static void migrateFromOldFormat(Gson gson, ComboBox<Campaign> campaignComboBox, VBox mainBox) {
        
        try {
            String fileContent = Files.readString(Paths.get(SaveUtil.getSaveFileLocation()));
            
            try {
                Type listType = new TypeToken<ArrayList<Campaign>>() {}.getType();
                List<Campaign> campaigns = gson.fromJson(fileContent, listType);
                
                if (campaigns == null) {
                    System.err.println("Migration failed: null campaigns in data.json");
                    loadBackupSettings();
                    return;
                }
                
                // Create campaigns directory
                SaveUtil.getCampaignsDirPath();
                
                // Write each campaign to its own file
                for (Campaign campaign : campaigns) {
                    try (var writer = new FileWriter(SaveUtil.getCampaignFile(campaign))) {
                        gson.toJson(campaign, writer);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                
                // Write the index file
                try (var writer = new FileWriter(SaveUtil.getCampaignIndexFile())) {
                    List<String> campaignNames = new ArrayList<>();
                    for (Campaign campaign : campaigns) {
                        campaignNames.add(campaign.getName());
                    }
                    gson.toJson(campaignNames, writer);
                }
                
                // Delete the old data.json file
                Files.delete(Paths.get(SaveUtil.getSaveFileLocation()));
                
                // Load the campaigns
                campaignComboBox.getItems().setAll(campaigns);
                loadBackupSettings();
                
            } catch (Exception e) {
                System.err.println("JSON parsing error during migration: " + e.getMessage());
                
                // Try to auto-fix the JSON - fileContent is already available from outer scope
                
                String fixedContent = JsonRecoveryUtil.tryFixJson(fileContent);
                if (fixedContent != null) {
                    System.out.println("Attempting to migrate auto-fixed JSON...");
                    try {
                        Type listType = new TypeToken<ArrayList<Campaign>>() {}.getType();
                        List<Campaign> campaigns = gson.fromJson(fixedContent, listType);
                        
                        if (campaigns != null) {
                            SaveUtil.getCampaignsDirPath();
                            
                            for (Campaign campaign : campaigns) {
                                try (var writer = new FileWriter(SaveUtil.getCampaignFile(campaign))) {
                                    gson.toJson(campaign, writer);
                                } catch (IOException ioEx) {
                                    ioEx.printStackTrace();
                                }
                            }
                            
                            try (var writer = new FileWriter(SaveUtil.getCampaignIndexFile())) {
                                List<String> campaignNames = new ArrayList<>();
                                for (Campaign campaign : campaigns) {
                                    campaignNames.add(campaign.getName());
                                }
                                gson.toJson(campaignNames, writer);
                            }
                            
                            Files.delete(Paths.get(SaveUtil.getSaveFileLocation()));
                            
                            campaignComboBox.getItems().setAll(campaigns);
                            loadBackupSettings();
                            return;
                        }
                    } catch (Exception fixEx) {
                        System.err.println("Auto-fixed JSON still failed during migration: " + fixEx.getMessage());
                    }
                }
                
                System.err.println("Migration failed. Showing recovery dialog.");
                handleJsonRecovery(campaignComboBox,fileContent, mainBox);
                return;
            }
        } catch (IOException e) {
            System.err.println("Error reading data file for migration: " + e.getMessage());
            loadBackupSettings();
        }
    }
    
    /**
     * Loads a campaign by name, finding the correct file in the campaigns directory.
     */
    private static Campaign loadCampaignByName(Gson gson, String name) {
        try {
            Path campaignsDir = Paths.get(SaveUtil.getCampaignsDir());
            if (!Files.exists(campaignsDir)) {
                return null;
            }
            
            String sanitized = SaveUtil.sanitizeFileName(name);
            Path campaignFile = campaignsDir.resolve(sanitized + ".json");
            
            if (!Files.exists(campaignFile)) {
                // Try to find by scanning directory
                try (var stream = Files.list(campaignsDir)) {
                    Campaign found = stream
                                             .filter(p -> p.toString().endsWith(".json"))
                                             .map(p -> {
                                                 try {
                                                     String content = Files.readString(p);
                                                     return gson.fromJson(content, Campaign.class);
                                                 } catch (Exception e) {
                                                     return null;
                                                 }
                                             })
                                             .filter(c -> c != null && name.equals(c.getName()))
                                             .findFirst()
                                             .orElse(null);
                    return found;
                }
            }
            
            String content = Files.readString(campaignFile);
            return gson.fromJson(content, Campaign.class);
        } catch (IOException e) {
            return null;
        }
    }
    
    /**
     * Safely gets the current stage, creating a new invisible stage if the scene is not yet attached.
     * This is needed during initialization when mainBox.getScene() returns null.
     */
    private static Stage getRecoveryStage(VBox mainBox) {
        Scene scene = mainBox.getScene();
        if (scene != null && scene.getWindow() != null) {
            return (Stage) scene.getWindow();
        }
        // Scene not attached yet (e.g., during FXML initialization) - create a temporary stage
        return new Stage(javafx.stage.StageStyle.UTILITY);
    }
    
    private static void handleJsonRecovery(ComboBox<Campaign> campaignComboBox, String corruptedContent, VBox mainBox) {
        // Get available backups
        List<java.nio.file.Path> backups = JsonRecoveryUtil.getAvailableBackups();
        
        // Build the recovery alert
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Data File Corrupted");
        alert.setHeaderText("The data file could not be loaded.");
        
        StringBuilder content = new StringBuilder();
        content.append("The JSON data file appears to be corrupted and could not be automatically repaired.\n\n");
        
        if (backups.isEmpty()) {
            content.append("No backups are available for restoration.\n\n");
            content.append("You can save the corrupted file for manual inspection, then close the application.");
            alert.setContentText(content.toString());
            
            // Add buttons: Save corrupted file, Close
            ButtonType saveCorruptedBtn = new ButtonType("Save Corrupted File", ButtonBar.ButtonData.CANCEL_CLOSE);
            ButtonType closeBtn = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(saveCorruptedBtn, closeBtn);
            
            alert.showAndWait().ifPresent(response -> {
                if (response == saveCorruptedBtn) {
                    Stage stage = getRecoveryStage(mainBox);
                    JsonRecoveryUtil.saveCorruptedFile(corruptedContent, stage);
                }
            });
        } else {
            content.append("Backups are available. You can restore from a backup or save the corrupted file.\n\n");
            content.append("Available backups (newest first):\n");
            
            // List backups in reverse order (newest first)
            for (int i = backups.size() - 1; i >= 0; i--) {
                content.append("  ").append(backups.get(i).getFileName().toString()).append("\n");
            }
            content.append("\nChoose an action:");
            alert.setContentText(content.toString());
            
            // Create button types for each backup
            List<ButtonType> buttonTypes = new ArrayList<>();
            
            // Map from button text to backup path
            Map<ButtonType, Path> backupButtons = new HashMap<>();
            
            // Add restore buttons for each back up (newest first, limit to 5 most recent)
            int maxShow = Math.min(5, backups.size());
            for (int i = backups.size() - 1; i >= backups.size() - maxShow; i--) {
                String btnText = "Restore " + backups.get(i).getFileName().toString();
                ButtonType btn = new ButtonType(btnText, ButtonBar.ButtonData.OTHER);
                backupButtons.put(btn, backups.get(i));
                buttonTypes.add(btn);
            }
            
            ButtonType saveCorruptedBtn = new ButtonType("Save Corrupted File", ButtonBar.ButtonData.CANCEL_CLOSE);
            buttonTypes.add(saveCorruptedBtn);
            
            ButtonType closeBtn = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
            buttonTypes.add(closeBtn);
            
            alert.getButtonTypes().setAll(buttonTypes);
            
            alert.showAndWait().ifPresent(response -> {
                if (backupButtons.containsKey(response)) {
                    // Restore from selected backup
                    java.nio.file.Path selectedBackup = backupButtons.get(response);
                    
                    // Ask if user wants to save corrupted file first
                    Alert saveAlert = new Alert(Alert.AlertType.CONFIRMATION);
                    saveAlert.setTitle("Save Corrupted File?");
                    saveAlert.setHeaderText("Would you like to save the corrupted file before restoring?");
                    saveAlert.setContentText("This allows you to manually inspect and recover any lost data.");
                    
                    saveAlert.showAndWait().ifPresent(saveResponse -> {
                        if (saveResponse == ButtonType.OK) {
                            Stage stage = getRecoveryStage(mainBox);
                            JsonRecoveryUtil.saveCorruptedFile(corruptedContent, stage);
                        }
                        
                        // Restore from backup
                        boolean success = JsonRecoveryUtil.restoreFromBackup(selectedBackup);
                        if (success) {
                            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                            successAlert.setTitle("Restore Successful");
                            successAlert.setHeaderText("Data restored from backup.");
                            successAlert.setContentText("Reloading data from the restored file...");
                            successAlert.showAndWait();
                            
                            // Reload the data
                            load(campaignComboBox, mainBox);
                        } else {
                            Alert failAlert = new Alert(Alert.AlertType.ERROR);
                            failAlert.setTitle("Restore Failed");
                            failAlert.setHeaderText("Failed to restore from backup.");
                            failAlert.setContentText("The backup file may also be corrupted. Please try another backup or save the corrupted file for manual inspection.");
                            failAlert.showAndWait();
                        }
                    });
                } else if (response == saveCorruptedBtn) {
                    Stage stage = getRecoveryStage(mainBox);
                    JsonRecoveryUtil.saveCorruptedFile(corruptedContent, stage);
                }
            });
        }
        
        // Load backup settings even if data load failed
        loadBackupSettings();
    }
    
    
    public static void saveBackupSettings() {
        var settingsPath = Paths.get(SaveUtil.getSaveLocation(), "settings.json");
        try (var writer = new FileWriter(settingsPath.toFile())) {
            var gson = new GsonBuilder().setPrettyPrinting().create();
            com.google.gson.JsonObject json = new com.google.gson.JsonObject();
            json.addProperty("autoBackupEnabled", autoBackupEnabled);
            json.addProperty("maxBackups", maxBackups);
            if (BackupManager.getLastBackupTime() != null) {
                json.addProperty("lastBackupTime", BackupManager.getLastBackupTime().toString());
            }
            gson.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("Error saving backup settings: " + e.getMessage());
        }
    }
    
    
}
