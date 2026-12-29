package art.merls.sessiontools.util;

import art.merls.sessiontools.data.Campaign;
import art.merls.sessiontools.data.Session;
import art.merls.sessiontools.storage.ResourceLocation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Modal dialog for importing markdown — supports multiple campaigns, each with its own
 * rename field and session checkboxes.
 * Uses programmatic JavaFX UI styled to match the existing dark theme.
 */
public class MarkdownImportDialog {

    private final List<Campaign> parsedCampaigns;
    private final List<TextField> nameFields = new ArrayList<>();
    private final List<List<CheckBox>> campaignSessionCheckboxes = new ArrayList<>();
    private final List<CheckBox> allSessionCheckboxes = new ArrayList<>();
    private boolean confirmed = false;

    public MarkdownImportDialog(List<Campaign> parsedCampaigns) {
        this.parsedCampaigns = parsedCampaigns;
    }

    /**
     * Shows the dialog modally. After confirmation, use getChosenCampaignNames() and getSelectedSessionsList() to retrieve results.
     * @return true if the user confirmed, false if cancelled.
     */
    public boolean show(Stage ownerStage) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(ownerStage);
        dialog.setTitle("Import Markdown — Preview & Select");

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #1e1e1e; -fx-text-fill: white;");

        Label titleLabel = new Label("Import campaigns from markdown:");
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");

        VBox campaignsBox = new VBox(12);
        ScrollPane scrollPane = new ScrollPane(campaignsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #1e1e1e; -fx-border-color: #555;");
        scrollPane.setMaxHeight(400);

        for (Campaign campaign : parsedCampaigns) {
            VBox campaignSection = buildCampaignSection(campaign);
            campaignsBox.getChildren().add(campaignSection);
        }

        // Select All / Deselect All buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button selectAllBtn = new Button("Select All");
        selectAllBtn.setOnAction(e -> allSessionCheckboxes.forEach(cb -> cb.setSelected(true)));
        Button deselectAllBtn = new Button("Deselect All");
        deselectAllBtn.setOnAction(e -> allSessionCheckboxes.forEach(cb -> cb.setSelected(false)));

        buttonBox.getChildren().addAll(selectAllBtn, deselectAllBtn);

        // Action buttons
        HBox actionBox = new HBox(10);
        actionBox.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());
        Button importBtn = new Button("Import");
        importBtn.setStyle("-fx-background-color: #7b3fe4;");
        importBtn.setOnAction(e -> {
            confirmed = true;
            dialog.close();
        });

        actionBox.getChildren().addAll(cancelBtn, importBtn);

        root.getChildren().addAll(titleLabel, scrollPane, buttonBox, actionBox);

        Scene scene = new Scene(root, 600, 500);
        scene.getStylesheets().add(getClass().getResource("/art/merls/sessiontools/" + ResourceLocation.getStyleSheet()).toExternalForm());
        dialog.setScene(scene);
        dialog.setMinWidth(500);
        dialog.setMinHeight(350);
        dialog.showAndWait();

        return confirmed;
    }

    private VBox buildCampaignSection(Campaign campaign) {
        VBox section = new VBox(6);
        section.setPadding(new Insets(8));
        section.setStyle("-fx-background-color: #252525; -fx-border-color: #444; -fx-border-width: 1;");

        // Campaign name field
        HBox nameBox = new HBox(8);
        Label nameLabel = new Label("Name:");
        nameLabel.setStyle("-fx-text-fill: white; -fx-alignment: CENTER_RIGHT;");
        nameLabel.setMinWidth(50);
        TextField nameField = new TextField(campaign.getName());
        nameField.setStyle("-fx-background-color: #2b2b2b; -fx-border-color: #555; -fx-text-fill: white;");
        nameFields.add(nameField);
        nameBox.getChildren().addAll(nameLabel, nameField);

        // Sessions list
        Label sessionsLabel = new Label("Sessions for \"" + campaign.getName() + "\":");
        sessionsLabel.setStyle("-fx-text-fill: #aaa; -fx-font-size: 11px;");

        VBox sessionsBox = new VBox(4);

        List<Session> sessions = campaign.getSessions();
        List<CheckBox> sessionCbs = new ArrayList<>();
        for (int i = 0; i < sessions.size(); i++) {
            Session session = sessions.get(i);
            CheckBox cb = new CheckBox("Session " + (i + 1) + " — " + session.getDateAsString() + " (" + session.getNotes().size() + " notes)");
            cb.setStyle("-fx-text-fill: white;");
            cb.setSelected(true);
            sessionCbs.add(cb);
            allSessionCheckboxes.add(cb);
            sessionsBox.getChildren().add(cb);
        }
        campaignSessionCheckboxes.add(sessionCbs);

        section.getChildren().addAll(nameBox, sessionsLabel, sessionsBox);
        return section;
    }

    /**
     * Returns the campaign names entered by the user (one per parsed campaign).
     */
    public List<String> getChosenCampaignNames() {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < nameFields.size(); i++) {
            String name = nameFields.get(i).getText().trim();
            if (name.isEmpty()) {
                name = parsedCampaigns.get(i).getName();
            }
            names.add(name);
        }
        return names;
    }

    /**
     * Returns a list of selected sessions for each campaign, in the same order as the parsed campaigns.
     */
    public List<List<Session>> getSelectedSessionsList() {
        List<List<Session>> result = new ArrayList<>();
        for (int c = 0; c < campaignSessionCheckboxes.size(); c++) {
            List<CheckBox> cbs = campaignSessionCheckboxes.get(c);
            List<Session> sessions = parsedCampaigns.get(c).getSessions();
            List<Session> selected = new ArrayList<>();
            for (int i = 0; i < cbs.size(); i++) {
                if (cbs.get(i).isSelected() && i < sessions.size()) {
                    selected.add(sessions.get(i));
                }
            }
            result.add(selected);
        }
        return result;
    }
}
