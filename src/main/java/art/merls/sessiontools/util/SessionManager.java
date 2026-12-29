package art.merls.sessiontools.util;

import art.merls.sessiontools.SessionToolsController;
import art.merls.sessiontools.data.Session;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.Pane;

public class SessionManager {
    
    public static<T extends Pane> void select(Session selectedSession, ComboBox campaignComboBox, T noteAnchor, SessionToolsController controller){
        if (campaignComboBox == null) return;
        if (selectedSession == null) {
            NoteManager.clearNotes(noteAnchor);
            return;
        }
        controller.reloadData();
    }
    
    
}
