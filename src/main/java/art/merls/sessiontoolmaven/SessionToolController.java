package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import art.merls.sessiontoolmaven.data.Note;
import art.merls.sessiontoolmaven.data.Session;
import art.merls.sessiontoolmaven.data.Tag;
import art.merls.sessiontoolmaven.generators.powers.PowerDialog;
import art.merls.sessiontoolmaven.generators.powers.SuperPowerGenerator;
import art.merls.sessiontoolmaven.ui.EmojiPicker;
import art.merls.sessiontoolmaven.ui.StatsDialog;
import art.merls.sessiontoolmaven.ui.TagToggleButten;
import art.merls.sessiontoolmaven.util.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.scene.Parent;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.StringConverter;
import org.apache.commons.lang3.SystemUtils;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.UnaryOperator;

public class SessionToolController implements Initializable {
    
    private static final Label titelLabel = new Label();
    @FXML
    private Button createNoteButton;
    @FXML
    private Button emojiButton;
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
    private Tab selectTab;
    @FXML
    private Tab filterTab;
    @FXML
    private Tab searchTab;
    @FXML
    private TextField searchTextField;
    private final List<TagToggleButten> tagToggleButtons = new ArrayList<>();
    private final List<TagToggleButten> tagFilterButtons = new ArrayList<>();
    
    // Auto backup settings
    private boolean autoBackupEnabled = true;
    private int maxBackups = 10;
    
    @FXML
    private javafx.scene.control.MenuItem settingsMenuItem;

    
    public void close() {
        System.exit(0);
    }
    
    @FXML
    private void showEmojiPicker() {
        EmojiPicker picker = new EmojiPicker(noteInputField);
        double x = emojiButton.localToScene(0, 0).getX() + emojiButton.getScene().getX();
        double y = emojiButton.localToScene(0, emojiButton.getHeight()).getY() + emojiButton.getScene().getY() + 5;
        picker.show(x, y);
    }
    
    public List<Tag> getSelectedTagsFilter(){
        List<Tag> tags = new ArrayList<>();
        for (var tagButten : tagFilterButtons){
            if (!tagButten.getToggleButton().isSelected()) continue;
            tags.add(tagButten.getTag());
        }
        
        return tags;
    }
    
    public String getSearchText() {
        if (searchTextField == null) return "";
        return searchTextField.getText();
    }
    
    public void createCampaignDialog() throws IOException {
        CampaignManager.openCreateCampaignDialog(this, noteAnchor);
    }
    
    
    @FXML
    public void onCampaignSelection() {
        CampaignManager.onCampaignSelection(this, sessionComboBox);
    
    }
    
    private void loadTags() {
        tagBox.getChildren().clear();
        var resetButton = new Button("Clear");
        var tooltip = new Tooltip("Resets tags select");
        tooltip.setShowDelay(Duration.millis(500));
        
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
        tagFilterButtons.clear();
        filterTabContent.getChildren().clear();
        var resetButton = new Button("Clear");
        var resetTooltip = new Tooltip("Resets tags select");
        resetTooltip.setShowDelay(Duration.millis(500));
        
        resetButton.setTooltip(resetTooltip);
        
        resetButton.setMinWidth(50);
        resetButton.setStyle("-fx-font-size: 14px;");
        resetButton.setOnAction(event -> resetTagToggleButtons(tagFilterButtons));
        filterTabContent.getChildren().add(resetButton);
        if (campaignComboBox.getSelectionModel().getSelectedItem().getCampaignTags() != null) {
            List<String> tags = new ArrayList<>();
            for (var tag : campaignComboBox.getSelectionModel().getSelectedItem().getCampaignTags()) {
                var filterButten = new TagToggleButten(tag, filterTabContent, this);
                filterButten.getToggleButton().setOnAction(event -> filterNotes());
                tagFilterButtons.add(filterButten);
            }
        }
    }
    
    
    @FXML
    private void onEditCampaign(){
        CampaignManager.editCreateCampaignDialog(this, noteAnchor);
    }
    
    private void filterNotes() {
        NoteManager.load(getSelectedSession(), noteAnchor,this);
    }
    
    
    public void onSessionSelection() {
        SessionManager.select(getSelectedSession(), campaignComboBox, noteAnchor,this);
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
    
    @FXML
    public void deleteSession() {
        Session selectedSession = getSelectedSession();
        if (selectedSession == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Session Selected");
            alert.setHeaderText("Please select a session first.");
            alert.setContentText("No session is currently selected to delete.");
            alert.getDialogPane().getStylesheets().add(getClass().getResource(ResourceLocation.getStyleSheet()).toExternalForm());
            alert.showAndWait();
            return;
        }
    
        Campaign selectedCampaign = getSelectedCampaign();
        if (selectedCampaign == null) return;
    
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Session");
        confirmAlert.setHeaderText("Are you sure you want to delete this session?");
        confirmAlert.setContentText("This will permanently delete the selected session and all of its notes. This action cannot be undone.");
        confirmAlert.getDialogPane().getStylesheets().add(getClass().getResource(ResourceLocation.getStyleSheet()).toExternalForm());
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                selectedCampaign.removeSession(selectedSession);
                sessionComboBox.getSelectionModel().clearSelection();
                reloadData();
            }
        });
    }
    
    @FXML
    public void deleteCampaign() {
        Campaign selectedCampaign = getSelectedCampaign();
        if (selectedCampaign == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Campaign Selected");
            alert.setHeaderText("Please select a campaign first.");
            alert.setContentText("No campaign is currently selected to delete.");
            alert.getDialogPane().getStylesheets().add(getClass().getResource(ResourceLocation.getStyleSheet()).toExternalForm());
            alert.showAndWait();
            return;
        }
    
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Campaign");
        confirmAlert.setHeaderText("Are you sure you want to delete \"" + selectedCampaign.getName() + "\"?");
        confirmAlert.setContentText("This will permanently delete the campaign \"" + selectedCampaign.getName() + "\" and all of its sessions and notes. This action cannot be undone.");
        confirmAlert.getDialogPane().getStylesheets().add(getClass().getResource(ResourceLocation.getStyleSheet()).toExternalForm());
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Delete the campaign's individual file
                try {
                    Path campaignFile = Paths.get(SaveUtil.getCampaignFile(selectedCampaign));
                    if (Files.exists(campaignFile)) {
                        Files.delete(campaignFile);
                    }
                } catch (IOException e) {
                    System.err.println("Warning: Could not delete campaign file: " + e.getMessage());
                }
                
                campaignComboBox.getItems().remove(selectedCampaign);
                clearSessionSelection();
                if (!campaignComboBox.getItems().isEmpty()) {
                    campaignComboBox.getSelectionModel().selectFirst();
                }
                reloadData();
            }
        });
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
        var windowTitle = SceneSetupUtil.getDefaultTitle() + " • " + campaignComboBox.getSelectionModel().getSelectedItem().getName();
        if (!SystemUtils.IS_OS_LINUX) {
            titelLabel.setText(windowTitle);
        } else {
            Platform.runLater(() -> {
                if (this.campaignComboBox.getScene() != null && this.campaignComboBox.getScene().getWindow() instanceof Stage stage) {
                    stage.setTitle(windowTitle);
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
        boolean isDirty = false;
        for (var tagToggleButton : new ArrayList<>(tagToggleButtons)) {
            if (tagToggleButton.getToggleButton().isSelected()){
                tagToggleButton.getToggleButton().setSelected(false);
                isDirty = true;
            }
        }
        if (isDirty){
            NoteManager.load(getSelectedSession(),noteAnchor,this);
            isDirty = false;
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
        tabs.widthProperty().addListener((obs, oldVal, newVal) -> {
            double width = newVal.doubleValue() / 3 - 18.40;
            tabs.setTabMinWidth(width);
            tabs.setTabMaxWidth(width);
        });
        
        load();
        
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
        headerBar.setCenter(titelLabel);
        
        createNoteButton.setDisable(true);
        
        noteInputField.textProperty().addListener((observable, oldValue, newValue) -> onNoteInputChanged(newValue));
        
        searchTextField.textProperty().addListener((observable, oldValue, newValue) -> filterNotes());
        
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
            var selected = getSelectedCampaign();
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
        
   
        
    }
    
    @FXML
    private void onPowerGenMenuClick(){
        var pGen = SuperPowerGenerator.getInstance();
        var power = pGen.getRandomPower();
        System.out.println("___________Random Power Test________________");
        System.out.println(power.getTitle());
        System.out.println(power.getDescription());
        System.out.println(power.getUrl());
        System.out.println("________________________________");
        PowerDialog.openPowerDialog(this,noteAnchor);
    }
    
    

    
    
    private void onNoteInputChanged(@NotNull String newValue) {
        createNoteButton.setDisable(newValue.isEmpty());
    }
    
    
    @FXML
    public void openDataFolder() {
        try {
            Desktop.getDesktop().open(new File(SaveUtil.getSaveLocation()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    @FXML
    public void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About SessionTool");
        alert.setHeaderText("SessionTool v1.0");
        alert.setContentText("A session management tool for tabletop RPG campaigns.\n\nBuilt with JavaFX.");
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/art/merls/sessiontoolmaven/flat.css").toExternalForm());
        alert.showAndWait();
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
     * Clears the current select of sessions in the sessionComboBox.
     * <p>
     * This method removes all items from the sessionComboBox's item list,
     * effectively resetting any previously selected sessions.
     */
    public void clearSessionSelection() {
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
    
    public javafx.scene.Scene getScene() {
        return mainBox.getScene();
    }
    
    /**
     * Populates the sessionComboBox with the provided list of sessions.
     * This method adds all items from the given session list to the sessionComboBox's item list.
     *
     * @param sessions
     *         the list of Session objects to be added to the sessionComboBox.
     *         Must not be null and should contain valid Session instances.
     */
    public void addSessionsToSessionSelection(List<Session> sessions) {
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
    public List<Session> getSessions(@NotNull Campaign selectedCampaign) {
        return selectedCampaign.getSessions();
    }
    
    public void addCampaign(Campaign campaign) {
        if (campaign == null) return;
        campaignComboBox.getItems().add(campaign);
        campaignComboBox.getSelectionModel().select(campaign);
        save();
    }
    
    
    public void save() {
        // Create the campaigns directory if it doesn't exist
        SaveUtil.getCampaignsDirPath();
        
        var gson = new GsonBuilder()
                           .registerTypeAdapter(
                                   LocalDateTime.class, (JsonSerializer<LocalDateTime>)
                                                                (src, typeOfSrc, context) -> new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                           .setPrettyPrinting()
                           .create();
        
        var campaigns = campaignComboBox.getItems();
        
        // Write each campaign to its own file
        for (Campaign campaign : campaigns) {
            try (var writer = new FileWriter(SaveUtil.getCampaignFile(campaign))) {
                gson.toJson(campaign, writer);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        // Write the index file with all campaign names
        try (var writer = new FileWriter(SaveUtil.getCampaignIndexFile())) {
            List<String> campaignNames = new ArrayList<>();
            for (Campaign campaign : campaigns) {
                campaignNames.add(campaign.getName());
            }
            gson.toJson(campaignNames, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        // Auto backup if enabled
        if (autoBackupEnabled) {
            BackupManager.backupIfDue();
            BackupManager.cleanupOldBackups(maxBackups);
        }
    }
    
    
    public void load() {
        var gson = new GsonBuilder()
                           .registerTypeAdapter(
                                   LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                                                                                                                  LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                           .create();
        
        // Check for new format first (campaigns.json index file)
        var indexFilePath = Paths.get(SaveUtil.getCampaignIndexFile());
        var oldDataFilePath = Paths.get(SaveUtil.getSaveFileLocation());
        
        // If new format exists, load from per-campaign files
        if (Files.exists(indexFilePath)) {
            loadFromNewFormat(gson);
            return;
        }
        
        // If old format exists, migrate to new format
        if (Files.exists(oldDataFilePath)) {
            migrateFromOldFormat(gson);
            return;
        }
        
        // No save file found
        System.out.println("No save file found.");
        loadBackupSettings();
    }
    
    /**
     * Loads campaigns from the new per-campaign file format.
     */
    private void loadFromNewFormat(Gson gson) {
        try {
            // Read the index file to get campaign names
            String indexContent = Files.readString(Paths.get(SaveUtil.getCampaignIndexFile()));
            Type listType = new TypeToken<ArrayList<String>>() {}.getType();
            List<String> campaignNames = gson.fromJson(indexContent, listType);
            
            if (campaignNames == null || campaignNames.isEmpty()) {
                System.out.println("No campaigns in index file.");
                loadBackupSettings();
                return;
            }
            
            List<Campaign> campaigns = new ArrayList<>();
            for (String name : campaignNames) {
                // Find the campaign file by scanning the campaigns directory
                Campaign campaign = loadCampaignByName(gson, name);
                if (campaign != null) {
                    campaigns.add(campaign);
                } else {
                    System.err.println("Warning: Could not find file for campaign: " + name);
                }
            }
            
            if (!campaigns.isEmpty()) {
                campaignComboBox.getItems().setAll(campaigns);
                System.out.println("Data loaded successfully from per-campaign files.");
            }
        } catch (IOException e) {
            System.err.println("Error reading index file: " + e.getMessage());
            loadBackupSettings();
            return;
        }
        
        loadBackupSettings();
    }
    
    /**
     * Loads a campaign by name, finding the correct file in the campaigns directory.
     */
    private Campaign loadCampaignByName(Gson gson, String name) {
        try {
            Path campaignsDir = Paths.get(SaveUtil.getCampaignsDir());
            if (!Files.exists(campaignsDir)) {
                return null;
            }
            
            String sanitized = SaveUtil.sanitizeFileName(name);
            Path campaignFile = campaignsDir.resolve(sanitized + ".json");
            
            if (!Files.exists(campaignFile)) {
                // Try to find by scanning directory
                try (var stream = Files.list(campaignsDir)) {
                    Campaign found = stream
                        .filter(p -> p.toString().endsWith(".json"))
                        .map(p -> {
                            try {
                                String content = Files.readString(p);
                                return gson.fromJson(content, Campaign.class);
                            } catch (Exception e) {
                                return null;
                            }
                        })
                        .filter(c -> c != null && name.equals(c.getName()))
                        .findFirst()
                        .orElse(null);
                    return found;
                }
            }
            
            String content = Files.readString(campaignFile);
            return gson.fromJson(content, Campaign.class);
        } catch (IOException e) {
            System.err.println("Error loading campaign " + name + ": " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Migrates from the old data.json format to the new per-campaign file format.
     */
    private void migrateFromOldFormat(Gson gson) {
        System.out.println("Migrating from old data.json format to per-campaign files...");
        
        try {
            String fileContent = Files.readString(Paths.get(SaveUtil.getSaveFileLocation()));
            
            try {
                Type listType = new TypeToken<ArrayList<Campaign>>() {}.getType();
                List<Campaign> campaigns = gson.fromJson(fileContent, listType);
                
                if (campaigns == null) {
                    System.err.println("Migration failed: null campaigns in data.json");
                    loadBackupSettings();
                    return;
                }
                
                // Create campaigns directory
                SaveUtil.getCampaignsDirPath();
                
                // Write each campaign to its own file
                for (Campaign campaign : campaigns) {
                    try (var writer = new FileWriter(SaveUtil.getCampaignFile(campaign))) {
                        gson.toJson(campaign, writer);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                
                // Write the index file
                try (var writer = new FileWriter(SaveUtil.getCampaignIndexFile())) {
                    List<String> campaignNames = new ArrayList<>();
                    for (Campaign campaign : campaigns) {
                        campaignNames.add(campaign.getName());
                    }
                    gson.toJson(campaignNames, writer);
                }
                
                // Delete the old data.json file
                Files.delete(Paths.get(SaveUtil.getSaveFileLocation()));
                System.out.println("Migration completed successfully. Old data.json deleted.");
                
                // Load the campaigns
                campaignComboBox.getItems().setAll(campaigns);
                loadBackupSettings();
                
            } catch (Exception e) {
                System.err.println("JSON parsing error during migration: " + e.getMessage());
                
                // Try to auto-fix the JSON - fileContent is already available from outer scope
                
                String fixedContent = JsonRecoveryUtil.tryFixJson(fileContent);
                if (fixedContent != null) {
                    System.out.println("Attempting to migrate auto-fixed JSON...");
                    try {
                        Type listType = new TypeToken<ArrayList<Campaign>>() {}.getType();
                        List<Campaign> campaigns = gson.fromJson(fixedContent, listType);
                        
                        if (campaigns != null) {
                            SaveUtil.getCampaignsDirPath();
                            
                            for (Campaign campaign : campaigns) {
                                try (var writer = new FileWriter(SaveUtil.getCampaignFile(campaign))) {
                                    gson.toJson(campaign, writer);
                                } catch (IOException ioEx) {
                                    ioEx.printStackTrace();
                                }
                            }
                            
                            try (var writer = new FileWriter(SaveUtil.getCampaignIndexFile())) {
                                List<String> campaignNames = new ArrayList<>();
                                for (Campaign campaign : campaigns) {
                                    campaignNames.add(campaign.getName());
                                }
                                gson.toJson(campaignNames, writer);
                            }
                            
                            Files.delete(Paths.get(SaveUtil.getSaveFileLocation()));
                            System.out.println("Migration from auto-fixed JSON completed.");
                            
                            campaignComboBox.getItems().setAll(campaigns);
                            loadBackupSettings();
                            return;
                        }
                    } catch (Exception fixEx) {
                        System.err.println("Auto-fixed JSON still failed during migration: " + fixEx.getMessage());
                    }
                }
                
                System.err.println("Migration failed. Showing recovery dialog.");
                handleJsonRecovery(gson, fileContent);
                return;
            }
        } catch (IOException e) {
            System.err.println("Error reading data file for migration: " + e.getMessage());
            loadBackupSettings();
        }
    }
    
    /**
     * Safely gets the current stage, creating a new invisible stage if the scene is not yet attached.
     * This is needed during initialization when mainBox.getScene() returns null.
     */
    private Stage getRecoveryStage() {
        Scene scene = mainBox.getScene();
        if (scene != null && scene.getWindow() != null) {
            return (Stage) scene.getWindow();
        }
        // Scene not attached yet (e.g., during FXML initialization) - create a temporary stage
        return new Stage(javafx.stage.StageStyle.UTILITY);
    }

    private void handleJsonRecovery(Gson gson, String corruptedContent) {
        // Get available backups
        List<java.nio.file.Path> backups = JsonRecoveryUtil.getAvailableBackups();
        
        // Build the recovery alert
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Data File Corrupted");
        alert.setHeaderText("The data file could not be loaded.");
        
        StringBuilder content = new StringBuilder();
        content.append("The JSON data file appears to be corrupted and could not be automatically repaired.\n\n");
        
        if (backups.isEmpty()) {
            content.append("No backups are available for restoration.\n\n");
            content.append("You can save the corrupted file for manual inspection, then close the application.");
            alert.setContentText(content.toString());
            
            // Add buttons: Save corrupted file, Close
            ButtonType saveCorruptedBtn = new ButtonType("Save Corrupted File", ButtonBar.ButtonData.CANCEL_CLOSE);
            ButtonType closeBtn = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(saveCorruptedBtn, closeBtn);
            
            alert.showAndWait().ifPresent(response -> {
                if (response == saveCorruptedBtn) {
                    Stage stage = getRecoveryStage();
                    JsonRecoveryUtil.saveCorruptedFile(corruptedContent, stage);
                }
            });
        } else {
            content.append("Backups are available. You can restore from a backup or save the corrupted file.\n\n");
            content.append("Available backups (newest first):\n");
            
            // List backups in reverse order (newest first)
            for (int i = backups.size() - 1; i >= 0; i--) {
                content.append("  ").append(backups.get(i).getFileName().toString()).append("\n");
            }
            content.append("\nChoose an action:");
            alert.setContentText(content.toString());
            
            // Create button types for each backup
            List<ButtonType> buttonTypes = new ArrayList<>();
            
            // Map from button text to backup path
            Map<ButtonType, java.nio.file.Path> backupButtons = new HashMap<>();
            
            // Add restore buttons for each backup (newest first, limit to 5 most recent)
            int maxShow = Math.min(5, backups.size());
            for (int i = backups.size() - 1; i >= backups.size() - maxShow; i--) {
                String btnText = "Restore " + backups.get(i).getFileName().toString();
                ButtonType btn = new ButtonType(btnText, ButtonBar.ButtonData.OTHER);
                backupButtons.put(btn, backups.get(i));
                buttonTypes.add(btn);
            }
            
            ButtonType saveCorruptedBtn = new ButtonType("Save Corrupted File", ButtonBar.ButtonData.CANCEL_CLOSE);
            buttonTypes.add(saveCorruptedBtn);
            
            ButtonType closeBtn = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
            buttonTypes.add(closeBtn);
            
            alert.getButtonTypes().setAll(buttonTypes);
            
            alert.showAndWait().ifPresent(response -> {
                if (backupButtons.containsKey(response)) {
                    // Restore from selected backup
                    java.nio.file.Path selectedBackup = backupButtons.get(response);
                    
                    // Ask if user wants to save corrupted file first
                    Alert saveAlert = new Alert(Alert.AlertType.CONFIRMATION);
                    saveAlert.setTitle("Save Corrupted File?");
                    saveAlert.setHeaderText("Would you like to save the corrupted file before restoring?");
                    saveAlert.setContentText("This allows you to manually inspect and recover any lost data.");
                    
                    saveAlert.showAndWait().ifPresent(saveResponse -> {
                        if (saveResponse == ButtonType.OK) {
                            Stage stage = getRecoveryStage();
                            JsonRecoveryUtil.saveCorruptedFile(corruptedContent, stage);
                        }
                        
                        // Restore from backup
                        boolean success = JsonRecoveryUtil.restoreFromBackup(selectedBackup);
                        if (success) {
                            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                            successAlert.setTitle("Restore Successful");
                            successAlert.setHeaderText("Data restored from backup.");
                            successAlert.setContentText("Reloading data from the restored file...");
                            successAlert.showAndWait();
                            
                            // Reload the data
                            load();
                        } else {
                            Alert failAlert = new Alert(Alert.AlertType.ERROR);
                            failAlert.setTitle("Restore Failed");
                            failAlert.setHeaderText("Failed to restore from backup.");
                            failAlert.setContentText("The backup file may also be corrupted. Please try another backup or save the corrupted file for manual inspection.");
                            failAlert.showAndWait();
                        }
                    });
                } else if (response == saveCorruptedBtn) {
                    Stage stage = getRecoveryStage();
                    JsonRecoveryUtil.saveCorruptedFile(corruptedContent, stage);
                }
            });
        }
        
        // Load backup settings even if data load failed
        loadBackupSettings();
    }
    
    private void loadBackupSettings() {
        var settingsPath = Paths.get(SaveUtil.getSaveLocation(), "settings.json");
        if (!Files.exists(settingsPath)) {
            return;
        }
        
        try (var reader = Files.newBufferedReader(settingsPath)) {
            var gson = new GsonBuilder().create();
            com.google.gson.JsonObject json = com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
            
            if (json.has("autoBackupEnabled")) {
                autoBackupEnabled = json.get("autoBackupEnabled").getAsBoolean();
            }
            if (json.has("maxBackups")) {
                maxBackups = json.get("maxBackups").getAsInt();
            }
            if (json.has("lastBackupTime")) {
                String timeStr = json.get("lastBackupTime").getAsString();
                try {
                    BackupManager.setLastBackupTime(Instant.parse(timeStr));
                } catch (Exception e) {
                    // Ignore parse errors
                }
            }
            
            System.out.println("Backup settings loaded: autoBackup=" + autoBackupEnabled + ", maxBackups=" + maxBackups);
        } catch (IOException e) {
            System.err.println("Error loading backup settings: " + e.getMessage());
        }
    }
    
    private void saveBackupSettings() {
        var settingsPath = Paths.get(SaveUtil.getSaveLocation(), "settings.json");
        try (var writer = new FileWriter(settingsPath.toFile())) {
            var gson = new GsonBuilder().setPrettyPrinting().create();
            com.google.gson.JsonObject json = new com.google.gson.JsonObject();
            json.addProperty("autoBackupEnabled", autoBackupEnabled);
            json.addProperty("maxBackups", maxBackups);
            if (BackupManager.getLastBackupTime() != null) {
                json.addProperty("lastBackupTime", BackupManager.getLastBackupTime().toString());
            }
            gson.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("Error saving backup settings: " + e.getMessage());
        }
    }
    
    private StatsDialog statsDialog;

    @FXML
    public void openStatsDialog() {
        statsDialog = new StatsDialog(this, () -> {
            Platform.runLater(() -> {
                if (statsDialog != null && statsDialog.getStage().isShowing()) {
                    statsDialog.updateStats(getSelectedCampaign());
                }
            });
        });
        statsDialog.show();
    }

    @FXML
    public void openSettingsDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ResourceLocation.getSettingsDialog()));
            Parent root = loader.load();
            
            SettingsDialogController controller = loader.getController();
            controller.setAutoBackupEnabled(autoBackupEnabled);
            controller.setMaxBackups(maxBackups);
            controller.setOnAutoBackupChanged(enabled -> {
                autoBackupEnabled = enabled;
            });
            controller.setOnMaxBackupsChanged(max -> {
                maxBackups = max;
            });
            controller.setOnSave(v -> {
                saveBackupSettings();
                System.out.println("Settings saved: autoBackup=" + autoBackupEnabled + ", maxBackups=" + maxBackups);
            });
            
            Stage stage = new Stage();
            stage.setTitle("Settings");
            stage.setScene(new javafx.scene.Scene(root));
            stage.getScene().getStylesheets().add(getClass().getResource(ResourceLocation.getStyleSheet()).toExternalForm());
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception e) {
            System.err.println("Error opening settings dialog: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    public void exportAsMarkdown() {
        List<Campaign> allCampaigns = campaignComboBox.getItems();
        if (allCampaigns.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Campaigns");
            alert.setHeaderText("No campaigns to export.");
            alert.setContentText("Create at least one campaign before exporting.");
            alert.showAndWait();
            return;
        }
        
        Stage stage = (Stage) mainBox.getScene().getWindow();
        MarkdownExportDialog dialog = new MarkdownExportDialog(allCampaigns);
        if (!dialog.show(stage)) {
            return; // User cancelled
        }
        
        Map<Campaign, Map<Session, List<Note>>> selectedData = dialog.getSelectedData();
        if (selectedData.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Sessions Selected");
            alert.setHeaderText("No sessions to export.");
            alert.setContentText("Please select at least one session to export.");
            alert.showAndWait();
            return;
        }
        
        String markdown = generateMarkdownMulti(selectedData);
        
        // Build a filename from selected campaign names
        String sanitizedName;
        if (selectedData.size() == 1) {
            sanitizedName = selectedData.keySet().iterator().next().getName().replaceAll("[^a-zA-Z0-9\\s-]", "_");
        } else {
            sanitizedName = "Export_" + selectedData.size() + "_campaigns";
        }
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Campaigns as Markdown");
        fileChooser.setInitialFileName(sanitizedName + ".md");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Markdown Files", "*.md"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }
        
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(markdown);
            System.out.println("Campaigns exported to: " + file.getAbsolutePath());
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Export Failed");
            alert.setHeaderText("Failed to export campaigns.");
            alert.setContentText("Error: " + e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }
    
    private String generateMarkdownMulti(Map<Campaign, Map<Session, List<Note>>> selectedData) {
        StringBuilder sb = new StringBuilder();
        int campaignIndex = 0;
        
        for (Map.Entry<Campaign, Map<Session, List<Note>>> entry : selectedData.entrySet()) {
            Campaign campaign = entry.getKey();
            Map<Session, List<Note>> sessionNotesMap = entry.getValue();
            
            if (campaignIndex > 0) {
                sb.append("---\n\n");
            }
            
            sb.append("# ").append(escapeMarkdown(campaign.getName())).append("\n\n");
            
            int sessionIndex = 0;
            for (Map.Entry<Session, List<Note>> sessEntry : sessionNotesMap.entrySet()) {
                Session session = sessEntry.getKey();
                List<Note> notes = sessEntry.getValue();
                sessionIndex++;
                
                sb.append("## Session ").append(sessionIndex)
                  .append(" - ").append(session.getDateAsString()).append("\n\n");
                
                // If notes is null, use all notes; otherwise use the selected notes
                if (notes == null) {
                    notes = session.getNotes();
                }
                if (notes.isEmpty()) {
                    sb.append("*No notes in this session.*\n\n");
                    continue;
                }
                
                for (Note note : notes) {
                    sb.append("### Note (").append(note.getTimeAsString()).append(")\n\n");
                    
                    String content = note.getContent();
                    if (content.contains("\n")) {
                        sb.append("```\n").append(escapeMarkdown(content)).append("\n```\n\n");
                    } else {
                        sb.append(escapeMarkdown(content)).append("\n\n");
                    }
                    
                    List<Tag> tags = note.getTags();
                    if (!tags.isEmpty()) {
                        sb.append("**Tags:** ");
                        for (int j = 0; j < tags.size(); j++) {
                            sb.append("`").append(tags.get(j).getName()).append("`");
                            if (j < tags.size() - 1) {
                                sb.append(", ");
                            }
                        }
                        sb.append("\n\n");
                    }
                }
            }
            
            campaignIndex++;
        }
        
        return sb.toString();
    }
    
    /**
     * Generates markdown for a single campaign with filtered sessions and notes.
     * Kept for backward compatibility.
     */
    private String generateMarkdown(Campaign campaign, List<Session> sessionsToExport, Map<Session, List<Note>> notesMap) {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(escapeMarkdown(campaign.getName())).append("\n\n");
        
        for (int i = 0; i < sessionsToExport.size(); i++) {
            Session session = sessionsToExport.get(i);
            sb.append("## Session ").append(i + 1)
              .append(" - ").append(session.getDateAsString()).append("\n\n");
            
            List<Note> notes = notesMap.containsKey(session) ? notesMap.get(session) : session.getNotes();
            if (notes == null || notes.isEmpty()) {
                sb.append("*No notes in this session.*\n\n");
                continue;
            }
            
            for (Note note : notes) {
                sb.append("### Note (").append(note.getTimeAsString()).append(")\n\n");
                
                String content = note.getContent();
                if (content.contains("\n")) {
                    sb.append("```\n").append(escapeMarkdown(content)).append("\n```\n\n");
                } else {
                    sb.append(escapeMarkdown(content)).append("\n\n");
                }
                
                List<Tag> tags = note.getTags();
                if (!tags.isEmpty()) {
                    sb.append("**Tags:** ");
                    for (int j = 0; j < tags.size(); j++) {
                        sb.append("`").append(tags.get(j).getName()).append("`");
                        if (j < tags.size() - 1) {
                            sb.append(", ");
                        }
                    }
                    sb.append("\n\n");
                }
            }
        }
        
        return sb.toString();
    }
    
    @FXML
    public void importMarkdown() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Markdown");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Markdown Files", "*.md"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        Stage stage = (Stage) mainBox.getScene().getWindow();
        List<File> files = fileChooser.showOpenMultipleDialog(stage);
        if (files == null || files.isEmpty()) {
            return;
        }
        
        try {
            // Parse all selected files
            List<Campaign> parsedCampaigns = new ArrayList<>();
            for (File file : files) {
                List<String> lines = Files.readAllLines(file.toPath());
                Campaign parsedCampaign = parseMarkdown(lines);
                if (parsedCampaign != null) {
                    parsedCampaigns.add(parsedCampaign);
                }
            }
            
            if (parsedCampaigns.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Import Failed");
                alert.setHeaderText("Invalid Markdown Format");
                alert.setContentText("None of the selected files contain a valid campaign structure.");
                alert.showAndWait();
                return;
            }
            
            MarkdownImportDialog dialog = new MarkdownImportDialog(parsedCampaigns);
            if (!dialog.show(stage)) {
                return; // User cancelled
            }
            
            List<String> chosenNames = dialog.getChosenCampaignNames();
            List<List<Session>> selectedSessionsList = dialog.getSelectedSessionsList();
            
            int importedCount = 0;
            StringBuilder importedNames = new StringBuilder();
            
            for (int i = 0; i < parsedCampaigns.size(); i++) {
                String chosenName = chosenNames.get(i);
                List<Session> selectedSessions = selectedSessionsList.get(i);
                
                if (selectedSessions.isEmpty()) {
                    continue; // Skip campaigns with no sessions selected
                }
                
                // Ensure unique campaign name
                chosenName = ensureUniqueCampaignName(chosenName);
                
                Campaign importedCampaign = new Campaign(chosenName);
                for (Session session : selectedSessions) {
                    importedCampaign.addSession(session);
                }
                
                addCampaign(importedCampaign);
                importedCount++;
                if (importedNames.length() > 0) {
                    importedNames.append(", ");
                }
                importedNames.append("\"").append(importedCampaign.getName()).append("\"");
            }
            
            if (importedCount == 0) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("No Sessions Selected");
                alert.setHeaderText("No sessions to import.");
                alert.setContentText("Please select at least one session to import.");
                alert.showAndWait();
                return;
            }
            
            // Select the last imported campaign
            if (importedCount > 0) {
                Campaign lastImported = campaignComboBox.getItems().get(campaignComboBox.getItems().size() - 1);
                campaignComboBox.getSelectionModel().select(lastImported);
                addSessionsToSessionSelection(lastImported.getSessions());
                if (!lastImported.getSessions().isEmpty()) {
                    sessionComboBox.getSelectionModel().selectLast();
                }
            }
            reloadData();
            
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Import Successful");
            success.setHeaderText("Campaign(s) imported");
            success.setContentText(importedCount + " campaign(s) imported: " + importedNames.toString());
            success.showAndWait();
            
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Import Failed");
            alert.setHeaderText("Failed to import markdown.");
            alert.setContentText("Error: " + e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }
    
    private String ensureUniqueCampaignName(String name) {
        if (name == null || name.isEmpty()) {
            return "Imported Campaign";
        }
        if (!isCampaignNameTaken(name)) {
            return name;
        }
        int suffix = 1;
        while (true) {
            String newName = name + " (" + suffix + ")";
            if (!isCampaignNameTaken(newName)) {
                return newName;
            }
            suffix++;
        }
    }
    
    private boolean isCampaignNameTaken(String name) {
        return campaignComboBox.getItems().stream().anyMatch(c -> c.getName().equalsIgnoreCase(name));
    }
    
    private Campaign parseMarkdown(List<String> lines) {
        String campaignName = null;
        Campaign campaign = null;
        Session currentSession = null;
        StringBuilder noteContent = new StringBuilder();
        boolean inCodeBlock = false;
        List<Tag> currentTags = new ArrayList<>();
        
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            
            // Campaign name (H1)
            if (line.startsWith("# ") && !line.startsWith("## ")) {
                campaignName = unescapeMarkdown(line.substring(2).trim());
                campaign = new Campaign(campaignName);
                continue;
            }
            
            // Session header (H2)
            if (line.startsWith("## ") && !line.startsWith("### ")) {
                // Save previous note if any
                if (currentSession != null && noteContent.length() > 0) {
                    currentSession.addNote(noteContent.toString().trim(), currentTags);
                    noteContent.setLength(0);
                    currentTags.clear();
                }
                
                String sessionText = line.substring(3).trim();
                // Try to parse date from "Session N - Date" format
                Session session = new Session();
                if (sessionText.contains(" - ")) {
                    String datePart = sessionText.split(" - ", 2)[1].trim();
                    try {
                        LocalDateTime sessionTime = LocalDateTime.parse(datePart, DateTimeFormatter.ofPattern("dd MMMM yyyy"));
                        session.setDate(sessionTime);
                    } catch (Exception e) {
                        // Use current time if parsing fails
                    }
                }
                currentSession = session;
                if (campaign != null) {
                    campaign.addSession(session);
                }
                continue;
            }
            
            // Note header (H3)
            if (line.startsWith("### ") && !line.startsWith("#### ")) {
                // Save previous note if any
                if (currentSession != null && noteContent.length() > 0) {
                    currentSession.addNote(noteContent.toString().trim(), currentTags);
                    noteContent.setLength(0);
                    currentTags.clear();
                }
                continue;
            }
            
            // Code block delimiter
            if (line.startsWith("```")) {
                inCodeBlock = !inCodeBlock;
                continue;
            }
            
            // Tags line
            if (line.startsWith("**Tags:**")) {
                String tagsPart = line.substring(9).trim();
                currentTags = parseTags(tagsPart);
                continue;
            }
            
            // Skip empty lines and "No notes" placeholder
            if (line.isEmpty() || line.equals("*No notes in this session.*")) {
                continue;
            }
            
            // Note content
            if (currentSession != null) {
                String contentLine = unescapeMarkdown(line);
                if (inCodeBlock) {
                    if (noteContent.length() > 0) {
                        noteContent.append("\n");
                    }
                    noteContent.append(contentLine);
                } else {
                    if (noteContent.length() > 0) {
                        noteContent.append(" ");
                    }
                    noteContent.append(contentLine);
                }
            }
        }
        
        // Save last note if any
        if (currentSession != null && noteContent.length() > 0) {
            currentSession.addNote(noteContent.toString().trim(), currentTags);
        }
        
        return campaign;
    }
    
    private List<Tag> parseTags(String tagsText) {
        List<Tag> tags = new ArrayList<>();
        // Parse tags wrapped in backticks: `tag1`, `tag2`
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("`([^`]+)`");
        java.util.regex.Matcher matcher = pattern.matcher(tagsText);
        while (matcher.find()) {
            tags.add(new Tag(matcher.group(1)));
        }
        return tags;
    }
    
    private String unescapeMarkdown(String text) {
        if (text == null) return "";
        return text.replace("\\\\", "\\")
                   .replace("\\*", "*")
                   .replace("\\_", "_")
                   .replace("\\`", "`")
                   .replace("\\[", "[")
                   .replace("\\]", "]")
                   .replace("\\(", "(")
                   .replace("\\)", ")")
                   .replace("\\#", "#")
                   .replace("\\+", "+")
                   .replace("\\-", "-")
                   .replace("\\=", "=")
                   .replace("\\>", ">")
                   .replace("\\|", "|")
                   .replace("\\{", "{")
                   .replace("\\}", "}")
                   .replace("\\~", "~")
                   .replace("\\^", "^")
                   .replace("\\&", "&");
    }
    
    private String escapeMarkdown(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("*", "\\*")
                   .replace("_", "\\_")
                   .replace("`", "\\`")
                   .replace("[", "\\[")
                   .replace("]", "\\]")
                   .replace("(", "\\(")
                   .replace(")", "\\)")
                   .replace("#", "\\#")
                   .replace("+", "\\+")
                   .replace("-", "\\-")
                   .replace("=", "\\=")
                   .replace(">", "\\>")
                   .replace("|", "\\|")
                   .replace("{", "\\{")
                   .replace("}", "\\}")
                   .replace("~", "\\~")
                   .replace("^", "\\^")
                   .replace("&", "\\&");
    }
    
}
