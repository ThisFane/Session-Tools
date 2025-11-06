package art.merls.sessiontoolmaven.data;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a session that contains a timestamp, a pool identifier for teams,
 * and a collection of associated notes. This class provides methods for managing
 * the session's properties and serializing its data to JSON.
 */
public class Session {
    private LocalDateTime time;
    private byte teamPool = 1;
    private final List<Note> notes = new ArrayList<>();
    
    public Session() {
        this.time = LocalDateTime.now();
    }
    
    public Session(LocalDateTime time) {
        this.time = time;
    }
    
    public Session(@NotNull JSONObject jsonObject) {
        this.time = LocalDateTime.parse(jsonObject.getString("time"));
        this.teamPool = (byte) jsonObject.getInt("teamPool");
        var jsonNotes = jsonObject.getJSONArray("notes");
        for (int i = 0; i < jsonNotes.length(); i++) {
            this.notes.add(new Note(jsonNotes.getJSONObject(i)));
        }
    }
    
    
    public @NotNull JSONObject toJson(){
        var jsonNotes = new JSONArray();
        
        for(Note note : notes) {
            jsonNotes.put(note.toJson());
        }
        
        JSONObject obj = new JSONObject();
        
        obj.put("time", time.toString());
        obj.put("notes", jsonNotes);
        obj.put("teamPool", teamPool);
        return obj;
    }
    
    public List<Note> getNotes() {
        return notes;
    }
    
    public void addNote(String noteContent) {
        notes.add(new Note(noteContent));
    }
    
    public void removeNote(Note note) {
        this.notes.remove(note);
    }
    
    public byte getTeamPool() {
        return teamPool;
    }
    
    public void setTeamPool(byte teamPool) {
        this.teamPool = teamPool;
    }
    
    public LocalDateTime getDate() {
        return time;
    }
    
    public String getDateAsString() {
        return getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public void setDate(LocalDateTime date) {
        this.time = date;
    }
    
    
}
