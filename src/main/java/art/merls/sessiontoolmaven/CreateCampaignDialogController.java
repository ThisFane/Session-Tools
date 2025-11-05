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
    
    @FXML
    private Button createCampaignButton;
    
    @FXML
    private TextField campaignNameInput;
    
    @FXML
    public void createCampaign(){
        var campaign = new Campaign(campaignNameInput.getText());
        
        JsonHandler.createJson(campaign);
        
        campaignNameInput.clear();
        
        Stage stage = (Stage) createCampaignButton.getScene().getWindow();
        
        
        stage.close();
    }
    
    

    @Override
    public void initialize(URL location, ResourceBundle resources) {
    
    }
}
