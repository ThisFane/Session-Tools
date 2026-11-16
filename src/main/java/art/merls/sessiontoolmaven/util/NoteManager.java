package art.merls.sessiontoolmaven.util;

import art.merls.sessiontoolmaven.ui.NoteBox;
import art.merls.sessiontoolmaven.SessionToolController;
import art.merls.sessiontoolmaven.ui.TagToggleButten;
import art.merls.sessiontoolmaven.data.Note;
import art.merls.sessiontoolmaven.data.Session;
import art.merls.sessiontoolmaven.data.Tag;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class NoteManager {
    
    public static <T extends Pane> void load(Session selectedSession, T noteAnchor, SessionToolController sessionToolController){
        if (selectedSession == null) return;
        var notes = selectedSession.getNotes();
        noteAnchor.getChildren().clear();
        String searchText = sessionToolController.getSearchText().trim().toLowerCase();
        for (Note note : notes) {
            if (!sessionToolController.getSelectedTagsFilter().isEmpty() && !note.hasTag(sessionToolController.getSelectedTagsFilter())) continue;
            if (!searchText.isEmpty() && !note.getContent().toLowerCase().contains(searchText)) continue;
            new NoteBox<>(note, noteAnchor, sessionToolController);
        }
    }
    
    public static void create(@NotNull TextField noteInputField, Session selectedSession, List<TagToggleButten> tagToggleButtons, SessionToolController sessionToolController){
        if (noteInputField.getText().isEmpty()) return;
        var updatedSession = selectedSession;
        
        if (updatedSession == null) {
            sessionToolController.createSession();
            updatedSession = sessionToolController.getSelectedSession();
        }
        
        List<Tag> tags = new ArrayList<>();
        for (var tagToggleButton : tagToggleButtons) {
            if (tagToggleButton.getToggleButton().isSelected()) {
                tags.add(tagToggleButton.getTag());
            }
        }
        
        updatedSession.addNote(noteInputField.getText(), tags);
        
        sessionToolController.reloadData();
        sessionToolController.resetTagToggleButtons(tagToggleButtons);
        noteInputField.clear();
    }
    
    
    public static <T extends Pane> void clearNotes(@NotNull T noteParent){
        noteParent.getChildren().clear();
    }
    
    
}
