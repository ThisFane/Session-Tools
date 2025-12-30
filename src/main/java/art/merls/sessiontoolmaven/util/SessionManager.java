package art.merls.sessiontoolmaven.util;

import art.merls.sessiontoolmaven.SessionToolController;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.Pane;

public class SessionManager {
    
    public static<T extends Pane> void select(ComboBox campaignComboBox, T noteAnchor, SessionToolController controller){
        if (campaignComboBox == null) return;
        if (controller.getSelectedSession() == null) {
            NoteManager.clearNotes(noteAnchor);
            return;
        }
        controller.reloadData();
    }
    
    
}
