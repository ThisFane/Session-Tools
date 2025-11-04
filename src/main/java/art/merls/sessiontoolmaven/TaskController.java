package art.merls.sessiontoolmaven;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class TaskController implements Initializable {
    
    @FXML
    private Button createNote;
    
    @FXML
    private TextField text;
    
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
        String task = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + " \t \t" + text.getText();
        listView.getItems().add(task);
        text.clear();
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        createNote.setOnMouseEntered(mouse -> createNote.setStyle(ACTIVE_BUTTON_COLOR));
        createNote.setOnMouseExited(mouse -> createNote.setStyle(IDLE_BUTTON_COLOR));
        
    }
    
}
