package art.merls.sessiontools.generators.name;

import art.merls.sessiontools.SessionToolsController;
import art.merls.sessiontools.storage.ResourceLocation;
import art.merls.sessiontools.util.SceneSetupUtil;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.net.URL;


public class NameGeneratorDialog {
    private final static VBox ROOT = new VBox();
    private final static Scene DIALOG_SCENE = new Scene(ROOT);
    private final static Stage DIALOG_POP_UP = new Stage();
    private final static Label TITLE = new Label("Name Generator");
    private final static TextField NAME_TEXT_FIELD = new TextField("\"New Name\" to get a new Name");
    private final static TextField SURNAME_TEXT_FIELD = new TextField("\"New Name\" to get a new Surname");
    private final static Label NAME_LABEL = new Label("Name:");
    private final static Label SURNAME_LABEL = new Label("Surname:");
    private final static Button RANDOM_NAME_BUTTON = new Button("New Name");
    private final static Button RANDOM_SURNAME_BUTTON = new Button("New Surname");
    private static final Button NEW_FULL_NAME_BUTTON = new Button("New Full Name");
    private final static HBox BUTTON_BOX = new HBox(RANDOM_NAME_BUTTON, RANDOM_SURNAME_BUTTON, NEW_FULL_NAME_BUTTON);
    private final static ComboBox<Gender> GENDER_COMBOBOX = new ComboBox<>();
    private final static HBox NAME_AND_GENDER_BOX = new HBox(NAME_LABEL, NAME_TEXT_FIELD, GENDER_COMBOBOX);
    private final static HBox SURNAME_BOX = new HBox(SURNAME_LABEL, SURNAME_TEXT_FIELD);
    private final static NameGenerator nameGenerator = NameGenerator.getInstance();
    
    
    static {
        setDialogSize();
        
        setSpacingAndPadding();
        
        DIALOG_POP_UP.setTitle("Random Name Gen");
        
        
        DIALOG_POP_UP.setScene(DIALOG_SCENE);
        DIALOG_POP_UP.initModality(Modality.APPLICATION_MODAL);

        
        SceneSetupUtil.setAppIcon(DIALOG_POP_UP);
        
        setAlignment();
        
        disableEditability();
        
        
        RANDOM_NAME_BUTTON.setOnAction(NameGeneratorDialog::onClickRandomNameButton);
        RANDOM_SURNAME_BUTTON.setOnAction(NameGeneratorDialog::onClickRandomSurnameButton);
        
        NEW_FULL_NAME_BUTTON.setOnAction(actionEvent -> {
            onClickRandomNameButton(actionEvent);
            onClickRandomSurnameButton(actionEvent);
        });
        
        setupCombobox();
    }
    
    private static void setupCombobox() {
        GENDER_COMBOBOX.getItems().addAll(Gender.values());
        GENDER_COMBOBOX.getSelectionModel().select(Gender.NEUTRAL);
    }
    
    private static void disableEditability() {
        SURNAME_TEXT_FIELD.setEditable(false);
        NAME_TEXT_FIELD.setEditable(false);
    }
    
    private static void setAlignment() {
        ROOT.setAlignment(Pos.CENTER);
        
        TITLE.setAlignment(Pos.CENTER);
        
        NAME_AND_GENDER_BOX.setAlignment(Pos.CENTER);
        SURNAME_BOX.setAlignment(Pos.CENTER);
        BUTTON_BOX.setAlignment(Pos.CENTER);
        
        NAME_TEXT_FIELD.setAlignment(Pos.CENTER);
        SURNAME_TEXT_FIELD.setAlignment(Pos.CENTER);
        
        NAME_AND_GENDER_BOX.setSpacing(10);
        SURNAME_BOX.setSpacing(10);
        BUTTON_BOX.setSpacing(10);
        
        HBox.setHgrow(NAME_TEXT_FIELD, Priority.ALWAYS);
        HBox.setHgrow(SURNAME_TEXT_FIELD, Priority.ALWAYS);
    }
    
    private static void setSpacingAndPadding() {
        ROOT.setPadding(new Insets(20, 20, 20, 20));
        ROOT.setSpacing(20);
    }
    
    private static void setDialogSize() {
        DIALOG_POP_UP.setWidth(450);
        DIALOG_POP_UP.setHeight(250);
        
        NAME_LABEL.setMinWidth(60);
        SURNAME_LABEL.setMinWidth(60);
        
        GENDER_COMBOBOX.setPrefWidth(100);
        
        NAME_TEXT_FIELD.setMaxWidth(Double.MAX_VALUE);
        SURNAME_TEXT_FIELD.setMaxWidth(Double.MAX_VALUE);
        
        NAME_AND_GENDER_BOX.setMaxWidth(Double.MAX_VALUE);
        SURNAME_BOX.setMaxWidth(Double.MAX_VALUE);
    }
    
    public static void openNameGeneratorDialog(@NotNull Parent parentNode){
        
        if (DIALOG_POP_UP.getOwner() == null) {
            DIALOG_POP_UP.initOwner(parentNode.getScene().getWindow());
            
            setStyles();
            
            ROOT.getChildren().addAll(TITLE, NAME_AND_GENDER_BOX, SURNAME_BOX, BUTTON_BOX);
            
        } else {
            resetNameFields();
        }
        
        
        DIALOG_POP_UP.showAndWait();

    }
    
    private static void setStyles() {
        URL resource = SessionToolsController.class.getResource(ResourceLocation.getStyleSheet());
        
        assert resource != null;
        TITLE.setStyle("-fx-font-weight: bold; -fx-font-size: 22px;");
        DIALOG_SCENE.getStylesheets().add(resource.toExternalForm());
    }
    
    
    private static void onClickRandomNameButton(ActionEvent actionEvent) {
        var name = nameGenerator.getRandomName(GENDER_COMBOBOX.getSelectionModel().getSelectedItem());
        
        setName(name);
    }
    
    private static void onClickRandomSurnameButton(ActionEvent actionEvent) {
        var surname = nameGenerator.getRandomSurname();
        
        setSurname(surname);
    }
    
    private static void setName(NameEntry name) {
        NAME_TEXT_FIELD.setText(name.getName());
    }
    
    private static void setSurname(SurnameEntry surname) {
        SURNAME_TEXT_FIELD.setText(surname.getName());
    }
    
    private static void resetNameFields() {
        SURNAME_TEXT_FIELD.setText("\"New Name\" to get a new Name");
        NAME_TEXT_FIELD.setText("\"New Name\" to get a new Surname");
    }
    
    

}
