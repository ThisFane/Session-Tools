package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class CreateCampaignDialogController implements Initializable {
    
    private SessionToolController parentController;


    @FXML
    private Button createCampaignButton;
    
    @FXML
    private TextField campaignNameInput;
    

    @FXML
    public void createCampaign() {
        String name = campaignNameInput.getText();
        if (name == null || name.trim().isEmpty()) {
            return;
        }

        parentController = (SessionToolController) createCampaignButton.getScene().getWindow().getUserData();
        
        if (parentController != null) {
            var campaign = new Campaign(name);
            parentController.addCampaign(campaign);
            
            Stage stage = (Stage) createCampaignButton.getScene().getWindow();
            stage.close();
        } else {
            System.err.println("Error: Parent controller not found in Window UserData.");
        }
    }
    
    

    @Override
    public void initialize(URL location, ResourceBundle resources) {
    
    }
}
