package art.merls.sessiontools.util;

import art.merls.sessiontools.ui.NoteBox;
import art.merls.sessiontools.SessionToolsController;
import art.merls.sessiontools.ui.TagToggleButton;
import art.merls.sessiontools.data.Note;
import art.merls.sessiontools.data.Session;
import art.merls.sessiontools.data.Tag;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class NoteManager {
    
    public static <T extends Pane> void load(Session selectedSession, T noteAnchor, SessionToolsController sessionToolsController){
        if (selectedSession == null) return;
        var notes = selectedSession.getNotes();
        noteAnchor.getChildren().clear();
        String searchText = sessionToolsController.getSearchText().trim().toLowerCase();
        for (Note note : notes) {
            if (!sessionToolsController.getSelectedTagsFilter().isEmpty() && !note.hasTag(sessionToolsController.getSelectedTagsFilter())) continue;
            if (!searchText.isEmpty() && !note.getContent().toLowerCase().contains(searchText)) continue;
            new NoteBox<>(note, noteAnchor, sessionToolsController);
        }
    }
    
    public static void create(@NotNull TextField noteInputField, Session selectedSession, List<TagToggleButton> tagToggleButtons, SessionToolsController sessionToolsController){
        if (noteInputField.getText().isEmpty()) return;
        var updatedSession = selectedSession;
        
        if (updatedSession == null) {
            sessionToolsController.createSession();
            updatedSession = sessionToolsController.getSelectedSession();
        }
        
        List<Tag> tags = new ArrayList<>();
        for (var tagToggleButton : tagToggleButtons) {
            if (tagToggleButton.getToggleButton().isSelected()) {
                tags.add(tagToggleButton.getTag());
            }
        }
        
        updatedSession.addNote(noteInputField.getText(), tags);
        
        sessionToolsController.reloadData();
        sessionToolsController.resetTagToggleButtons(tagToggleButtons);
        noteInputField.clear();
    }
    
    
    public static <T extends Pane> void clearNotes(@NotNull T noteParent){
        noteParent.getChildren().clear();
    }
    
    
}
