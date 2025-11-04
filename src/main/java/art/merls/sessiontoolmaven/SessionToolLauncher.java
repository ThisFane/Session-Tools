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

import java.net.URL;
import java.util.ArrayList;

public class SessionToolLauncher extends Application{
    private Button button;
    private CheckBox box;
    private TextField text;
    
    public static void main(String[] args){
        //TODO add a test for saving with temp values to test it
        //save in json; org.json
        
        var campaign = new Campaign("Test Campaign");
        var cagn = new Campaign("Teign");
        
        var session = new Session();
        
        
        campaign.addSession(session);
        campaign.addCampaignTag("Test Tag");
        campaign.addCampaignTag("gay");
        
        session.setTeamPool((byte) 2);
        session.addNote("Test Note und so hallo viel text blablabla");
        session.addNote("Test Na");
        
        var json = campaign.toJson();
        
        System.out.println(json.toString(4));
        
        var campaigns = new ArrayList<Campaign>();
        campaigns.add(campaign);
        campaigns.add(cagn);
        
        var success = JsonHandler.createJson(campaigns);
        
        var readCampaign = JsonHandler.readJson();
        System.out.println(readCampaign.get(0).toJson().toString(4));
        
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
