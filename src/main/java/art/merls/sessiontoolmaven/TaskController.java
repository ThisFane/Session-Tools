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
import javafx.util.StringConverter;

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
    private ComboBox<Campaign> campaignSelection;
    
    @FXML
    private ComboBox<Session> sessionSelection;
    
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

    
    @FXML
    public void onCampaignSelection(){
        sessionSelection.getItems().clear();
        Campaign selectedCampaign = campaignSelection.getSelectionModel().getSelectedItem();
        if (selectedCampaign == null) return;
        if (selectedCampaign.getSessions() == null) return;
        List<Session> sessions = selectedCampaign.getSessions();
        sessionSelection.getItems().addAll(sessions);
        
        sessionSelection.setConverter(new StringConverter<Session>() {
            @Override
            public String toString(Session session) {
                return "Session " + sessions.indexOf(session) + " - " + session.getDate().format(DateTimeFormatter.ofPattern("dd MMMM YYYY"));
            }
            
            @Override
            public Session fromString(String s) {
                return null;
            }
        });
        sessionSelection.getSelectionModel().selectLast();
    }
    
    public void onSessionSelection(){
        listView.getItems().clear();
        if(campaignSelection == null) return;
        if (sessionSelection.getSelectionModel().getSelectedItem() == null) return;
        var notes = sessionSelection.getSelectionModel().getSelectedItem().getNotes();
        for(Note note : notes) {
            listView.getItems().add(note.getContent());
        }
        
    }
    
    
    public void createSession(){
        if(campaignSelection == null) return;
        var session = new Session();
        var updatedCampaign = campaignSelection.getSelectionModel().getSelectedItem();
        updatedCampaign.addSession(session);
        JsonHandler.createJson(updatedCampaign);
        
        reloadData(updatedCampaign);
    }
    
    private void reloadData(Campaign campaign) {
        var campaignsIndex = campaignSelection.getItems().indexOf(campaign);
        var sessionIndex = campaignSelection.getItems().indexOf(campaign);
        campaignSelection.getItems().clear();
        campaignSelection.getItems().addAll(JsonHandler.readAllCampaigns());
        campaignSelection.getSelectionModel().select(campaignsIndex);
        sessionSelection.getSelectionModel().select(sessionIndex);
    }
    
    @FXML
    public void saveNote() {
        if (text.getText().isEmpty()) return;
        var updatedCampaign = campaignSelection.getSelectionModel().getSelectedItem();
        var oldSession = sessionSelection.getSelectionModel().getSelectedItem();
        var updatedSession = sessionSelection.getSelectionModel().getSelectedItem();
        updatedSession.addNote(text.getText());
        
        updatedCampaign.updateSession(oldSession,updatedSession);
        
        JsonHandler.createJson(updatedCampaign);
        reloadData(updatedCampaign);
        text.clear();
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        createNote.setOnMouseEntered(mouse -> createNote.setStyle(ACTIVE_BUTTON_COLOR));
        createNote.setOnMouseExited(mouse -> createNote.setStyle(IDLE_BUTTON_COLOR));
        
        campaignSelection.getItems().clear();
        campaignSelection.getItems().addAll(JsonHandler.readAllCampaigns());
        campaignSelection.getSelectionModel().selectFirst();
        if (sessionSelection == null) return;
        sessionSelection.getItems().addAll(campaignSelection.getSelectionModel().getSelectedItem().getSessions());
        sessionSelection.getSelectionModel().selectLast();
        for(var note : sessionSelection.getSelectionModel().getSelectedItem().getNotes()) {
            listView.getItems().addAll(note.getContent());
        }
        
        sessionSelection.setConverter(new StringConverter<Session>() {
            @Override
            public String toString(Session session) {
                return "Session " + sessionSelection.getItems().indexOf(session) + " - " + session.getDate().format(DateTimeFormatter.ofPattern("dd MMMM YYYY"));
            }
            
            @Override
            public Session fromString(String s) {
                return null;
            }
        });
        campaignSelection.setConverter(new StringConverter<Campaign>() {
            @Override
            public String toString(Campaign campaign) {
                return campaign.getName();
            }
            
            @Override
            public Campaign fromString(String s) {
                return null;
            }
        });
        
        
    }
    
}
