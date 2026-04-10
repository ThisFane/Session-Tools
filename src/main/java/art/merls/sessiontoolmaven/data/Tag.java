package art.merls.sessiontoolmaven.data;



import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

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
    @Contract(pure = true)
    public Tag(@NotNull String name) {
        this.name = name.toLowerCase();
    }
    
    public Tag() {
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
     * @param name The name to be setInProjectSaveMode for the object.
     */
    public  void setName(@NotNull String name) {
        this.name = name.toLowerCase();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tag tag = (Tag) o;
        return java.util.Objects.equals(name, tag.name);
    }
    
    @Override
    public String toString() {
        return getName();
    }
    
}