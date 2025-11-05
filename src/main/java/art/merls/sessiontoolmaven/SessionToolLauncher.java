package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import art.merls.sessiontoolmaven.data.Session;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class SessionToolLauncher extends Application{
    private Button button;
    private CheckBox box;
    private TextField text;
    
    public static void main(String[] args){
        //TODO add a test for saving with temp values to test it
        //save in json; org.json
        
        var campaign = new Campaign("Test Campaign");
        var campaign2 = new Campaign("Test Campaign2");
        
        var session = new Session();
        var session2 = new Session(LocalDateTime.now().minusDays(10));
        
       
        
        campaign.addSession(session);
        campaign.addSession(session2);
        campaign.addCampaignTag("Test Tag");
        campaign.addCampaignTag("gay");
        campaign2.addCampaignTag("Test Tag");
        campaign2.addCampaignTag("gay");
        
        session.setTeamPool((byte) 2);
        session.addNote("Test Note und so hallo viel text blablabla");
        session.addNote("Test Na");
        
        var json = campaign.toJson();
        var json2 = campaign2.toJson();
        
        //System.out.println(json.toString(4));
        
        
        var success = JsonHandler.createJson(campaign);
        var success2 = JsonHandler.createJson(campaign2);
        
        //var readCampaign = JsonHandler.readJson("Test Campaign");
        //System.out.println(readCampaign.toJson().toString(4));
        
        try {
            var namesList = JsonHandler.getCampaignNames();
            for (var name : namesList) {
                System.out.println(name);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        launch(args);
        
        
    }
    
    @Override
    public void start(@NotNull Stage stage) throws Exception {
       
        var fxmlLoader = new FXMLLoader();
        URL url = getClass().getResource("home.fxml");
        fxmlLoader.setLocation(url);
        
        
        Parent root = fxmlLoader.load();
        var scene = new Scene(root);
        
        stage.setScene(scene);
        stage.show();
        
        /* stage.setTitle("Session Tool");
        
        button = new Button("Close Me!");
        box = new CheckBox("I am a checkbox");
        text = new TextField("I am a text field");
        
        
        var layout = new StackPane();
        
        //layout.getChildren().add(button);
        //layout.getChildren().add(box);
        layout.getChildren().add(text);
        
        
        var scene = new Scene(layout, 300, 250);
        
        stage.setScene(scene);
        
        stage.show();*/
        
    }
    
   
}
