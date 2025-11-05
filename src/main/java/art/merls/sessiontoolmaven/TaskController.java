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
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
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
    
    
    public void createCampaign() throws IOException {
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
        clearSessionSelection();
        Campaign selectedCampaign = getSelectedCampaign();
        if (selectedCampaign == null) return;
        if (getSessions(selectedCampaign) == null) return;
        List<Session> sessions = getSessions(selectedCampaign);
        addSessionsToSessionSelection(sessions);
        
        sessionSelection.setConverter(new StringConverter<>() {
            @Override
            public String toString(Session session) {
                return "Session " + sessions.indexOf(session) + " - " + session.getDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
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
        if (getSelectedSession() == null) return;
        loadNotes();
        
    }
    
    private void loadNotes() {
        var notes = getSelectedSession().getNotes();
        for(Note note : notes) {
            listView.getItems().addAll(note.getTimeAsString() + " - " + note.getContent());
        }
    }
    
    
    public void createSession(){
        if(campaignSelection == null) return;
        var session = new Session();
        var updatedCampaign = getSelectedCampaign();
        updatedCampaign.addSession(session);
        savaData();
    }
    
    private void reloadData() {
        var campaignsIndex = campaignSelection.getSelectionModel().getSelectedIndex();
        var sessionIndex = sessionSelection.getSelectionModel().getSelectedIndex();
        clearCampaignSelection();
        campaignSelection.getItems().addAll(JsonHandler.readAllCampaigns());
        campaignSelection.getSelectionModel().select(campaignsIndex);
        sessionSelection.getSelectionModel().select(sessionIndex);
    }
    
    @FXML
    public void saveNote() {
        if (text.getText().isEmpty()) return;
        var updatedSession = getSelectedSession();
        updatedSession.addNote(text.getText());
        
        savaData();
        
        text.clear();
    }
    
    private void savaData() {
        var updatedCampaign = getSelectedCampaign();
        JsonHandler.createJson(updatedCampaign);
        reloadData();
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        createNote.setOnMouseEntered(_ -> createNote.setStyle(ACTIVE_BUTTON_COLOR));
        createNote.setOnMouseExited(_ -> createNote.setStyle(IDLE_BUTTON_COLOR));
        
        clearCampaignSelection();
        campaignSelection.getItems().addAll(JsonHandler.readAllCampaigns());
        campaignSelection.getSelectionModel().selectFirst();
        if (sessionSelection == null) return;
        addSessionsToSessionSelection(getSessions(getSelectedCampaign()));
        sessionSelection.getSelectionModel().selectLast();
       
        sessionSelection.setVisibleRowCount(20);
        
        loadNotes();
        
        
        
        sessionSelection.setConverter(new StringConverter<>() {
            @Override
            public String toString(Session session) {
                return "Session " + sessionSelection.getItems().indexOf(session) + " - " + session.getDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            }
            
            @Override
            public Session fromString(String s) {
                return null;
            }
        });
        
        campaignSelection.setConverter(new StringConverter<>() {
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
    
    private void clearCampaignSelection() {
        campaignSelection.getItems().clear();
    }
    
    private Session getSelectedSession() {
        return sessionSelection.getSelectionModel().getSelectedItem();
    }
    
    private void clearSessionSelection() {
        sessionSelection.getItems().clear();
    }
    
    private Campaign getSelectedCampaign() {
        return campaignSelection.getSelectionModel().getSelectedItem();
    }
    
    private void addSessionsToSessionSelection(List<Session> sessions) {
        sessionSelection.getItems().addAll(sessions);
    }
    
    private static List<Session> getSessions(@NotNull Campaign selectedCampaign) {
        return selectedCampaign.getSessions();
    }
    
    
}
