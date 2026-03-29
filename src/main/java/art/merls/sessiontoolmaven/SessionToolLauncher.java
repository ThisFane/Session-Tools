package art.merls.sessiontoolmaven;


import art.merls.sessiontoolmaven.util.ResourceLocation;
import art.merls.sessiontoolmaven.util.SaveUtil;
import art.merls.sessiontoolmaven.util.SceneSetupUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.apache.commons.lang3.SystemUtils;
import org.jetbrains.annotations.NotNull;
import java.net.URL;
import java.util.Arrays;


/**
 * This is the main Laucher class here the main window gets created
 */
public class SessionToolLauncher extends Application{
    
    public static void main(String[] args){
        SaveUtil.setInProjectSaveMode(Arrays.asList(args).contains("-dev"));
        launch(args);
    }
    
    @Override
    public void start(@NotNull Stage stage) throws Exception {
  
        
        var fxmlLoader = new FXMLLoader();
        URL url = getClass().getResource(ResourceLocation.getHomeFXML());
        fxmlLoader.setLocation(url);
        
        
        Parent root = fxmlLoader.load();
        var scene = new Scene(root);
        scene.setFill(new Color(0,0,0, 1));
        
        scene.getStylesheets().add(getClass().getResource(ResourceLocation.getStyleSheet()).toExternalForm());
        
        stage.setMinHeight(600);
        stage.setMinWidth(500);
        stage.setTitle(SceneSetupUtil.getDefaultTitle());
        
        if (!SystemUtils.IS_OS_LINUX) {
            stage.initStyle(StageStyle.EXTENDED);
        }
        
        SceneSetupUtil.setAppIcon(stage);
        
        
        stage.setScene(scene);
        stage.show();
        
  
        
    }
    
    
 
    
   
}
