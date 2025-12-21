package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import art.merls.sessiontoolmaven.data.DataComponentSerializer;
import art.merls.sessiontoolmaven.data.Note;
import art.merls.sessiontoolmaven.data.Session;
import com.google.gson.GsonBuilder;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.fxml.JavaFXBuilderFactory;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.FontPosture;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.jetbrains.annotations.NotNull;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
    
    @FXML
    private Text tagText;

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
        
        popup.setUserData(this);
        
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
        
        loadTags();
        
    }
    
    private void loadTags() {
        if (campaignComboBox.getSelectionModel().getSelectedItem().getCampaignTags() != null) {
            List<String> tags = new ArrayList<>();
            for (var tat :campaignComboBox.getSelectionModel().getSelectedItem().getCampaignTags()){
                tags.add("#" + tat.getName());
            }
            tagText.setText(tags.toString().replace("[", "").replace("]", ""));
        }
    }
    
    
    public void onSessionSelection(){
        noteListView.getItems().clear();
        if(campaignComboBox == null) return;
        if (getSelectedSession() == null) return;
        loadNotes();
        reloadTeamPool();
    }
    
    private void reloadTeamPool() {
        if (getSelectedSession() == null) return;
        teamPool.setText(Byte.toString(getSelectedSession().getTeamPool()));
    }
    
    private void loadNotes() {
        if (getSelectedSession() == null) return;
        var notes = getSelectedSession().getNotes();
        for(Note note : notes) {
            List<String> tags = new ArrayList<>();
            for (var tat : note.getTags()){
                tags.add("#" + tat.getName());
            }
            noteListView.getItems().addAll(note.getTimeAsString() + " - " + note.getContent() + "\n" + tags.toString().replace("[", "").replace("]", ""));
        }
    }
    
    
    public void createSession(){
        if(campaignComboBox == null) return;
        Campaign selectedCampaign = getSelectedCampaign();
        if (selectedCampaign == null) return;

        Session newSession = new Session();
        selectedCampaign.addSession(newSession);
        
        reloadData();
        
        sessionComboBox.getSelectionModel().select(newSession);
    }
    
    public void reloadData() {
        if (campaignComboBox.getItems().isEmpty()) return;
    
        var selectedCampaign = getSelectedCampaign();
        if (selectedCampaign == null) return;
    
        var currentSession = getSelectedSession();

        sessionComboBox.getItems().clear();
        sessionComboBox.getItems().addAll(selectedCampaign.getSessions());
        
        if (currentSession != null && sessionComboBox.getItems().contains(currentSession)) {
            sessionComboBox.getSelectionModel().select(currentSession);
        }

        if (getSelectedSession() == null) {
            noteListView.getItems().clear();
            return;
        }
        
        loadTags();
        
        noteListView.getItems().clear();
        loadNotes();
        reloadTeamPool();
        save();
    }
    
    @FXML
    public void saveNote() {
        if (noteInputField.getText().isEmpty()) return;
        var updatedSession = getSelectedSession();
        updatedSession.addNote(noteInputField.getText());
        
        reloadData();
        noteInputField.clear();
    }
    
 
    @FXML
    public void removeTeam(){
        var updatedSession = getSelectedSession();
        updatedSession.reduceTeamPool();
        reloadData();
    }
    
    @FXML
    public void addTeam(){
        var updatedSession = getSelectedSession();
        updatedSession.increaseTeamPool();
        reloadData();
    }
    
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        load();
        createNoteButton.setOnMouseEntered(_ -> createNoteButton.setStyle(ACTIVE_BUTTON_COLOR));
        createNoteButton.setOnMouseExited(_ -> createNoteButton.setStyle(IDLE_BUTTON_COLOR));
        
        noteListView.setCellFactory(column -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    String[] parts = item.split("\n");
                    Text mainText = new Text(parts[0] + (parts.length > 1 ? "\n" : ""));
                    
                    TextFlow flow = new TextFlow(mainText);
                    if (parts.length > 1) {
                        Text tagsPart = new Text(parts[1]);
                        tagsPart.setFont(javafx.scene.text.Font.font(tagsPart.getFont().getFamily(), FontPosture.ITALIC, tagsPart.getFont().getSize()));
                        tagsPart.setFill(Color.gray(0.5));
                        flow.getChildren().add(tagsPart);
                    }
                    setGraphic(flow);
                    setText(null);
                }
            }
        });
        
        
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
        
   
        if (!campaignComboBox.getItems().isEmpty()) {
            campaignComboBox.getSelectionModel().selectFirst();
            Campaign selected = getSelectedCampaign();
            if (selected != null) {
                addSessionsToSessionSelection(selected.getSessions());
                sessionComboBox.getSelectionModel().selectLast();
            }
        }
       
        sessionComboBox.setVisibleRowCount(20);
        reloadTeamPool();
        loadNotes();
        loadTags();
    }
    
    @FXML
    public void openDataFolder(){
    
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
    private List<Session> getSessions(@NotNull Campaign selectedCampaign) {
        return selectedCampaign.getSessions();
    }

    public void addCampaign(Campaign campaign){
        if (campaign == null) return;
        campaignComboBox.getItems().add(campaign);
        campaignComboBox.getSelectionModel().select(campaign);
        save();
    }
    
    
    public void save(){
        var gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, (com.google.gson.JsonSerializer<LocalDateTime>)
                                                                  (src, typeOfSrc, context) -> new com.google.gson.JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .setPrettyPrinting()
                .create();

        try (var writer = new FileWriter("campaign/gson/data.json")) {
            var data = campaignComboBox.getItems();
            gson.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    
    public void load(){
        var gson = new GsonBuilder()
                           .registerTypeAdapter(LocalDateTime.class, (com.google.gson.JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                                                                                                                               LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                           .create();
        
        var filePath = Paths.get("campaign/gson/data.json");
        if (!Files.exists(filePath)) {
            System.out.println("No save file found.");
            return;
        }
        
        try (var reader = Files.newBufferedReader(filePath)) {
            java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<ArrayList<Campaign>>() {}.getType();
            List<Campaign> campaigns = gson.fromJson(reader, listType);
            
            if (campaigns != null) {
                campaignComboBox.getItems().setAll(campaigns);
                System.out.println("Data loaded successfully.");
            }
        } catch (IOException e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
    }
    
    
    
}
