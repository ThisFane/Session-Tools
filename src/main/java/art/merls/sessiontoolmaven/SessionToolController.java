package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import art.merls.sessiontoolmaven.data.Note;
import art.merls.sessiontoolmaven.data.Session;
import art.merls.sessiontoolmaven.data.Tag;
import com.google.gson.GsonBuilder;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.apache.commons.lang3.SystemUtils;
import org.jetbrains.annotations.NotNull;

import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.UnaryOperator;

public class SessionToolController implements Initializable {
    
    private static final Label titelLabel = new Label();
    @FXML
    private Button createNoteButton;
    @FXML
    private TextField noteInputField;
    @FXML
    private ComboBox<Campaign> campaignComboBox;
    @FXML
    private ComboBox<Session> sessionComboBox;
    @FXML
    private Text teamPool;
    @FXML
    private VBox noteAnchor;
    @FXML
    private HBox teamPoolBox;
    @FXML
    private FlowPane tagBox;
    @FXML
    private VBox mainBox;
    @FXML
    private MenuBar menuBar;
    @FXML
    private TabPane tabs;
    @FXML
    private FlowPane filterTabContent;
    @FXML
    private Tab filterTab;
    private final List<TagToggleButten> tagToggleButtons = new ArrayList<>();
    private final List<TagToggleButten> tagFilterButtons = new ArrayList<>();
    private final double xOffset = 0;
    private final double yOffset = 0;
    
    public void close() {
        System.exit(0);
    }
    
    
    public void createCampaignDialog() throws IOException {
        var fxmlLoader = new FXMLLoader();
        URL url = getClass().getResource("createCampaignDialog.fxml");
        fxmlLoader.setLocation(url);
        
        Stage popup = new Stage();
        Parent root = fxmlLoader.load();
        var scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("flat.css").toExternalForm());
        
        popup.setUserData(this);
        popup.setResizable(false);
        popup.setScene(scene);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(noteAnchor.getScene().getWindow());
        SceneSetupUtil.setAppIcon(popup);
        popup.setTitle("Create Campaign");
        popup.showAndWait();
        reloadData();
    }
    
    
    @FXML
    public void onCampaignSelection() {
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
        
        reloadData();
    }
    
    private void loadTags() {
        tagBox.getChildren().clear();
        var resetButton = new Button("Clear");
        var tooltip = new Tooltip("Resets tags selection");
        tooltip.setShowDelay(javafx.util.Duration.millis(500));
        
        resetButton.setTooltip(tooltip);
        
        resetButton.setMinWidth(50);
        resetButton.setStyle("-fx-font-size: 14px;");
        resetButton.setOnAction(event -> resetTagToggleButtons(tagToggleButtons));
        tagBox.getChildren().add(resetButton);
        if (campaignComboBox.getSelectionModel().getSelectedItem().getCampaignTags() != null) {
            List<String> tags = new ArrayList<>();
            for (var tag : campaignComboBox.getSelectionModel().getSelectedItem().getCampaignTags()) {
                tagToggleButtons.add(new TagToggleButten(tag, tagBox, this));
            }
        }
    }
    
    private void loadFilterTags() {
        filterTabContent.getChildren().clear();
        var resetButton = new Button("Clear");
        var tooltip = new Tooltip("Resets tags selection");
        tooltip.setShowDelay(javafx.util.Duration.millis(500));
        
        resetButton.setTooltip(tooltip);
        
        resetButton.setMinWidth(50);
        resetButton.setStyle("-fx-font-size: 14px;");
        resetButton.setOnAction(event -> resetTagToggleButtons(tagFilterButtons));
        filterTabContent.getChildren().add(resetButton);
        if (campaignComboBox.getSelectionModel().getSelectedItem().getCampaignTags() != null) {
            List<String> tags = new ArrayList<>();
            for (var tag : campaignComboBox.getSelectionModel().getSelectedItem().getCampaignTags()) {
                tagFilterButtons.add(new TagToggleButten(tag, filterTabContent, this));
            }
        }
    }
    
    
    public void onSessionSelection() {
        if (campaignComboBox == null) return;
        if (getSelectedSession() == null) {
            NoteManager.clearNotes(noteAnchor);
            return;
        }
        reloadData();
    }
    
    private void reloadTeamPool() {
        if (getSelectedSession() == null) return;
        teamPool.setText(Byte.toString(getSelectedSession().getTeamPool()));
    }
    
    private void loadNotes() {
        NoteManager.load(getSelectedSession(), noteAnchor,this);
    }
    
    
    public void createSession() {
        if (campaignComboBox == null) return;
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
        
        sessionComboBox.getSelectionModel().clearSelection();
        sessionComboBox.getItems().setAll(selectedCampaign.getSessions());
        if (currentSession != null && sessionComboBox.getItems().contains(currentSession)) {
            sessionComboBox.getSelectionModel().select(currentSession);
        }
        
        
        loadWindowLabel();
        loadFilterTags();
        loadTags();
        loadNotes();
        reloadTeamPool();
        updateTeamPoolVisibility();
        save();
    }
    
    private void loadWindowLabel() {
        var windowTitel = SceneSetupUtil.getDefaultTitle() + " • " + campaignComboBox.getSelectionModel().getSelectedItem().getName();
        if (!SystemUtils.IS_OS_LINUX) {
            titelLabel.setText(windowTitel);
        } else {
            Platform.runLater(() -> {
                if (this.campaignComboBox.getScene() != null && this.campaignComboBox.getScene().getWindow() instanceof Stage stage) {
                    stage.setTitle(windowTitel);
                }
            });
        }
    }
    
    private void updateTeamPoolVisibility() {
        boolean isVisible = getSelectedCampaign().isTeamVisible();
        
        teamPoolBox.setVisible(isVisible);
        
        teamPoolBox.setManaged(isVisible);
        
        if (isVisible) {
            teamPoolBox.setMaxHeight(Double.MAX_VALUE);
        } else {
            teamPoolBox.setMaxHeight(0);
        }
    }
    
    
    @FXML
    private void onToggleTeamPool() {
        getSelectedCampaign().setTeamVisible(!getSelectedCampaign().isTeamVisible());
        reloadData();
    }
    
    @FXML
    public void createNote() {
       NoteManager.create(noteInputField, getSelectedSession(), tagToggleButtons, this);
    }
    
    public void resetTagToggleButtons(List<TagToggleButten> tagToggleButtons) {
        for (var tagToggleButton : new ArrayList<>(tagToggleButtons)) {
            tagToggleButton.getToggleButton().setSelected(false);
        }
    }
    
    
    @FXML
    public void removeTeam() {
        var updatedSession = getSelectedSession();
        updatedSession.reduceTeamPool();
        reloadData();
    }
    
    @FXML
    public void addTeam() {
        var updatedSession = getSelectedSession();
        updatedSession.increaseTeamPool();
        reloadData();
    }
    
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        load();
        //Font.getFamilies().forEach(System.out::println);
        
      
        
        Platform.runLater(() -> {
            tabs.lookupAll(".tab-header-area").forEach(node -> {
                node.setStyle("-fx-alignment: center;");
            });
        });
        
        mainBox.getChildren().remove(menuBar);
        
        if (!SystemUtils.IS_OS_LINUX) {
            titelLabel.setText("Session Tool");
        }
        
        var headerBar = new HeaderBar();
        headerBar.setId("headerBar");
        mainBox.getChildren().addFirst(headerBar);
        headerBar.setLeading(menuBar);
        headerBar.setCenter(titelLabel);
        
        createNoteButton.setDisable(true);
        
        noteInputField.textProperty().addListener((observable, oldValue, newValue) -> onNoteInputChanged(newValue));
        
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
        reloadData();
        
        UnaryOperator<TextFormatter.Change> filter = change -> {
            if (change.getControlNewText().length() <= 500) {
                return change;
            }
            return null;
        };
        
        noteInputField.setTextFormatter(new TextFormatter<>(filter));
        
        for (var tagToggleButton : tagFilterButtons) {
            tagToggleButton.getToggleButton().selectedProperty().addListener(event -> onTagFilterSelection());
        }
        
    }
    
    
    
    private void onTagFilterSelection() {
        reloadData();
    }
    
    
    private void onNoteInputChanged(@NotNull String newValue) {
        createNoteButton.setDisable(newValue.isEmpty());
    }
    
    
    @FXML
    public void openDataFolder() {
    
    }
    
    
    public boolean isCampaignNameIsUnique(String name) {
        return campaignComboBox.getItems().stream()
                       .map(Campaign::getName)
                       .noneMatch(existingName -> existingName.equalsIgnoreCase(name));
    }
    
    /**
     * Retrieves the currently selected session from the sessionComboBox.
     *
     * @return The selected Session object from the sessionComboBox, or null if no session is selected.
     */
    public Session getSelectedSession() {
        return sessionComboBox.getSelectionModel().getSelectedItem();
    }
    
    /**
     * Clears the current selection of sessions in the sessionComboBox.
     * <p>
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
    public Campaign getSelectedCampaign() {
        return campaignComboBox.getSelectionModel().getSelectedItem();
    }
    
    /**
     * Populates the sessionComboBox with the provided list of sessions.
     * This method adds all items from the given session list to the sessionComboBox's item list.
     *
     * @param sessions
     *         the list of Session objects to be added to the sessionComboBox.
     *         Must not be null and should contain valid Session instances.
     */
    private void addSessionsToSessionSelection(List<Session> sessions) {
        sessionComboBox.getItems().addAll(sessions);
    }
    
    /**
     * Retrieves the list of sessions associated with the specified campaign.
     *
     * @param selectedCampaign
     *         The campaign from which to retrieve the list of sessions.
     *         Must not be null.
     * @return A list of Session objects associated with the given campaign.
     */
    private List<Session> getSessions(@NotNull Campaign selectedCampaign) {
        return selectedCampaign.getSessions();
    }
    
    public void addCampaign(Campaign campaign) {
        if (campaign == null) return;
        campaignComboBox.getItems().add(campaign);
        campaignComboBox.getSelectionModel().select(campaign);
        save();
    }
    
    
    public void save() {
        Path path = Paths.get("campaign/gson/");
        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        var gson = new GsonBuilder()
                           .registerTypeAdapter(
                                   LocalDateTime.class, (com.google.gson.JsonSerializer<LocalDateTime>)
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
    
    
    public void load() {
        var gson = new GsonBuilder()
                           .registerTypeAdapter(
                                   LocalDateTime.class, (com.google.gson.JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                                                                                                                  LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                           .create();
        
        var filePath = Paths.get("campaign/gson/data.json");
        if (!Files.exists(filePath)) {
            System.out.println("No save file found.");
            return;
        }
        
        try (var reader = Files.newBufferedReader(filePath)) {
            java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<ArrayList<Campaign>>() {
            }.getType();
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
