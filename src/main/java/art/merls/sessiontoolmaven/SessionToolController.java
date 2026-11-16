package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import art.merls.sessiontoolmaven.data.Note;
import art.merls.sessiontoolmaven.data.Session;
import art.merls.sessiontoolmaven.data.Tag;
import art.merls.sessiontoolmaven.generators.powers.PowerDialog;
import art.merls.sessiontoolmaven.generators.powers.SuperPowerGenerator;
import art.merls.sessiontoolmaven.ui.TagToggleButten;
import art.merls.sessiontoolmaven.util.*;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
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
import java.util.List;
import java.util.ResourceBundle;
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
    private Tab selectTab;
    @FXML
    private Tab filterTab;
    @FXML
    private Tab searchTab;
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
    
    public List<Tag> getSelectedTagsFilter(){
        List<Tag> tags = new ArrayList<>();
        for (var tagButten : tagFilterButtons){
            if (!tagButten.getToggleButton().isSelected()) continue;
            tags.add(tagButten.getTag());
        }
        
        return tags;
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
        Path path = Paths.get(SaveUtil.getSaveLocation());
        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        var gson = new GsonBuilder()
                           .registerTypeAdapter(
                                   LocalDateTime.class, (JsonSerializer<LocalDateTime>)
                                                                (src, typeOfSrc, context) -> new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                           .setPrettyPrinting()
                           .create();
        
        try (var writer = new FileWriter(SaveUtil.getSaveFileLocation())) {
            var data = campaignComboBox.getItems();
            gson.toJson(data, writer);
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
        
        var filePath = Paths.get(SaveUtil.getSaveFileLocation());
        if (!Files.exists(filePath)) {
            System.out.println("No save file found.");
            return;
        }
        
        try (var reader = Files.newBufferedReader(filePath)) {
            Type listType = new TypeToken<ArrayList<Campaign>>() {
            }.getType();
            List<Campaign> campaigns = gson.fromJson(reader, listType);
            
            if (campaigns != null) {
                campaignComboBox.getItems().setAll(campaigns);
                System.out.println("Data loaded successfully.");
            }
        } catch (IOException e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
        
        // Load backup settings from a separate settings file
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
        Campaign selectedCampaign = getSelectedCampaign();
        if (selectedCampaign == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Campaign Selected");
            alert.setHeaderText("Please select a campaign first.");
            alert.setContentText("No campaign is currently selected to export.");
            alert.showAndWait();
            return;
        }
        
        String markdown = generateMarkdown(selectedCampaign);
        
        String sanitizedName = selectedCampaign.getName().replaceAll("[^a-zA-Z0-9\\s-]", "_");
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Campaign as Markdown");
        fileChooser.setInitialFileName(sanitizedName + ".md");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Markdown Files", "*.md"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        Stage stage = (Stage) mainBox.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }
        
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(markdown);
            System.out.println("Campaign exported to: " + file.getAbsolutePath());
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Export Failed");
            alert.setHeaderText("Failed to export campaign.");
            alert.setContentText("Error: " + e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }
    
    private String generateMarkdown(Campaign campaign) {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(escapeMarkdown(campaign.getName())).append("\n\n");
        
        for (int i = 0; i < campaign.getSessions().size(); i++) {
            Session session = campaign.getSessions().get(i);
            sb.append("## Session ").append(i + 1)
              .append(" - ").append(session.getDateAsString()).append("\n\n");
            
            List<Note> notes = session.getNotes();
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
        
        return sb.toString();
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
