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
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.net.URL;


public class NameGeneratorDialog {
    private final static VBox ROOT = new VBox();
    private final static Scene DIALOG_SCENE = new Scene(ROOT);
    private final static Stage DIALOG_POP_UP = new Stage();
    private final static Label TITLE = new Label("Super Name Generator");
    private final static TextField NAME_TEXT_FIELD = new TextField("Press \"New Name\" to get a new Name");
    private final static TextField SURNAME_TEXT_FIELD = new TextField("Press \"New Name\" to get a new Name");
    private final static Button RANDOM_NAME_BUTTON = new Button("New Name");
    private final static Button RANDOM_SURNAME_BUTTON = new Button("New Surname");
    private final static HBox BUTTON_BOX = new HBox(RANDOM_NAME_BUTTON, RANDOM_SURNAME_BUTTON);
    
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
        
    }
    
    private static void disableEditability() {
        SURNAME_TEXT_FIELD.setEditable(false);
    }
    
    private static void setAlignment() {
        ROOT.setAlignment(Pos.CENTER);
        SURNAME_TEXT_FIELD.setAlignment(Pos.CENTER);
        NAME_TEXT_FIELD.setAlignment(Pos.CENTER);
        BUTTON_BOX.setSpacing(20);
        BUTTON_BOX.setAlignment(Pos.CENTER);
    }
    
    private static void setSpacingAndPadding() {
        ROOT.setPadding(new Insets(20, 20, 20, 20));
        ROOT.setSpacing(10);
    }
    
    private static void setDialogSize() {
        DIALOG_POP_UP.setWidth(350);
        DIALOG_POP_UP.setHeight(250);
    }
    
    public static void openNameGeneratorDialog(@NotNull SessionToolsController parentController, @NotNull Parent parentNode){
        
        if (DIALOG_POP_UP.getOwner() == null) {
            DIALOG_POP_UP.initOwner(parentNode.getScene().getWindow());
            
            setStyles(parentController);
            
            ROOT.getChildren().addAll(TITLE, NAME_TEXT_FIELD, SURNAME_TEXT_FIELD, BUTTON_BOX);
            
        } else {
            resetNameFields();
        }
        
        
        DIALOG_POP_UP.showAndWait();

    }
    
    private static void setStyles(@NotNull SessionToolsController parentController) {
        URL resource = parentController.getClass().getResource(ResourceLocation.getStyleSheet());
        
        assert resource != null;
        TITLE.setStyle("-fx-font-weight: bold; -fx-font-size: 22px;");
        DIALOG_SCENE.getStylesheets().add(resource.toExternalForm());
    }
    
    
    private static void onClickRandomNameButton(ActionEvent actionEvent) {
        //var nameGenerator = SuperNameGenerator.getInstance();
        //var name = nameGenerator.getRandomName();
        
        //setName(name);
    }
    

    
    private static void resetNameFields() {
        SURNAME_TEXT_FIELD.setText("Press \"New Name\" to get a new Name");
        NAME_TEXT_FIELD.setText("Press \"New Name\" to get a new Name");
    }
    
    

}
