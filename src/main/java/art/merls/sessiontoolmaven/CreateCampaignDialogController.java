package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class CreateCampaignDialogController implements Initializable {
    
    @FXML
    private Button createCampaign;
    
    @FXML
    private TextField campaignName;
    
    @FXML
    public void createCampaign(){
        var campaign = new Campaign(campaignName.getText());
        
        JsonHandler.createJson(campaign);
        
        campaignName.clear();
        Stage stage = (Stage) createCampaign.getScene().getWindow();
        stage.close();
    }
    

    @Override
    public void initialize(URL location, ResourceBundle resources) {
    
    }
}
