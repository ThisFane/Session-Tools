package art.merls.sessiontools.generators.powers;

import art.merls.sessiontools.SessionToolsController;
import art.merls.sessiontools.storage.ResourceLocation;
import art.merls.sessiontools.util.SceneSetupUtil;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.apache.commons.lang3.SystemUtils;
import org.jetbrains.annotations.NotNull;

import java.net.URL;


public class PowerGeneratorDialog {
    private final static VBox ROOT = new VBox();
    private final static Scene DIALOG_SCENE = new Scene(ROOT);
    private final static Stage DIALOG_POP_UP = new Stage();
    private final static Label POWER_DIALOG_TITLE = new Label("Super Power Generator");
    private final static TextField POWER_TITLE_TEXT = new TextField("Press \"New Power\" to get a new Power");
    private final static TextField POWER_TITLE_DESCRIPTION = new TextField();
    private final static Hyperlink POWER_TITLE_URL = new Hyperlink();
    private final static Button ANDOM_POWER_BUTTON = new Button("New Power");
    
    
    static {
        setDialogSize();
        
        setSpacingAndPadding();
        
        DIALOG_POP_UP.setTitle("Random Power Gen");
        
        
        DIALOG_POP_UP.setScene(DIALOG_SCENE);
        DIALOG_POP_UP.initModality(Modality.APPLICATION_MODAL);

        
        SceneSetupUtil.setAppIcon(DIALOG_POP_UP);
        
        setAlignment();
        
        disableEditability();
        
        
        ANDOM_POWER_BUTTON.setOnAction(PowerGeneratorDialog::onClickRandomPowerButton);
        
    }
    
    private static void disableEditability() {
        POWER_TITLE_TEXT.setEditable(false);
        POWER_TITLE_DESCRIPTION.setEditable(false);
    }
    
    private static void setAlignment() {
        ROOT.setAlignment(Pos.CENTER);
        POWER_TITLE_TEXT.setAlignment(Pos.CENTER);
        POWER_TITLE_DESCRIPTION.setAlignment(Pos.CENTER);
        POWER_DIALOG_TITLE.setTextAlignment(TextAlignment.CENTER);
        POWER_TITLE_URL.setAlignment(Pos.CENTER);
    }
    
    private static void setSpacingAndPadding() {
        ROOT.setPadding(new Insets(20, 20, 20, 20));
        ROOT.setSpacing(10);
        POWER_TITLE_URL.setMaxWidth(Double.MAX_VALUE);
    }
    
    private static void setDialogSize() {
        DIALOG_POP_UP.setWidth(350);
        DIALOG_POP_UP.setHeight(250);
    }
    
    public static void openPowerGeneratorDialog(@NotNull SessionToolsController parentController, @NotNull Parent parentNode){
        
        if (DIALOG_POP_UP.getOwner() == null) {
            DIALOG_POP_UP.initOwner(parentNode.getScene().getWindow());
            
            setStyles(parentController);
            
            ROOT.getChildren().addAll(POWER_DIALOG_TITLE, POWER_TITLE_TEXT, POWER_TITLE_DESCRIPTION, POWER_TITLE_URL, ANDOM_POWER_BUTTON);
            
        } else {
            resetPowerFields();
        }
        
        
        DIALOG_POP_UP.showAndWait();

    }
    
    private static void setStyles(@NotNull SessionToolsController parentController) {
        URL resource = parentController.getClass().getResource(ResourceLocation.getStyleSheet());
        
        assert resource != null;
        
        DIALOG_SCENE.getStylesheets().add(resource.toExternalForm());
        POWER_TITLE_URL.setStyle("-fx-background-radius: 0; -fx-border-radius: 0; -fx-border-color: #555; -fx-text-fill: white; -fx-padding: 5 8 5 8;");
        POWER_DIALOG_TITLE.setStyle("-fx-font-weight: bold; -fx-font-size: 22px;");
    }
    
    
    private static void onClickRandomPowerButton(ActionEvent actionEvent) {
        var powerGenerator = SuperPowerGenerator.getInstance();
        var power = powerGenerator.getRandomPower();
        
        setPower(power);
        
        openSourceOnClick(power);
    }
    
    private static void setPower(Power power) {
        POWER_TITLE_TEXT.setText(power.getTitle());
        POWER_TITLE_DESCRIPTION.setText(power.getDescription());
        POWER_TITLE_URL.setText(power.getUrl());
    }
    
    private static void resetPowerFields() {
        POWER_TITLE_TEXT.setText("Press \"New Power\" to get a new Power");
        POWER_TITLE_DESCRIPTION.setText("");
        POWER_TITLE_URL.setText("");
    }
    
    private static void openSourceOnClick(Power power) {
        POWER_TITLE_URL.setOnAction(_ -> {
            try {
                var url = power.getUrl();
                
                if (SystemUtils.IS_OS_LINUX) {
                    new ProcessBuilder("xdg-open", url).start();
                } else {
                    var desktop = java.awt.Desktop.getDesktop();
                    
                    if (desktop.isSupported(java.awt.Desktop.Action.BROWSE)) {
                        desktop.browse(new java.net.URI(url));
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
    

}
