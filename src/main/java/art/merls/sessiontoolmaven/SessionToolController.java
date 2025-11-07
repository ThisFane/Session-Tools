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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.jetbrains.annotations.NotNull;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class SessionToolController implements Initializable {
    
    @FXML
    private Button createNoteButton;
    
    @FXML
    private TextField noteInputField;
    
    @FXML
    private ComboBox<Campaign> campaignComboBox;
    
    @FXML
    private ComboBox<Session> sessionComboBox;
    
    @FXML
    private ListView<String> noteListView;
    
    @FXML
    private TextArea teamPool;
    
    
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
        reloadData();
    }

    
    @FXML
    public void onCampaignSelection(){
        clearSessionSelection();
        Campaign selectedCampaign = getSelectedCampaign();
        if (selectedCampaign == null) return;
        if (getSessions(selectedCampaign) == null) return;
        List<Session> sessions = getSessions(selectedCampaign);
        addSessionsToSessionSelection(sessions);
        
        sessionComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Session session) {
                return "Session " + sessions.indexOf(session) + " - " + session.getDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            }
            
            @Override
            public Session fromString(String s) {
                return null;
            }
        });
        
        sessionComboBox.getSelectionModel().selectLast();
    }
    

    public void onSessionSelection(){
        noteListView.getItems().clear();
        if(campaignComboBox == null) return;
        if (getSelectedSession() == null) return;
        loadNotes();
        reloadTeamPool();
    }
    
    private void reloadTeamPool() {
        teamPool.setText(Byte.toString(getSelectedSession().getTeamPool()));
    }
    
    private void loadNotes() {
        var notes = getSelectedSession().getNotes();
        for(Note note : notes) {
            noteListView.getItems().addAll(note.getTimeAsString() + " - " + note.getContent());
        }
    }
    
    
    public void createSession(){
        if(campaignComboBox == null) return;
        var session = new Session();
        var updatedCampaign = getSelectedCampaign();
        updatedCampaign.addSession(session);
        savaData();
    }
    
    public void reloadData() {
        var campaignsIndex = campaignComboBox.getSelectionModel().getSelectedIndex();
        var sessionIndex = sessionComboBox.getSelectionModel().getSelectedIndex();
        clearCampaignSelection();
        campaignComboBox.getItems().addAll(JsonHandler.readAllCampaigns());
        campaignComboBox.getSelectionModel().select(campaignsIndex);
        sessionComboBox.getSelectionModel().select(sessionIndex);
        reloadTeamPool();
    }
    
    @FXML
    public void saveNote() {
        if (noteInputField.getText().isEmpty()) return;
        var updatedSession = getSelectedSession();
        updatedSession.addNote(noteInputField.getText());
        
        savaData();
        
        noteInputField.clear();
    }
    
    private void savaData() {
        var updatedCampaign = getSelectedCampaign();
        JsonHandler.createJson(updatedCampaign);
        reloadData();
    }
    
    @FXML
    public void removeTeam(){
        var updatedSession = getSelectedSession();
        updatedSession.reduceTeamPool();
        savaData();
        reloadTeamPool();
    }
    
    @FXML
    public void addTeam(){
        var updatedSession = getSelectedSession();
        updatedSession.increaseTeamPool();
        savaData();
        reloadTeamPool();
    }
    
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        createNoteButton.setOnMouseEntered(_ -> createNoteButton.setStyle(ACTIVE_BUTTON_COLOR));
        createNoteButton.setOnMouseExited(_ -> createNoteButton.setStyle(IDLE_BUTTON_COLOR));
        
        clearCampaignSelection();
        campaignComboBox.getItems().addAll(JsonHandler.readAllCampaigns());
        campaignComboBox.getSelectionModel().selectFirst();
        if (sessionComboBox == null) return;
        addSessionsToSessionSelection(getSessions(getSelectedCampaign()));
        sessionComboBox.getSelectionModel().selectLast();
       
        sessionComboBox.setVisibleRowCount(20);
        
        
        reloadTeamPool();
        
        
        loadNotes();
        
        
        
        sessionComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Session session) {
                return "Session " + sessionComboBox.getItems().indexOf(session) + " - " + session.getDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            }
            
            @Override
            public Session fromString(String s) {
                return null;
            }
        });
        
        campaignComboBox.setConverter(new StringConverter<>() {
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
    
    @FXML
    public void openDataFolder(){
        try {
            Desktop.getDesktop().open(new File(JsonHandler.PATH));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Clears the current selection of campaigns in the campaignComboBox.
     * This method removes all items from the campaignComboBox's item list,
     * effectively resetting any previous campaign selections.
     */
    private void clearCampaignSelection() {
        campaignComboBox.getItems().clear();
    }
    
    /**
     * Retrieves the currently selected session from the sessionComboBox.
     *
     * @return The selected Session object from the sessionComboBox, or null if no session is selected.
     */
    private Session getSelectedSession() {
        return sessionComboBox.getSelectionModel().getSelectedItem();
    }
    
    /**
     * Clears the current selection of sessions in the sessionComboBox.
     *
     * This method removes all items from the sessionComboBox's item list,
     * effectively resetting any previously selected sessions.
     */
    private void clearSessionSelection() {
        sessionComboBox.getItems().clear();
    }
    
    /**
     * Retrieves the currently selected campaign from the campaignComboBox.
     *
     * @return The selected Campaign object from the campaignComboBox, or null if no campaign is selected.
     */
    private Campaign getSelectedCampaign() {
        return campaignComboBox.getSelectionModel().getSelectedItem();
    }
    
    /**
     * Populates the sessionComboBox with the provided list of sessions.
     * This method adds all items from the given session list to the sessionComboBox's item list.
     *
     * @param sessions the list of Session objects to be added to the sessionComboBox.
     *                 Must not be null and should contain valid Session instances.
     */
    private void addSessionsToSessionSelection(List<Session> sessions) {
        sessionComboBox.getItems().addAll(sessions);
    }
    
    /**
     * Retrieves the list of sessions associated with the specified campaign.
     *
     * @param selectedCampaign The campaign from which to retrieve the list of sessions.
     *                         Must not be null.
     * @return A list of Session objects associated with the given campaign.
     */
    private static List<Session> getSessions(@NotNull Campaign selectedCampaign) {
        return selectedCampaign.getSessions();
    }
    
    
}
