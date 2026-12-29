package art.merls.sessiontools.generators.powers;

import art.merls.sessiontools.SessionToolsController;
import art.merls.sessiontools.util.ResourceLocation;
import art.merls.sessiontools.util.SceneSetupUtil;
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


public class PowerDialog {
    
    public static void openPowerDialog(@NotNull SessionToolsController parentController, @NotNull Parent parent){
        
        var popUp = new Stage();
        
        popUp.setWidth(350);
        popUp.setHeight(250);
        
        var vBox = new VBox();
        
        var scene = new Scene(vBox);
        
        popUp.setScene(scene);
        popUp.initModality(Modality.APPLICATION_MODAL);
        popUp.initOwner(parent.getScene().getWindow());
        URL url = parentController.getClass().getResource(ResourceLocation.getStyleSheet());
        assert url != null;
        scene.getStylesheets().add(url.toExternalForm());
        SceneSetupUtil.setAppIcon(popUp);
        popUp.setTitle("Random Power Gen");
        
        vBox.setAlignment(Pos.CENTER);
        vBox.setPadding(new Insets(20, 20, 20, 20));
        vBox.setSpacing(10);
        
        var powerDialogTitle = new Label("Super Power Generator");
        var powerTitleText = new TextField("Press \"New Power\" to get a new Power");
        var powerTitleDescription = new TextField();
        var powerTitleURL = new Hyperlink();
        
        powerDialogTitle.setTextAlignment(TextAlignment.CENTER);
        powerDialogTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 22px;");
        powerTitleText.setEditable(false);
        powerTitleText.setAlignment(Pos.CENTER);
        powerTitleDescription.setEditable(false);
        powerTitleDescription.setAlignment(Pos.CENTER);
        powerTitleURL.setAlignment(Pos.CENTER);
        powerTitleURL.setStyle("-fx-background-radius: 0; -fx-border-radius: 0; -fx-border-color: #555; -fx-text-fill: white; -fx-padding: 5 8 5 8;");
        powerTitleURL.setMaxWidth(Double.MAX_VALUE);
        
        var randomPowerButten = new Button("New Power");
        randomPowerButten.setOnAction(_ -> onClickRandomPowerButten(powerTitleText, powerTitleDescription, powerTitleURL));
        
        vBox.getChildren().addAll(powerDialogTitle, powerTitleText, powerTitleDescription, powerTitleURL, randomPowerButten);
        
        
        popUp.showAndWait();

    }
    
    
    private static void onClickRandomPowerButten(@NotNull TextField titleField, @NotNull TextField DescriptionField, Hyperlink urlField) {
        var powerGenerator = SuperPowerGenerator.getInstance();
        var power = powerGenerator.getRandomPower();
        
        titleField.setText(power.getTitle());
        DescriptionField.setText(power.getDescription());
        urlField.setText(power.getUrl());
        
        urlField.setOnAction(_ -> {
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
