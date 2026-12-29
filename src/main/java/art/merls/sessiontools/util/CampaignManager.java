package art.merls.sessiontools.util;

import art.merls.sessiontools.SessionToolsController;
import art.merls.sessiontools.data.Campaign;
import art.merls.sessiontools.data.Session;
import art.merls.sessiontools.storage.ResourceLocation;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CampaignManager {
    
    public static void openCreateCampaignDialog(@NotNull SessionToolsController parentController, Parent noteAnchor){
        var fxmlLoader = new FXMLLoader();
        URL url = parentController.getClass().getResource(ResourceLocation.getCampaignDialogFXML());
        fxmlLoader.setLocation(url);
        
        Stage popup = new Stage();
        Parent root;
        try {
            root = fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        var scene = new Scene(root);
        scene.getStylesheets().add(parentController.getClass().getResource(ResourceLocation.getStyleSheet()).toExternalForm());
        
        popup.setUserData(parentController);
        popup.setResizable(false);
        popup.setScene(scene);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(noteAnchor.getScene().getWindow());
        SceneSetupUtil.setAppIcon(popup);
        popup.setTitle("Create Campaign");
        popup.showAndWait();
        parentController.reloadData();
    }
    
    
    public static void editOrCreateDialog(@NotNull SessionToolsController parentController, Parent noteAnchor){
        var fxmlLoader = new FXMLLoader();
        URL url = parentController.getClass().getResource(ResourceLocation.getEditCampaignDialogFXML());
        fxmlLoader.setLocation(url);
        
        Stage popup = new Stage();
        Parent root;
        try {
            root = fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        var scene = new Scene(root);
        scene.getStylesheets().add(parentController.getClass().getResource(ResourceLocation.getStyleSheet()).toExternalForm());
        
        popup.setUserData(parentController);
        popup.setResizable(false);
        popup.setScene(scene);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(noteAnchor.getScene().getWindow());
        SceneSetupUtil.setAppIcon(popup);
        popup.setTitle("Edit Campaign");
        popup.showAndWait();
        parentController.reloadData();
    }
    
    public static void onCampaignSelection(@NotNull SessionToolsController parentController, ComboBox<Session> sessionComboBox){
        parentController.clearSessionSelection();
        Campaign selectedCampaign = parentController.getSelectedCampaign();
        if (selectedCampaign == null) return;
        if (parentController.getSessions(selectedCampaign) == null) return;
        List<Session> sessions = parentController.getSessions(selectedCampaign);
        parentController.addSessionsToSessionSelection(sessions);
        
        sessionComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Session session) {
                return "Session " + sessions.indexOf(session) + " - " + session.getDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            }
            
            @Override
            public Session fromString(String s) {
                return null;
            }
        });
        
        sessionComboBox.getSelectionModel().selectLast();
        
        parentController.reloadData();
    }
    

    
    
}
