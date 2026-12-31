package art.merls.sessiontools.storage;

import art.merls.sessiontools.data.Campaign;
import art.merls.sessiontools.util.BackupManager;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import org.jetbrains.annotations.NotNull;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class StorageManager {
    private static boolean autoBackupEnabled = true;
    private static int maxBackups = 10;
    private static final Gson GSON = new GsonBuilder().registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter()).setPrettyPrinting().create();
    
    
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
    
    
    // ============================================================================================
    //                      SAVE
    // ============================================================================================
    
    public static void save(List<Campaign> campaigns) {
       
        prepareDirectory();
        
        var campaignNames = new ArrayList<String>();
                
        saveCampaigns(campaigns, campaignNames);
        
        saveIndex(campaignNames);
        
        backup();
    }
    
    private static void prepareDirectory() {
        SaveUtil.getCampaignsDirPath();
    }
    
    private static void saveCampaigns(@NotNull List<Campaign> campaigns, List<String> campaignNames) {
        for (Campaign campaign : campaigns) {
            campaignNames.add(campaign.getName());
            
            var target = Path.of(SaveUtil.getCampaignFile(campaign));
            var temp = Path.of(target + ".new");
            
            try {
                try (var writer = Files.newBufferedWriter(temp)) {
                    GSON.toJson(campaign, writer);
                }
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException | JsonIOException e) {
                e.printStackTrace();
            }
        }
    }
    
    private static void saveIndex(List<String> campaignNames) {
        var target = Path.of(SaveUtil.getCampaignIndexFile());
        var temp = Path.of(target + ".new");
        
        try {
            try (var writer = Files.newBufferedWriter(temp)) {
                GSON.toJson(campaignNames, writer);
            }
            Files.move(temp, target,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | JsonIOException e) {
            e.printStackTrace();
        }
    }
    
    private static void backup() {
        if (autoBackupEnabled) {
            BackupManager.backupIfDue();
            BackupManager.cleanupOldBackups(maxBackups);
        }
    }
    
    // ============================================================================================
    //                      Load
    // ============================================================================================
    
    public static List<Campaign> load() {
        var indexFilePath = Paths.get(SaveUtil.getCampaignIndexFile());
        
        var campaigns = new ArrayList<Campaign>();
        
        if (Files.exists(indexFilePath)) {
            loadCampaignsFromIndex(campaigns);
        }
        
        loadBackupSettings();
        return campaigns;
    }
    
    
    private static void loadCampaignsFromIndex(List<Campaign> campaigns) {
        Path indexFile = Paths.get(SaveUtil.getCampaignIndexFile());
        
        try {
            String indexContent = Files.readString(indexFile);
            Type listType = new TypeToken<ArrayList<String>>() {}.getType();
            
            List<String> campaignNames;
            
            try {
                campaignNames = GSON.fromJson(indexContent, listType);
            } catch (JsonParseException e) {
                throw new CorruptedSaveException(indexFile, indexContent, e);
            }
            
            if (campaignNames == null) {
                return;
            }
            
            for (String name : campaignNames) {
                Campaign campaign = loadCampaignByName(name);
                if (campaign != null) {
                    campaigns.add(campaign);
                }
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void loadBackupSettings() {
        var settingsPath = Paths.get(SaveUtil.getSaveLocation(), "settings.json");
        if (!Files.exists(settingsPath)) {
            return;
        }
        
        try (var reader = Files.newBufferedReader(settingsPath)) {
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
                    IO.println(e);
                }
            }
            
            System.out.println("Backup settings loaded: autoBackup=" + autoBackupEnabled + ", maxBackups=" + maxBackups);
        } catch (IOException e) {
            System.err.println("Error loading backup settings: " + e.getMessage());
        }
    }
    
    
    private static Campaign loadCampaignByName(String name) {
        Path campaignFile = Paths.get(SaveUtil.getCampaignsDir()).resolve(SaveUtil.sanitizeFileName(name) + ".json");
        
        String content;
        
        try {
            content = Files.readString(campaignFile);
        } catch (IOException e) {
            return null;
        }
        
        try {
            return GSON.fromJson(content, Campaign.class);
        } catch (JsonParseException e) {
            throw new CorruptedSaveException(campaignFile, content, e);
        }
    }
    
    // ============================================================================================
    //                      deleteCampaign
    // ============================================================================================
    
    
    public static void deleteCampaign(Campaign campaign) {
        
        try {
            Path campaignFile = Paths.get(SaveUtil.getCampaignFile(campaign));
            if (Files.exists(campaignFile)) {
                Files.delete(campaignFile);
            }
            deleteCampaignIndex(campaign);
        } catch (IOException e) {
            System.err.println("Warning: Could not delete campaign file: " + e.getMessage());
        }
        
    }
    
    
    private static void deleteCampaignIndex(Campaign campaign) {
        try {
            Path indexFile = Paths.get(SaveUtil.getCampaignIndexFile());
            String indexContent = Files.readString(indexFile);
            
            Type listType = new TypeToken<ArrayList<String>>() {}.getType();
            List<String> campaignNames = GSON.fromJson(indexContent, listType);
            
            if (campaignNames != null) {
                campaignNames.remove(campaign.getName());
                
                Files.writeString(indexFile, GSON.toJson(campaignNames));
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not update campaign index: " + e.getMessage());
        }
    }
    
    
    
    // ============================================================================================
    //                      Recovery and Backup
    // ============================================================================================
    
    
    
    
    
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
    
    // ============================================================================================
    //                      LocalDateTimeAdapter
    // ============================================================================================
    
    
    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        
        @Override
        public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }
        
        @Override
        public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            return LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME
            );
        }
    }
    
}
