package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.InputEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;

public class CreateCampaignDialogController implements Initializable {
    
    private SessionToolController parentController;
    private List<String> tags;

    @FXML
    private Button createCampaignButton;
    
    @FXML
    private TextField campaignNameInput;
    
    @FXML
    private TextField tagInput;
    

    @FXML
    public void createCampaign() {
        String name = campaignNameInput.getText();
        parentController = (SessionToolController) createCampaignButton.getScene().getWindow().getUserData();
        
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        
        if (!parentController.isCampaignNameIsUnique(name)){
            System.err.println("Error: Campaign name is not unique.");
            return;
        }
        
        if (parentController != null) {
            var campaign = new Campaign(name);
            
            campaign.setTagsFromString(tags);
            
            
            parentController.addCampaign(campaign);
            
            Stage stage = (Stage) createCampaignButton.getScene().getWindow();
            stage.close();
        } else {
            System.err.println("Error: Parent controller not found in Window UserData.");
        }
    }
    
    @FXML
    public void onTagInputChange(InputEvent inputEvent) {
        if (tagInput == null) return;
     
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
        tagInput.setOnKeyTyped(this::onTagInputChange);
    }
    
    
}
