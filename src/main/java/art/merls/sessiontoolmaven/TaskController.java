package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import art.merls.sessiontoolmaven.data.Note;
import art.merls.sessiontoolmaven.data.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class TaskController implements Initializable {
  
    
    @FXML
    private Button createNote;
    
    @FXML
    private TextField text;
    
    @FXML
    private ComboBox campaignSelection;
    
    @FXML
    private ComboBox sessionSelection;
    
    @FXML
    private ListView<String> listView;
    
    
    private static final String IDLE_BUTTON_COLOR = "-fx-background-color: #a63ca0;";
    private static final String ACTIVE_BUTTON_COLOR = "-fx-background-color: #cf8acb;";
    
    public void close(){
       System.exit(0);
    }
    
    
    public void createCampaign() throws Exception{
        var fxmlLoader = new FXMLLoader();
        URL url = getClass().getResource("createCampaignDialog.fxml");
        fxmlLoader.setLocation(url);
        
        Stage popup = new Stage();
        Parent root = fxmlLoader.load();
        var scene = new Scene(root);
        
        popup.setScene(scene);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Create Campaign");
        popup.showAndWait();
    }
    
    public void createSession(){
    
    }
    
    @FXML
    public void saveNote() {
        if (text.getText().isEmpty()) return;
        
        
        text.clear();
         /*
        String task = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + " \t \t" + text.getText();
        listView.getItems().add(task);
        text.clear();
        ?
          */
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        createNote.setOnMouseEntered(mouse -> createNote.setStyle(ACTIVE_BUTTON_COLOR));
        createNote.setOnMouseExited(mouse -> createNote.setStyle(IDLE_BUTTON_COLOR));
        
        
        campaignSelection.getItems().add(JsonHandler.readJson().get(0).getName().toString());
        int i = 0;
        for(var session : JsonHandler.readJson().get(0).getSessions()){
            i++;
            sessionSelection.getItems().add("Session "+ i + " - " + session.getDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        }
        
        for (var note : JsonHandler.readJson().get(0).getSessions().get(0).getNotes()) {
            listView.getItems().add(note.getTimeAsString() + " \t \t" +note.getContent());
        }
        
        campaignSelection.setValue(campaignSelection.getItems().get(0));
        sessionSelection.setValue(sessionSelection.getItems().get(0));
        
        
    }
    
}
