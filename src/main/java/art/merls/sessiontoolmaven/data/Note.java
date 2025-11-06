package art.merls.sessiontoolmaven.data;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Note containing a timestamp, content, and associated tags.
 * Provides methods for managing tags, serializing to JSON, and retrieving note data.
 */
public class Note {
    private LocalDateTime time;
    private String content;
    private final List<Tag> noteTags = new ArrayList<>();
    
    /**
     * Creates a new Note instance with the specified content text.
     * Automatically assigns the current timestamp to the note.
     *
     * @param contentText The content of the note to be created.
     */
    public Note(String contentText) {
        this.time = LocalDateTime.now();
        this.content = contentText;
    }
    
    
    /**
     * Constructs a new Note instance from a specified JSONObject.
     * The JSONObject must contain a "time" property formatted as a valid
     * LocalDateTime string, a "contentText" property as a String,
     * and a "noteTags" property as a JSONArray of tag objects.
     *
     * @param jsonObject The JSON object containing the data for initializing the Note.
     *                   It requires the following keys:
     *                   - "time": A string representing the timestamp in LocalDateTime format.
     *                   - "contentText": A string representing the content of the note.
     *                   - "noteTags": A JSONArray containing tag data as JSON objects.
     * @throws org.json.JSONException if any required key is missing or invalid.
     */
    public Note(@NotNull JSONObject jsonObject) {
        this.time = LocalDateTime.parse(jsonObject.getString("time"));
        this.content = jsonObject.getString("contentText");
        var jsonTags = jsonObject.getJSONArray("noteTags");
        for (int i = 0; i < jsonTags.length(); i++) {
            this.noteTags.add(new Tag(jsonTags.getJSONObject(i)));
        }
    }
    
    /**
     * Converts the current Note object to a JSONObject representation.
     * The resulting JSON object includes the timestamp, content text,
     * and serialized tags associated with the Note.
     *
     * @return A JSONObject containing the serialized data of the Note, including:
     *         - "time": A string representing the timestamp of the Note.
     *         - "contentText": A string for the content of the Note.
     *         - "noteTags": A JSONArray of serialized Tag objects.
     */
    public @NotNull JSONObject toJson(){
        var jsonTags = new JSONArray();
       
        for(Tag tag : noteTags) {
            jsonTags.put(tag.toJson());
        }
        
        JSONObject obj = new JSONObject();
        
        obj.put("time", time.toString());
        obj.put("contentText", content);
        obj.put("noteTags", jsonTags);
        return obj;
    }
    
    /**
     * Retrieves the time associated with the Note.
     *
     * @return The time of the Note as a LocalDateTime object.
     */
    public LocalDateTime getTime() {
        return time;
    }
    
    /**
     * Retrieves the content of the note.
     *
     * @return The content of the note as a String.
     */
    public String getContent() {
        return content;
    }
    
    /**
     * Retrieves the list of tags associated with this note.
     *
     * @return A list of Tag objects representing the tags of the note.
     */
    public List<Tag> getTags() {
        return noteTags;
    }
    
    /**
     * Adds a Tag object to the list of tags associated with the note.
     *
     * @param tag The Tag object to be added to the note.
     */
    public void addTag(Tag tag) {
        this.noteTags.add(tag);
    }
    
    /**
     * Formats the time associated with the Note into a string representation
     * using the "HH:mm:ss" pattern.
     *
     * @return A string representing the time of the Note in "HH:mm:ss" format.
     */
    public String getTimeAsString() {
        return getTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
    
    /**
     * Removes a specified tag from the list of tags associated with the note.
     *
     * @param tag The name of the tag to be removed from the note's tags.
     */
    public void removeTag(String tag) {
        this.noteTags.remove(tag);
    }
    
}
