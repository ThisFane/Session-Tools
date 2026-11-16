package art.merls.sessiontoolmaven;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;

public class SettingsDialogController implements Initializable {
    
    @FXML
    private CheckBox autoBackupCheckBox;
    
    @FXML
    private Spinner<Integer> maxBackupsSpinner;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button cancelButton;
    
    private Consumer<Boolean> onAutoBackupChanged;
    private Consumer<Integer> onMaxBackupsChanged;
    private Consumer<Void> onSave;
    
    private boolean autoBackupEnabled = true;
    private int maxBackups = 10;
    
    public void setAutoBackupEnabled(boolean enabled) {
        this.autoBackupEnabled = enabled;
    }
    
    public void setMaxBackups(int max) {
        this.maxBackups = max;
    }
    
    public void setOnAutoBackupChanged(Consumer<Boolean> callback) {
        this.onAutoBackupChanged = callback;
    }
    
    public void setOnMaxBackupsChanged(Consumer<Integer> callback) {
        this.onMaxBackupsChanged = callback;
    }
    
    public void setOnSave(Consumer<Void> callback) {
        this.onSave = callback;
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize spinner
        SpinnerValueFactory<Integer> factory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, maxBackups);
        maxBackupsSpinner.setValueFactory(factory);
        
        // Load current settings
        autoBackupCheckBox.setSelected(autoBackupEnabled);
        maxBackupsSpinner.getValueFactory().setValue(maxBackups);
    }
    
    @FXML
    private void onSave() {
        // Update settings from UI
        autoBackupEnabled = autoBackupCheckBox.isSelected();
        maxBackups = maxBackupsSpinner.getValue();
        
        // Notify callbacks
        if (onAutoBackupChanged != null) {
            onAutoBackupChanged.accept(autoBackupEnabled);
        }
        if (onMaxBackupsChanged != null) {
            onMaxBackupsChanged.accept(maxBackups);
        }
        if (onSave != null) {
            onSave.accept(null);
        }
        
        // Close dialog
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }
    
    @FXML
    private void onCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
}
