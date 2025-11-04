package art.merls.sessiontoolmaven.data;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Note {
    private LocalDateTime time;
    private String contentText;
    private final List<Tag> noteTags = new ArrayList<>();
    
    public Note(String contentText) {
        this.time = LocalDateTime.now();
        this.contentText = contentText;
    }
    
    public Note(@NotNull JSONObject jsonObject) {
        this.time = LocalDateTime.parse(jsonObject.getString("time"));
        this.contentText = jsonObject.getString("contentText");
        var jsonTags = jsonObject.getJSONArray("noteTags");
        for (int i = 0; i < jsonTags.length(); i++) {
            this.noteTags.add(new Tag(jsonTags.getJSONObject(i)));
        }
    }
    
    public @NotNull JSONObject toJson(){
        var jsonTags = new JSONArray();
       
        for(Tag tag : noteTags) {
            jsonTags.put(tag.toJson());
        }
        
        JSONObject obj = new JSONObject();
        
        obj.put("time", time.toString());
        obj.put("contentText", contentText);
        obj.put("noteTags", jsonTags);
        return obj;
    }
    
    public LocalDateTime getTime() {
        return time;
    }
    
    public String getContentText() {
        return contentText;
    }
    
    public List<Tag> getTags() {
        return noteTags;
    }
    
    public void addTag(Tag tag) {
        this.noteTags.add(tag);
    }
    
    public String getTimeAsString() {
        return getTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
    
    public void removeTag(String tag) {
        this.noteTags.remove(tag);
    }
    
}
