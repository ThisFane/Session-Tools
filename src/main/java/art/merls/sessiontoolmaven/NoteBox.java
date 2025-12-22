package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Note;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.UnaryOperator;

import static javafx.scene.Node.BASELINE_OFFSET_SAME_AS_HEIGHT;

public class NoteBox<T extends Pane> {
    private Note note;
    private String noteContent = "";
    private String time = LocalDateTime.MIN.toString();
    private List<String> tags;
    private SessionToolController sessionToolController;
    private Label symbolCount;
    private TextArea textArea;
    
    public NoteBox(@NotNull Note note, T parant, SessionToolController controller) {
        this.note = note;
        this.noteContent = note.getContent();
        this.time = note.getTimeAsString();
        this.tags = note.getTagsAsString();
        createNoteBox(parant);
        sessionToolController = controller;
    }
    
    
    
    public void createNoteBox(@NotNull T parent) {
        VBox container = new VBox(6);
        container.setPadding(new Insets(8, 12, 8, 12));
        
        container.setStyle("-fx-background-color: rgb(40, 40, 40);");
        Label noteText = new Label(noteContent);
        noteText.setStyle("-fx-font-size: 14px;");
        noteText.setWrapText(true);
        VBox.setVgrow(noteText, Priority.SOMETIMES);
        noteText.setMinHeight(BASELINE_OFFSET_SAME_AS_HEIGHT);
        
        
        
        container.getChildren().addAll(noteText, createMetaBox(parent));
        parent.getChildren().add(container);
    }
    
    private @NotNull HBox createMetaBox(T parent) {
        HBox metaBox = new HBox(10);
        metaBox.setAlignment(Pos.BASELINE_CENTER);
        
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label timestampLabel = new Label(time);
        timestampLabel.setStyle("-fx-font-size: 10px;");
        
        metaBox.getChildren().addAll(createTagsFlow(), spacer, timestampLabel, createEditButton(parent) ,createDeleteButton());
        return metaBox;
    }
    
    private @NotNull FlowPane createTagsFlow() {
        FlowPane tagsFlow = new FlowPane(5, 5);
        for (String tag : tags) {
            Label tagLabel = new Label("#" + tag);
            tagLabel.setStyle("-fx-padding: 12 0 6 0; -fx-font-size: 10px; -fx-font-style: italic;");
            tagLabel.setTextFill(Color.rgb(90, 90, 90));
            tagsFlow.getChildren().add(tagLabel);
        }
        return tagsFlow;
    }
    
    private @NotNull Button createDeleteButton() {
        Button deleteButton = new Button("\uD83D\uDDD1");
        deleteButton.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-cursor: hand; -fx-padding: 0 5 0 5;");
        deleteButton.setOnAction(e -> removeNote(this.note));
        return deleteButton;
    }
    
    private @NotNull Button createEditButton(T parent) {
        Button editButton = new Button("✎");
        editButton.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-cursor: hand; -fx-padding: 0 5 0 5;");
        editButton.setOnAction(e -> editNote(parent));
        return editButton;
    }
    
    private void removeNote(Note note) {
        sessionToolController.getSelectedSession().removeNote(note);
        sessionToolController.reloadData();
    }
    
    private void editNote(T parent) {
        Stage stage = new Stage();
        var layout= setUpEditWindowLayout(stage);
        Scene scene = new Scene(layout);
        stage.setWidth(400);
        stage.setHeight(300);
        stage.setTitle("Edit Note");
        scene.getStylesheets().add(getClass().getResource("flat.css").toExternalForm());
        stage.initOwner(parent.getScene().getWindow());
        stage.setScene(scene);
        stage.show();
        
    }
    
    private VBox setUpEditWindowLayout(Stage stage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        
        var label = new Label("Edit Note Content:");
        textArea = new TextArea(noteContent);
        textArea.setWrapText(true);
        symbolCount = new Label("0/500");
        
        
        Button saveButton = new Button("Save Changes");
        saveButton.setOnAction(e -> {
            note.updateContent(textArea.getText());
            sessionToolController.reloadData();
            stage.close();
        });
        
        
        root.getChildren().addAll(label, textArea, symbolCount, saveButton);
        
        textArea.textProperty().addListener((observable, oldValue, newValue) -> onContentChanged());
        
        symbolCount.setText(textArea.getText().length() + "/" + 500);
        
        
        return root;
    }
    
    private void onContentChanged(){
        this.symbolCount.setText(textArea.getText().length() + "/500");
        if(textArea.getText().length() > 500) {
            
            UnaryOperator<TextFormatter.Change> filter = change -> {
                String newText = change.getControlNewText();
                
                if (newText.length() <= 500) {
                    return change;
                }
                
                int allowed = 500 - (change.getControlText().length()
                                             - (change.getRangeEnd() - change.getRangeStart()));
                
                if (allowed <= 0) {
                    return null;
                }
                
                String trimmed = change.getText().substring(0, allowed);
                change.setText(trimmed);
                change.setRange(change.getRangeStart(), change.getRangeEnd());
                
                return change;
            };
            
            textArea.setTextFormatter(new TextFormatter<>(filter));
        }
    }
    
    
    
    
}
