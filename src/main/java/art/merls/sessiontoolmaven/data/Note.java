package art.merls.sessiontoolmaven.data;



import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Represents a Note containing a timestamp, content, and associated tags.
 * Provides methods for managing tags, serializing to JSON, and retrieving note data.
 */
public class Note implements Comparable<Note>{
    private LocalDateTime time;
    private String content;
    private String color = "#282828" ;
    private List<Tag> noteTags = new ArrayList<>();
    
    /**
     * Creates a new Note instance with the specified content text.
     * Automatically assigns the current timestamp to the note.
     *
     * @param contentText The content of the note to be created.
     */
    public Note(String contentText) {
        this(contentText, new ArrayList<>());
    }
    
    public Note(String contentText, List<Tag> tags) {
        this.time = LocalDateTime.now();
        this.content = contentText;
        this.noteTags.addAll(tags);
    }
    
    public Note() {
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
    
    public List<String> getTagsAsString() {
        return noteTags.stream().map(Tag::getName).toList();
    }
    
    public void updateContent(String newContent) {
        this.content = newContent;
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
    
    
    public void setNoteTags(List<Tag> tags) {
        this.noteTags = tags;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public boolean hasTag(Collection<Tag> tags) {
        return tags.stream().anyMatch(noteTags::contains);
    }
    
    
    
    @Override
    public int compareTo(@NotNull Note noteObject) {
        return time.compareTo(noteObject.time);
    }
}
