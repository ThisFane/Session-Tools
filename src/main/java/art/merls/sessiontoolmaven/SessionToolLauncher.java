package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import art.merls.sessiontoolmaven.data.Session;
import javafx.application.Application;
import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SessionToolLauncher extends Application{
    
    
    public static void main(String[] args){
        launch(args);
    }
    
    @Override
    public void start(@NotNull Stage stage) throws Exception {
       
        var fxmlLoader = new FXMLLoader();
        URL url = getClass().getResource("home.fxml");
        fxmlLoader.setLocation(url);
        
        
        Parent root = fxmlLoader.load();
        var scene = new Scene(root);
        scene.setFill(new Color(0,0,0, 1));
        
        scene.getStylesheets().add(getClass().getResource("flat.css").toExternalForm());
        
        stage.setMinHeight(450);
        stage.setMinWidth(500);
        stage.setTitle("SessionTool");
        stage.initStyle(StageStyle.EXTENDED);
        
        SceneSetupUtil.setAppIcon(stage);
        
        
        stage.setScene(scene);
        stage.show();
        
  
        
    }
    
    
 
    
   
}
