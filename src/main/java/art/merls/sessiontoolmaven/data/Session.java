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
    
    /**
     * Constructs a new Session object and initializes it with the current date and time.
     * The session's timestamp is automatically set to the value returned by {@link LocalDateTime#now()}.
     */
    public Session() {
        this.time = LocalDateTime.now();
    }
    
    
    /**
     * Constructs a new Session object using the specified timestamp.
     *
     * @param time The LocalDateTime object representing the timestamp of the session.
     */
    public Session(LocalDateTime time) {
        this.time = time;
    }
    
    /**
     * Constructs a new Session object using data extracted from the specified JSON object.
     * The JSON object must contain the keys "time", "teamPool", and "notes" with appropriate data types.
     *
     * @param jsonObject The JSONObject containing session data. The JSON object must include:
     *                   - "time": A string representing the session's timestamp, in ISO-8601 format.
     *                   - "teamPool": An integer that will be cast to a byte, representing the team pool identifier.
     *                   - "notes": A JSONArray containing note objects, which will be deserialized into Note instances.
     * @throws org.json.JSONException if the provided JSON object does not contain the required keys
     *         or if the data types are invalid.
     */
    public Session(@NotNull JSONObject jsonObject) {
        this.time = LocalDateTime.parse(jsonObject.getString("time"));
        this.teamPool = (byte) jsonObject.getInt("teamPool");
        var jsonNotes = jsonObject.getJSONArray("notes");
        for (int i = 0; i < jsonNotes.length(); i++) {
            this.notes.add(new Note(jsonNotes.getJSONObject(i)));
        }
    }
    
    
    /**
     * Converts the current Session object to a JSONObject representation.
     * The resulting JSON object includes the session's timestamp, associated notes,
     * and the team pool identifier.
     *
     * @return A JSONObject containing the serialized data of the Session, including:
     *         - "time": A string representing the session's timestamp.
     *         - "notes": A JSONArray containing the serialized Note objects.
     *         - "teamPool": A byte representing the team pool identifier.
     */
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
    
    /**
     * Retrieves the list of notes associated with the session.
     *
     * @return A list of Note objects representing the session's notes.
     */
    public List<Note> getNotes() {
        return notes;
    }
    
    /**
     * Adds a new note with the specified content to the session's list of notes.
     *
     * @param noteContent The content of the note to be added. It must be a non-null string
     *                    representing the text content of the new note.
     */
    public void addNote(String noteContent) {
        notes.add(new Note(noteContent));
    }
    
    /**
     * Removes the specified note from the session's list of notes.
     *
     * @param note The Note object to be removed from the session. The note must
     *             be an existing entry in the session's notes list.
     */
    public void removeNote(Note note) {
        this.notes.remove(note);
    }
    
    /**
     * Retrieves the team pool identifier associated with the session.
     *
     * @return A byte representing the team pool identifier.
     */
    public byte getTeamPool() {
        return teamPool;
    }
    
    
    
    /**
     * Sets the team pool identifier associated with this session.
     *
     * @param teamPool A byte representing the team pool identifier to be assigned.
     */
    public void setTeamPool(byte teamPool) {
        this.teamPool = teamPool;
    }
    
    /**
     * Decrements the team pool value associated with the current session by 1.
     * This method reduces the `teamPool` field, which represents the number of teams
     * or a similar metric associated with the session.
     */
    public void reduceTeamPool() {
        this.teamPool--;
    }
    
    /**
     * Increments the team pool value associated with the current session by 1.
     * This method increases the `teamPool` field, which represents the number of teams
     * or a similar metric associated with the session.
     */
    public void increaseTeamPool() {
        this.teamPool++;
    }
    
    /**
     * Retrieves the timestamp associated with the session.
     *
     * @return A LocalDateTime object representing the session's timestamp.
     */
    public LocalDateTime getDate() {
        return time;
    }
    
    /**
     * Converts the timestamp of the session to a formatted string representation.
     * The format used is "yyyy-MM-dd HH:mm:ss".
     *
     * @return A string representing the session's timestamp in the format "yyyy-MM-dd HH:mm:ss".
     */
    public String getDateAsString() {
        return getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    /**
     * Updates the timestamp of the session to the specified date and time.
     *
     * @param date The LocalDateTime object representing the new timestamp to be assigned.
     */
    public void setDate(LocalDateTime date) {
        this.time = date;
    }
    
    
}
