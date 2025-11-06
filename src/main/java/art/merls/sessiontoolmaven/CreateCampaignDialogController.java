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
    
    /**
     * Creates a new campaign based on user input, processes it, and closes the
     * current dialog stage.
     *
     * This method performs the following actions:
     * - Reads the campaign name from an input text field.
     * - Instantiates a new {@link Campaign} object using the provided name.
     * - Calls {@link JsonHandler#createJson(Campaign)} to serialize the campaign
     *   into a JSON file and store it.
     * - Clears the campaign name input field.
     * - Closes the stage associated with the "Create Campaign" dialog.
     *
     * This method is triggered by an associated GUI action, typically linked
     * to a button click event.
     */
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
