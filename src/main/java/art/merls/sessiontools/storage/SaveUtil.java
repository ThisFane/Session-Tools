package art.merls.sessiontools.storage;

import art.merls.sessiontools.data.Campaign;
import org.apache.commons.lang3.SystemUtils;

import java.nio.file.Paths;

//TODO: add custom save location with SAVE_FILE_LOCATION_USER
public class SaveUtil {
    
    /**
     * Default location for data
     * */
    private static final String PRODUCTION_DATA_DIRECTORY = SystemUtils.getUserHomePath() + "/Session Tool";
    private static final String SAVE_LOCATION = PRODUCTION_DATA_DIRECTORY + "/campaign";
    private static final String SAVE_FILE_LOCATION = SAVE_LOCATION + "/data.json";
    
    /**
     * Default location for backups
     * */
    private static final String BACKUP_LOCATION = PRODUCTION_DATA_DIRECTORY + "/backups";
    
    /**
     * Default location for data for development inside an IDE.
     * */
    private static final String SAVE_LOCATION_DEV = "campaign";
    private static final String SAVE_FILE_LOCATION_DEV = "campaign/data.json";
    
    /**
     * Default location for backups for development inside an IDE.
     * */
    private static final String BACKUP_LOCATION_DEV = "backups";
    
    /**
     * Custom location that can be changed by the user.
     * Todo Add code that lets user change this.
     * */
    private static final String SAVE_LOCATION_USER = null;
    private static final String SAVE_FILE_LOCATION_USER = null;
    
    /**
     * Sanitizes a campaign name for use as a file name by replacing invalid file characters with underscores.
     * @param name the campaign name to sanitize
     * @return a sanitized file name safe for use in file systems
     */
    public static String sanitizeFileName(String name) {
        if (name == null) return "unnamed";
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
    
    /**
     * Returns the directory for individual campaign files.
     * @return the path to the campaigns subdirectory
     */
    public static String getCampaignsDir() {
        return getSaveLocation() + "/campaigns";
    }
    
    /**
     * Returns the index file listing all campaign names.
     * @return the path to the campaigns.json index file
     */
    public static String getCampaignIndexFile() {
        return getSaveLocation() + "/campaigns.json";
    }
    
    /**
     * Returns the file path for an individual campaign.
     * @param campaign the campaign object
     * @return the path to the campaign's individual JSON file
     */
    public static String getCampaignFile(Campaign campaign) {
        String name = campaign.getName();
        if (name == null || name.isEmpty()) {
            name = "unnamed";
        }
        return getCampaignsDir() + "/" + sanitizeFileName(name) + ".json";
    }
    
    private static boolean isInDevelopmentEnvironment;
    
    /**
     * Selects the right path and returns it.
     * @return the directory of the save
     */
    public static String getSaveLocation() {
        if (SAVE_LOCATION_USER != null){
            return SAVE_LOCATION_USER;
        }
        
        if (isInDevelopmentEnvironment) {
            return SAVE_LOCATION_DEV;
        }
        return SAVE_LOCATION;
    }
    
    /**
     * Selects the right path and returns it.
     * @return the path to the save file (kept for backward compatibility during migration)
     */
    public static String getSaveFileLocation() {
        if (SAVE_FILE_LOCATION_USER != null){
            return SAVE_FILE_LOCATION_USER;
        }
        
        if (isInDevelopmentEnvironment) {
            return SAVE_FILE_LOCATION_DEV;
        }
        return SAVE_FILE_LOCATION;
    }
    
    /**
     * Returns the campaigns directory path, creating it if it doesn't exist.
     * @return the path to the campaigns subdirectory
     */
    public static java.nio.file.Path getCampaignsDirPath() {
        java.nio.file.Path path = Paths.get(getCampaignsDir());
        try {
            if (!java.nio.file.Files.exists(path)) {
                java.nio.file.Files.createDirectories(path);
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        return path;
    }
    
    
    /**
     * Selects the right path and returns it.
     * @return the backup directory path
     */
    public static String getBackupLocation() {
        if (isInDevelopmentEnvironment) {
            return BACKUP_LOCATION_DEV;
        }
        return BACKUP_LOCATION;
    }
    
    /**
     * This mode affects the default
     * save location for project files.
     *
     * @param bool a boolean indicating the environment mode;
     */
    public static void setInProjectSaveMode(boolean bool){
        isInDevelopmentEnvironment = bool;
    }
    
}
