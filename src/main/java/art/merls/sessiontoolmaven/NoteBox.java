package art.merls.sessiontoolmaven;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.time.LocalDateTime;
import java.util.List;

public class NoteBox<T extends Pane> {
    private String note = "";
    private String time = LocalDateTime.MIN.toString();
    private List<String> tags;
    
    public NoteBox(String note, String time, List<String> tags, T parant) {
        this.note = note;
        this.time = time;
        this.tags = tags;
        createNoteBox(parant);
    }
    
    
    public void createNoteBox(T parent) {
        VBox container = new VBox(6);
        container.setPadding(new Insets(8, 12, 8, 12));
        container.setMaxWidth(700);
        container.setStyle("-fx-background-color: rgb(190, 190, 190);");
        
        Label noteText = new Label(note);
        noteText.setWrapText(true);
        
        container.getChildren().addAll(noteText, createMetaBox());
        parent.getChildren().add(container);
    }
    
    private HBox createMetaBox() {
        HBox metaBox = new HBox(10);
        metaBox.setAlignment(Pos.CENTER_LEFT);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label timestampLabel = new Label(time);
        timestampLabel.setStyle("-fx-font-size: 10px;");
        
        metaBox.getChildren().addAll(createTagsFlow(), spacer, timestampLabel, createEditButton(),createDeleteButton());
        return metaBox;
    }
    
    private FlowPane createTagsFlow() {
        FlowPane tagsFlow = new FlowPane(5, 5);
        for (String tag : tags) {
            Label tagLabel = new Label("#" + tag);
            tagLabel.setStyle("-fx-padding: 2 6 2 6; -fx-font-size: 10px;");
            tagsFlow.getChildren().add(tagLabel);
        }
        return tagsFlow;
    }
    
    private Button createDeleteButton() {
        Button deleteButton = new Button("\uD83D\uDDD1");
        deleteButton.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-cursor: hand; -fx-padding: 0 5 0 5;");
        deleteButton.setOnAction(e -> System.out.println("Delete button clicked"));
        return deleteButton;
    }
    
    private Button createEditButton() {
        Button editButton = new Button("✎");
        editButton.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-cursor: hand; -fx-padding: 0 5 0 5;");
        editButton.setOnAction(e -> System.out.println("Edit button clicked"));
        return editButton;
    }
    
    
}
