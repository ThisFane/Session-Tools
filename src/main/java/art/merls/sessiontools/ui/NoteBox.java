package art.merls.sessiontools.ui;

import art.merls.sessiontools.SessionToolsController;
import art.merls.sessiontools.data.Note;
import art.merls.sessiontools.util.SceneSetupUtil;
import art.merls.sessiontools.util.TextStyle;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static javafx.scene.Node.BASELINE_OFFSET_SAME_AS_HEIGHT;

public class NoteBox<T extends Pane> {
    private final Note note;
    private final String noteContent;
    private final String time;
    private final List<String> tags;
    private final SessionToolsController sessionToolsController;
    private Label symbolCount;
    private TextArea textArea;
    private final List<TagToggleButton> tagToggleButtons = new ArrayList<>();
    
    private static final String boldPattern = "\\*\\*(.+?)\\*\\*";
    private static final String italicPattern = "__(.+?)__";
    private static final String plainPattern  = "([^*_]+)";
    private static final String bigPattern  = "%%(.+?)%%";
    
    public NoteBox(@NotNull Note note, T parant, SessionToolsController controller) {
        this.note = note;
        this.noteContent = note.getContent();
        this.time = note.getTimeAsString();
        this.tags = note.getTagsAsString();
        sessionToolsController = controller;
        createNoteBox(parant);
    }
    
    
    
    public void createNoteBox(@NotNull T parent) {
        VBox container = new VBox(18);
        container.setPadding(new Insets(8, 12, 8, 12));
        
   
        container.setStyle( "-fx-background-color: " + note.getColor() +";");
        
        
        TextFlow noteText = new TextFlow(formatTextInNodes().toArray(new Text[0]));
        VBox.setVgrow(noteText, Priority.SOMETIMES);
        noteText.setMinHeight(BASELINE_OFFSET_SAME_AS_HEIGHT);
        
        
        
        container.getChildren().addAll(noteText, createMetaBox(parent));
        parent.getChildren().add(container);
    }
    
    private @NotNull List<Text> formatTextInNodes(){
        List<Text> notes = new ArrayList<>();
        List<Map.Entry<String, TextStyle>> formattedParts = new ArrayList<>();
     
        var patterns = Pattern.compile(boldPattern + "|" + italicPattern + "|" +  bigPattern  + "|" + plainPattern);
        var matcher = patterns.matcher(noteContent);
        
        processMatcherResults(matcher, formattedParts);
        
        for (var entry : formattedParts) {
            var text = styleTextFromEntry(entry);
            notes.add(text);
        }
        

        return notes;
    }
    
    private static @NotNull Text styleTextFromEntry(Map.@NotNull Entry<String, TextStyle> entry) {
        var text = new Text(entry.getKey());
        switch (entry.getValue()) {
            case TextStyle.BOLD -> text.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-fill: white;");
            case TextStyle.ITALIC -> text.setStyle("-fx-font-style: italic; -fx-font-size: 15px; -fx-fill: white;");
            case TextStyle.BIG -> text.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-fill: white;");
            default -> text.setStyle("-fx-font-size: 14px; -fx-fill: white;");
        }
        return text;
    }
    
    private static void processMatcherResults(@NotNull Matcher matcher, List<Map.Entry<String, TextStyle>> formattedParts) {
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                formattedParts.add(Map.entry(matcher.group(1), TextStyle.BOLD));
            } else if (matcher.group(2) != null) {
                formattedParts.add(Map.entry(matcher.group(2), TextStyle.ITALIC));
            } else if (matcher.group(3) != null){
                formattedParts.add(Map.entry(matcher.group(3), TextStyle.BIG));
            } else {
                formattedParts.add(Map.entry(matcher.group(4), TextStyle.NORMAL));
            }
        }
    }
    
    private @NotNull HBox createMetaBox(T parent) {
        HBox metaBox = new HBox(10);
        
        metaBox.setAlignment(Pos.BASELINE_CENTER);
        
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label timestampLabel = new Label(time);
        timestampLabel.setStyle("-fx-font-size: 10px;");
        
        metaBox.getChildren().addAll(createTagsFlow(), spacer, timestampLabel, createColorChangeButton(), createEditButton(parent) , createDeleteButton());
        return metaBox;
    }
    
    private @NotNull FlowPane createTagsFlow() {
        FlowPane tagsFlow = new FlowPane(5, 5);
        for (String tag : tags) {
            Label tagLabel = new Label("#" + tag);
            HBox textBox = new HBox(tagLabel);
            textBox.setStyle("-fx-background-color: rgba(107, 107, 107, 0.2); -fx-padding: -4 10 1 10; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-style: solid; -fx-border-color: rgba(107, 107, 107, 0.5)");
            tagLabel.setStyle("-fx-padding: 12 0 6 0; -fx-font-size: 11px; -fx-font-style: italic;");
            tagLabel.setTextFill(Color.rgb(90, 90, 90));
            tagsFlow.getChildren().add(textBox);
        }
        return tagsFlow;
    }
    
    private @NotNull Button createDeleteButton() {
        Button deleteButton = new Button("\uD83D\uDDD1");
        deleteButton.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-cursor: hand; -fx-padding: 0 5 0 5;");
        deleteButton.setOnAction(_ -> removeNote(this.note));
        return deleteButton;
    }
    
    private @NotNull Button createEditButton(T parent) {
        Button editButton = new Button("✎");
        editButton.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-cursor: hand; -fx-padding: 0 5 0 5;");
        editButton.setOnAction(_ -> editNoteWindow(parent));
        return editButton;
    }
    
    private @NotNull ColorPicker createColorChangeButton() {
        ColorPicker colorPicker = new ColorPicker(Color.web(note.getColor()));
        colorPicker.setPadding(new Insets(0, 0, 4, 0));
        colorPicker.setPrefWidth(42);
        
        colorPicker.setOnAction(_ -> {
            note.setColor('#' + colorPicker.getValue().toString().substring(2));
            sessionToolsController.reloadData();
        });
        
        return colorPicker;
    }
    
    
    private void removeNote(Note note) {
        sessionToolsController.getSelectedSession().removeNote(note);
        sessionToolsController.reloadData();
    }
    
    
    
    private void editNoteWindow(T parent) {
        Stage stage = new Stage();
        var layout= setUpEditWindowLayout(stage);
        Scene scene = new Scene(layout);
        stage.setWidth(600);
        stage.setHeight(450);
        stage.setTitle("Edit Note");
        scene.getStylesheets().add(getClass().getResource("/art/merls/sessiontools/flat.css").toExternalForm());
        stage.initOwner(parent.getScene().getWindow());
        SceneSetupUtil.setAppIcon(stage);
        stage.setScene(scene);
        stage.show();
    }
    
    private VBox setUpEditWindowLayout(Stage stage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        
        BorderPane borderPane = new BorderPane();
        
        FlowPane tagBox = new FlowPane();
        tagBox.setAlignment(Pos.BASELINE_LEFT);
        tagBox.setHgap(10);
        tagBox.setVgap(10);
        
        borderPane.setBottom(tagBox);
        
        var label = new Label("Edit Note Content:");
        int maxTextLength = 500 - noteContent.length();
        textArea = new TextArea(noteContent.substring(0 , 500 - maxTextLength));
        textArea.setWrapText(true);
        symbolCount = new Label("0/500");
        
        symbolCount.setPadding(new Insets(0, 10, 10, 0));
        symbolCount.setMouseTransparent(true);
        
        var textBoxAndSymbolCount = new StackPane(textArea, symbolCount);
        textBoxAndSymbolCount.setAlignment(Pos.BOTTOM_RIGHT);
        
        
        
        
        Button saveButton = new Button("Save Changes");
        saveButton.setOnAction(_ -> {
            note.updateContent(textArea.getText());
            note.setNoteTags(tagToggleButtons.stream().filter(tagToggleButton -> tagToggleButton.getToggleButton().isSelected()).map(TagToggleButton::getTag).toList());
            sessionToolsController.reloadData();
            stage.close();
        });
        
        
        
        addTagsToElement(tagBox);
        
        TitledPane tagPane = new TitledPane("Tags", tagBox);
        
        Accordion tagAccordion = new Accordion();
        tagAccordion.getPanes().add(tagPane);
        tagAccordion.setPadding(new Insets(5,0,10,0));
        
        
        root.getChildren().addAll(label, textBoxAndSymbolCount, tagAccordion, saveButton);
        
        textArea.textProperty().addListener((_, _, _) -> onContentChanged());
        
        symbolCount.setText(textArea.getText().length() + "/" + 500);
        
        UnaryOperator<TextFormatter.Change> filter = change -> {
            if (change.getControlNewText().length() <= 500) {
                return change;
            }
            return null;
        };
        
        textArea.setTextFormatter(new TextFormatter<>(filter));
        
        
        return root;
    }
    
    
    
    private void onContentChanged(){
        this.symbolCount.setText(textArea.getText().length() + "/500");
    
    }
    
    public void addTagsToElement(FlowPane element){
        ArrayList<TagToggleButton> tags = new ArrayList<>();
        for (var tag : sessionToolsController.getSelectedCampaign().getCampaignTags()){
            tags.add(new TagToggleButton(tag,element));
        }
        
        
        tagToggleButtons.addAll(tags);
        
        for (var tagToggleButton : tagToggleButtons) {
            if (note.getTags().contains(tagToggleButton.getTag())){
                tagToggleButton.getToggleButton().setSelected(true);
            }
        }
        
    }
    
    
}
