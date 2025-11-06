package art.merls.sessiontoolmaven.data;


import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;


/**
 * Represents a Tag with a name property.
 * This class provides methods to serialize and deserialize
 * the tag data to and from a JSON object.
 */
public class Tag {
    /**
     * The name property of a Tag object. It represents the unique or descriptive
     * identifier for the tag and can be used for tagging and categorization purposes.
     */
    private String name;
    
    /**
     * Constructs a new Tag object with the specified name.
     *
     * @param name The name of the tag to be created.
     */
    public Tag(String name) {
        this.name = name;
    }
    
    /**
     * Creates a new Tag instance from a JSONObject.
     *
     * @param jsonObject The JSONObject containing the data for the Tag.
     *                   It must include a "name" property, representing the name of the Tag.
     * @throws org.json.JSONException if the "name" property is missing or invalid.
     */
    public Tag(@NotNull JSONObject jsonObject) {
        this.name = jsonObject.getString("name");
    }
    
    /**
     * Converts the current Tag object to a JSONObject representation.
     *
     * @return A JSONObject containing the serialized data of the Tag,
     *         including the "name" property.
     */
    public @NotNull JSONObject toJson(){
        JSONObject obj = new JSONObject();
        obj.put("name", name);
        return obj;
    }
    
    /**
     * Retrieves the name property of the Tag.
     *
     * @return The name associated with the Tag.
     */
    public String getName() {
        return this.name;
    }
    
    /**
     * Sets the name property of the object.
     *
     * @param name The name to be set for the object.
     */
    public  void setName(String name) {
        this.name = name;
    }
    
}