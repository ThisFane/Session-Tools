package art.merls.sessiontoolmaven;

import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class SceneSetupUtil {
    private static final String DEFAULT_TITLE = "Session Tool";
    
    public static void setAppIcon(Stage stage){
        var url = SceneSetupUtil.class.getResource("/art/merls/sessiontoolmaven/icon.png");
        if(url == null) return;
        stage.getIcons().add(new Image(url.toExternalForm()));
    }
    
    
    public static String getDefaultTitle(){
        return DEFAULT_TITLE;
    }
    
    

}
