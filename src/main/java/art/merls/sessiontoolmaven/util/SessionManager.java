package art.merls.sessiontoolmaven.util;

import art.merls.sessiontoolmaven.SessionToolController;
import art.merls.sessiontoolmaven.data.Session;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.Pane;

public class SessionManager {
    
    public static<T extends Pane> void select(Session selectedSession, ComboBox campaignComboBox, T noteAnchor, SessionToolController controller){
        if (campaignComboBox == null) return;
        if (selectedSession == null) {
            NoteManager.clearNotes(noteAnchor);
            return;
        }
        controller.reloadData();
    }
    
    
}
