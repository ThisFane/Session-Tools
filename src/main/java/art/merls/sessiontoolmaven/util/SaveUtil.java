package art.merls.sessiontoolmaven.util;

import org.apache.commons.lang3.SystemUtils;

public class SaveUtil {
    
    /**
     * Default location for data
     * */
    private static final String SAVE_LOCATION = SystemUtils.getUserHomePath() + "/" + SceneSetupUtil.getDefaultTitle() + "/campaign";
    private static final String SAVE_FILE_LOCATION = SystemUtils.getUserHomePath() + "/" + SceneSetupUtil.getDefaultTitle() + "/campaign/data.json";
    
    /**
     * Default location for backups
     * */
    private static final String BACKUP_LOCATION = SystemUtils.getUserHomePath() + "/" + SceneSetupUtil.getDefaultTitle() + "/backups";
    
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
     * @return the path to the save file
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
