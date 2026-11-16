package art.merls.sessiontoolmaven.util;

public class ResourceLocation {
    //Media
    private static final String APP_ICON = "/art/merls/sessiontoolmaven/icon.png";
    
    //CSS
    private static final String STYLE_SHEET = "flat.css";
    
    //FXML
    private static final String HOME_FXML = "home.fxml";
    private static final String CAMPAIGN_DIALOG_FXML = "createCampaignDialog.fxml";
    private static final String CAMPAIGN_EDIT_DIALOG_FXML = "editCampaignDialog.fxml";
    private static final String SETTINGS_DIALOG_FXML = "settings.fxml";
    
    public static String getAppIcon(){
        return APP_ICON;
    }
    
    public static String getStyleSheet(){
        return STYLE_SHEET;
    }
    
    public static String getHomeFXML(){
        return HOME_FXML;
    }
    
    public static String getCampaignDialogFXML() {
        return CAMPAIGN_DIALOG_FXML;
    }
    
    public static String getEditCampaignDialogFXML() {
        return CAMPAIGN_EDIT_DIALOG_FXML;
    }
    
    public static String getSettingsDialog() {
        return SETTINGS_DIALOG_FXML;
    }
    
}
