package art.merls.sessiontoolmaven;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;

public class EditCampaignDialogController implements Initializable {
    private SessionToolController parentController;
    private List<String> tags;
    private boolean isTagsChanged = false;
    @FXML
    private Button editCampaignButton;
    
    @FXML
    private TextField campaignNameInput;
    
    @FXML
    private TextField tagInput;
    

    public void postInitialize(){
        if (editCampaignButton == null) return;
        
        parentController = (SessionToolController) editCampaignButton.getScene().getWindow().getUserData();
        
        campaignNameInput.setText(parentController.getSelectedCampaign().getName());
        tagInput.setText(parentController.getSelectedCampaign().getCampaignTags().toString().replaceAll("[\\[]|[\\]]", ""));
    }
    
    
    @FXML
    private void editCampaign() {
        String name = campaignNameInput.getText();

        
        
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        
        if (!parentController.isCampaignNameIsUnique(name) & !parentController.getSelectedCampaign().getName().equals(name)){
            System.err.println("Error: Campaign name is not unique.");
            return;
        }
        
        if (parentController != null) {
            
            if (!isTagsChanged) {
                processTagInput();
            }
            
            parentController.getSelectedCampaign().setTagsFromString(tags);
            parentController.getSelectedCampaign().setName(name);
            
            Stage stage = (Stage) editCampaignButton.getScene().getWindow();
            parentController.reloadData();
            stage.close();
        } else {
            System.err.println("Error: Parent controller not found in Window UserData.");
        }
    }
    
    @FXML
    private void processTagInput() {
        if (tagInput == null) return;
        isTagsChanged = true;
        tags.clear();
        tags.addAll(Arrays.stream(tagInput.getText().split(","))
                            .map(String::toLowerCase)
                            .map(tag -> tag.trim().replaceAll("\\s+", " "))
                            .filter(tag -> !tag.isEmpty())
                            .distinct()
                            .toList());
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        tags = new ArrayList<>();
        tagInput.setOnKeyTyped(event ->  processTagInput());
        Platform.runLater(this::postInitialize);
        
    }

    
    
}
