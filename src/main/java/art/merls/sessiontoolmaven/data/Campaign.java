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
    
    /**
     * Constructs a new Campaign with a name. Initializes empty lists
     * for sessions and campaign tags.
     *
     * @param name The name of the campaign to be created.
     */
    public Campaign(String name) {
        this.name = name;
        this.sessions = new ArrayList<>();
        this.campaignTags = new ArrayList<>();
    }
    
    /**
     * Constructs a new Campaign instance from a JSONObject. The JSON object
     * must contain "name", "sessions", and "campaignTags" properties. The "name"
     * property should be a string representing the campaign name. The "sessions"
     * property should be a JSON array, where each element is a session object.
     * The "campaignTags" property should be a JSON array, where each element is
     * a tag object.
     *
     * @param jsonObject The JSONObject containing the data for the campaign.
     *                   It must include "name" (String), "sessions" (JSONArray),
     *                   and "campaignTags" (JSONArray).
     * @throws org.json.JSONException if the required fields are missing or invalid.
     */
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
    
    /**
     * Converts the current Campaign object to a JSONObject representation.
     * The serialized JSON object includes the "name" property, a JSONArray
     * representation of "sessions", and a JSONArray representation of "campaignTags".
     *
     * @return A JSONObject containing the serialized data of the Campaign,
     *         including the "name", "sessions", and "campaignTags" properties.
     */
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
    
    /**
     * Retrieves the name of the campaign.
     *
     * @return The name associated with this campaign.
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the name of the campaign.
     *
     * @param name The name to be assigned to the campaign.
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Retrieves the list of sessions associated with the campaign.
     *
     * @return A list containing {@link Session} objects tied to the campaign.
     */
    public List<Session> getSessions() {
        return sessions;
    }
    
    /**
     * Adds a session to the list of sessions associated with the campaign.
     *
     * @param session The {@link Session} object to add to the campaign's list of sessions.
     */
    public void addSession(Session session) {
        this.sessions.add(session);
    }
    
    /**
     * Updates a session in the campaign by replacing an existing session with a new session.
     * If the specified old session exists in the list of sessions, it will be replaced
     * with the provided new session.
     *
     * @param oldSession The existing {@link Session} object to be replaced.
     * @param newSession The new {@link Session} object to replace the old session.
     *                   Must include updated information to reflect the changes.
     * @throws IndexOutOfBoundsException if the old session is not found in the sessions list.
     * @throws NullPointerException if either oldSession or newSession is null.
     */
    public void updateSession(Session oldSession, Session newSession){
        var index = this.sessions.indexOf(oldSession);
        this.sessions.set(index, newSession);
    }
    
    /**
     * Removes the specified session from the list of sessions linked to the campaign.
     *
     * @param session The {@link Session} object to be removed from the campaign's list of sessions.
     */
    public void removeSession(Session session) {
        this.sessions.remove(session);
    }
    
    /**
     * Retrieves the list of tags associated with the campaign.
     *
     * @return A list of {@link Tag} objects representing the tags linked to the campaign.
     */
    public List<Tag> getCampaignTags() {
        return campaignTags;
    }
    
    /**
     * Adds a new tag to the list of campaign tags for the current campaign.
     * The tag is encapsulated in a {@link Tag} object before adding it to the collection.
     *
     * @param newTag The name of the tag to be added to the campaign.
     */
    public void addCampaignTag(String newTag) {
        campaignTags.add(new Tag(newTag));
    }
    
    /**
     * Removes the specified caption tag from the campaign's list of tags.
     *
     * @param captionTag The {@link Tag} object representing the caption tag to be removed.
     */
    public void removeCaptionTag(Tag captionTag) {
        this.campaignTags.remove(captionTag);
    }
    
}
