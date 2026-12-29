package art.merls.sessiontools.util;

import art.merls.sessiontools.data.Campaign;
import art.merls.sessiontools.data.Note;
import art.merls.sessiontools.data.Session;
import art.merls.sessiontools.storage.ResourceLocation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Modal dialog for selecting which campaigns, sessions, and notes to export to markdown.
 * Supports multi-campaign selection with expandable campaign → session → note hierarchy.
 * Uses programmatic JavaFX UI styled to match the existing dark theme.
 */
public class MarkdownExportDialog {

    private final List<Campaign> campaigns;
    // campaign -> (session -> selected notes, null/empty means all notes)
    private final Map<Campaign, Map<Session, List<Note>>> selectedData = new HashMap<>();
    private final List<CheckBox> campaignCheckboxes = new ArrayList<>();
    private final Map<CheckBox, VBox> campaignContainers = new HashMap<>();
    private boolean confirmed = false;

    public MarkdownExportDialog(List<Campaign> campaigns) {
        this.campaigns = campaigns;
    }

    /**
     * Shows the dialog modally and returns true if the user confirmed.
     * After confirmation, use getSelectedData() to retrieve results.
     */
    public boolean show(Stage ownerStage) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(ownerStage);
        dialog.setTitle("Export as Markdown — Select Campaigns, Sessions & Notes");

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #1e1e1e; -fx-text-fill: white;");

        Label titleLabel = new Label("Select campaigns, sessions, and notes to export:");
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");

        VBox campaignsBox = new VBox(10);
        ScrollPane scrollPane = new ScrollPane(campaignsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #1e1e1e; -fx-border-color: #555;");
        scrollPane.setMaxHeight(450);

        for (Campaign campaign : campaigns) {
            VBox campaignSection = buildCampaignSection(campaign);
            campaignsBox.getChildren().add(campaignSection);
        }

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button selectAllBtn = new Button("Select All");
        selectAllBtn.setOnAction(e -> toggleAll(true));
        Button deselectAllBtn = new Button("Deselect All");
        deselectAllBtn.setOnAction(e -> toggleAll(false));

        buttonBox.getChildren().addAll(selectAllBtn, deselectAllBtn);

        HBox actionBox = new HBox(10);
        actionBox.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());
        Button exportBtn = new Button("Export");
        exportBtn.setStyle("-fx-background-color: #7b3fe4;");
        exportBtn.setOnAction(e -> {
            collectSelections();
            confirmed = true;
            dialog.close();
        });

        actionBox.getChildren().addAll(cancelBtn, exportBtn);

        root.getChildren().addAll(titleLabel, scrollPane, buttonBox, actionBox);

        Scene scene = new Scene(root, 600, 550);
        scene.getStylesheets().add(getClass().getResource("/art/merls/sessiontools/" + ResourceLocation.getStyleSheet()).toExternalForm());
        dialog.setScene(scene);
        dialog.setMinWidth(500);
        dialog.setMinHeight(350);
        dialog.showAndWait();

        return confirmed;
    }

    private VBox buildCampaignSection(Campaign campaign) {
        VBox section = new VBox(4);
        section.setPadding(new Insets(5));
        section.setStyle("-fx-background-color: #252525; -fx-border-color: #444; -fx-border-width: 1;");

        CheckBox campaignCheckbox = new CheckBox(campaign.getName());
        campaignCheckbox.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
        campaignCheckboxes.add(campaignCheckbox);

        VBox sessionsBox = new VBox(6);
        sessionsBox.setPadding(new Insets(5, 0, 0, 25));

        List<Session> sessions = campaign.getSessions();
        if (sessions.isEmpty()) {
            Label noSessionsLabel = new Label("(No sessions)");
            noSessionsLabel.setStyle("-fx-text-fill: #888; -fx-font-style: italic;");
            sessionsBox.getChildren().add(noSessionsLabel);
        } else {
            for (int i = 0; i < sessions.size(); i++) {
                Session session = sessions.get(i);
                VBox sessionSection = buildSessionSection(session, i + 1);
                sessionsBox.getChildren().add(sessionSection);
            }
        }

        campaignContainers.put(campaignCheckbox, sessionsBox);

        campaignCheckbox.setOnAction(e -> {
            boolean selected = campaignCheckbox.isSelected();
            for (int i = 0; i < sessionsBox.getChildren().size(); i++) {
                Object child = sessionsBox.getChildren().get(i);
                if (child instanceof VBox sessionVBox) {
                    // Toggle the session checkbox and all its notes
                    for (int j = 0; j < sessionVBox.getChildren().size(); j++) {
                        Object sChild = sessionVBox.getChildren().get(j);
                        if (sChild instanceof CheckBox sCb) {
                            sCb.setSelected(selected);
                            // Toggle note checkboxes
                            if (j + 1 < sessionVBox.getChildren().size()) {
                                Object notesObj = sessionVBox.getChildren().get(j + 1);
                                if (notesObj instanceof VBox notesBox) {
                                    for (int k = 0; k < notesBox.getChildren().size(); k++) {
                                        Object nChild = notesBox.getChildren().get(k);
                                        if (nChild instanceof CheckBox nCb) {
                                            nCb.setSelected(selected);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        });

        section.getChildren().addAll(campaignCheckbox, sessionsBox);
        return section;
    }

    private VBox buildSessionSection(Session session, int index) {
        VBox section = new VBox(3);
        section.setPadding(new Insets(3, 0, 0, 0));

        CheckBox sessionCheckbox = new CheckBox("Session " + index + " — " + session.getDateAsString());
        sessionCheckbox.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        VBox notesBox = new VBox(2);
        notesBox.setPadding(new Insets(3, 0, 0, 20));

        List<Note> notes = session.getNotes();
        if (notes.isEmpty()) {
            Label noNotesLabel = new Label("(No notes)");
            noNotesLabel.setStyle("-fx-text-fill: #888; -fx-font-style: italic;");
            notesBox.getChildren().add(noNotesLabel);
        } else {
            for (Note note : notes) {
                String preview = note.getContent();
                if (preview.length() > 60) {
                    preview = preview.substring(0, 60) + "...";
                }
                CheckBox noteCheckbox = new CheckBox(note.getTimeAsString() + " — " + preview);
                noteCheckbox.setStyle("-fx-text-fill: white;");
                notesBox.getChildren().add(noteCheckbox);
            }
        }

        sessionCheckbox.setOnAction(e -> {
            boolean selected = sessionCheckbox.isSelected();
            for (int i = 0; i < notesBox.getChildren().size(); i++) {
                Object child = notesBox.getChildren().get(i);
                if (child instanceof CheckBox) {
                    ((CheckBox) child).setSelected(selected);
                }
            }
        });

        section.getChildren().addAll(sessionCheckbox, notesBox);
        return section;
    }

    private void toggleAll(boolean select) {
        for (CheckBox cb : campaignCheckboxes) {
            cb.setSelected(select);
            VBox sessionsBox = campaignContainers.get(cb);
            if (sessionsBox != null) {
                for (int i = 0; i < sessionsBox.getChildren().size(); i++) {
                    Object child = sessionsBox.getChildren().get(i);
                    if (child instanceof VBox sessionVBox) {
                        for (int j = 0; j < sessionVBox.getChildren().size(); j++) {
                            Object sChild = sessionVBox.getChildren().get(j);
                            if (sChild instanceof CheckBox) {
                                ((CheckBox) sChild).setSelected(select);
                            }
                            if (j + 1 < sessionVBox.getChildren().size()) {
                                Object notesObj = sessionVBox.getChildren().get(j + 1);
                                if (notesObj instanceof VBox notesBox) {
                                    for (int k = 0; k < notesBox.getChildren().size(); k++) {
                                        Object nChild = notesBox.getChildren().get(k);
                                        if (nChild instanceof CheckBox) {
                                            ((CheckBox) nChild).setSelected(select);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void collectSelections() {
        selectedData.clear();

        for (int c = 0; c < campaignCheckboxes.size(); c++) {
            CheckBox campaignCb = campaignCheckboxes.get(c);
            Campaign campaign = campaigns.get(c);
            VBox sessionsBox = campaignContainers.get(campaignCb);

            if (!campaignCb.isSelected()) continue;

            Map<Session, List<Note>> sessionMap = new HashMap<>();

            if (sessionsBox != null) {
                for (int i = 0; i < sessionsBox.getChildren().size(); i++) {
                    Object child = sessionsBox.getChildren().get(i);
                    if (!(child instanceof VBox sessionVBox)) continue;

                    // First child is the session checkbox, second is the notes box
                    if (sessionVBox.getChildren().isEmpty()) continue;
                    Object sessionCbObj = sessionVBox.getChildren().get(0);
                    if (!(sessionCbObj instanceof CheckBox sessionCb)) continue;

                    if (!sessionCb.isSelected()) continue;

                    // Find the corresponding session in the campaign
                    Session session = null;
                    List<Session> campaignSessions = campaign.getSessions();
                    // Count session checkboxes to find the index
                    int sessionIndex = 0;
                    boolean found = false;
                    for (int k = 0; k < sessionsBox.getChildren().size() && !found; k++) {
                        Object sChild = sessionsBox.getChildren().get(k);
                        if (sChild instanceof VBox svb && !svb.getChildren().isEmpty() && svb.getChildren().get(0) instanceof CheckBox) {
                            if (svb == sessionVBox) {
                                if (sessionIndex < campaignSessions.size()) {
                                    session = campaignSessions.get(sessionIndex);
                                    found = true;
                                }
                            } else {
                                sessionIndex++;
                            }
                        }
                    }

                    if (session == null) continue;

                    // Collect selected notes
                    List<Note> selectedNotes = new ArrayList<>();
                    if (sessionVBox.getChildren().size() > 1) {
                        Object notesObj = sessionVBox.getChildren().get(1);
                        if (notesObj instanceof VBox notesBox) {
                            for (int j = 0; j < notesBox.getChildren().size(); j++) {
                                Object nChild = notesBox.getChildren().get(j);
                                if (nChild instanceof CheckBox && ((CheckBox) nChild).isSelected()) {
                                    int noteIndex = 0;
                                    for (Object nc : notesBox.getChildren()) {
                                        if (nc instanceof CheckBox) {
                                            if (nc == nChild && noteIndex < session.getNotes().size()) {
                                                selectedNotes.add(session.getNotes().get(noteIndex));
                                            }
                                            noteIndex++;
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!selectedNotes.isEmpty()) {
                        sessionMap.put(session, selectedNotes);
                    } else {
                        // Session selected but no specific notes — export all notes
                        sessionMap.put(session, null);
                    }
                }
            }

            if (!sessionMap.isEmpty()) {
                selectedData.put(campaign, sessionMap);
            }
        }
    }

    /**
     * Returns a map of selected campaigns to their selected sessions and notes.
     * For each campaign: Map&lt;Session, List&lt;Note&gt;&gt; where null/empty List means all notes.
     */
    public Map<Campaign, Map<Session, List<Note>>> getSelectedData() {
        return selectedData;
    }
}
