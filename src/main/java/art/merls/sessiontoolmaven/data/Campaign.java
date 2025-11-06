package art.merls.sessiontoolmaven.data;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Campaign with a name, a list of sessions, and associated tags.
 * This class provides methods to manage the sessions and tags related to the campaign,
 * as well as functionality to serialize and deserialize its data to and from JSON.
 */
public class Campaign {
    private String name;
    private List<Session> sessions;
    private List<Tag> campaignTags;
    
    public Campaign(String name) {
        this.name = name;
        this.sessions = new ArrayList<>();
        this.campaignTags = new ArrayList<>();
    }
    
    public Campaign(@NotNull JSONObject jsonObject) {
        this.name = jsonObject.getString("name");
        this.sessions = new ArrayList<>();
        this.campaignTags = new ArrayList<>();
        var jsonSessions = jsonObject.getJSONArray("sessions");
        for (int i = 0; i < jsonSessions.length(); i++) {
            this.sessions.add(new Session(jsonSessions.getJSONObject(i)));
        }
        var jsonTags = jsonObject.getJSONArray("campaignTags");
        for (int i = 0; i < jsonTags.length(); i++) {
            this.campaignTags.add(new Tag(jsonTags.getJSONObject(i)));
        }
    }
    
    public @NotNull JSONObject toJson(){
        var jsonTags = new JSONArray();
        var jsonSessions = new JSONArray();
        
        for(Session session : sessions) {
            jsonSessions.put(session.toJson());
        }
        
        for(Tag tag : campaignTags) {
            jsonTags.put(tag.toJson());
        }
        
        JSONObject obj = new JSONObject();
        
        obj.put("name", name);
        obj.put("sessions", jsonSessions);
        obj.put("campaignTags", jsonTags);
        return obj;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public List<Session> getSessions() {
        return sessions;
    }
    
    public void addSession(Session session) {
        this.sessions.add(session);
    }
    
    public void updateSession(Session oldSession, Session newSession){
        var index = this.sessions.indexOf(oldSession);
        this.sessions.set(index, newSession);
    }
    
    public void removeSession(Session session) {
        this.sessions.remove(session);
    }
    
    public List<Tag> getCampaignTags() {
        return campaignTags;
    }
    
    public void addCampaignTag(String newTag) {
        campaignTags.add(new Tag(newTag));
    }
    
    public void removeCaptionTag(Tag captionTag) {
        this.campaignTags.remove(captionTag);
    }
    
}
