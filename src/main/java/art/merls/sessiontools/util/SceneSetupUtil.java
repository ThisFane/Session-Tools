package art.merls.sessiontools.util;

import art.merls.sessiontools.storage.ResourceLocation;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class SceneSetupUtil {
    private static final String DEFAULT_TITLE = "Session Tools";
    
    public static void setAppIcon(Stage stage){
        var url = SceneSetupUtil.class.getResource(ResourceLocation.getAppIcon());
        if(url == null) return;
        stage.getIcons().add(new Image(url.toExternalForm()));
    }
    
    
    public static String getDefaultTitle(){
        return DEFAULT_TITLE;
    }
    
    

}
