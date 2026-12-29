package art.merls.sessiontools.ui;

import art.merls.sessiontools.data.Note;
import art.merls.sessiontools.util.TextStyle;
import javafx.scene.Node;
import javafx.scene.text.Text;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BasicFormatingHelper {
    private static final String boldPattern = "\\*\\*(.+?)\\*\\*";
    private static final String italicPattern = "__(.+?)__";
    private static final String plainPattern  = "([^*_]+)";
    private static final String bigPattern  = "%%(.+?)%%";
    
    
    
    static @NotNull List<Text> formatTextInNodes(Note note){
        List<Text> notes = new ArrayList<>();
        List<Map.Entry<String, TextStyle>> formattedParts = new ArrayList<>();
        var noteContent = note.getContent();
        
        
        var patterns = Pattern.compile(boldPattern + "|" + italicPattern + "|" +  bigPattern  + "|" + plainPattern);
        var matcher = patterns.matcher(noteContent);
        
        processMatcherResults(matcher, formattedParts);
        
        for (var entry : formattedParts) {
            var text = styleTextFromEntry(entry);
            notes.add(text);
        }
        
        
        return notes;
    }
    
    
    
    private static @NotNull Text styleTextFromEntry(Map.@NotNull Entry<String, TextStyle> entry) {
        var text = new Text(entry.getKey());
        switch (entry.getValue()) {
            case TextStyle.BOLD -> text.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-fill: white;");
            case TextStyle.ITALIC -> text.setStyle("-fx-font-style: italic; -fx-font-size: 15px; -fx-fill: white;");
            case TextStyle.BIG -> text.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-fill: white;");
            default -> text.setStyle("-fx-font-size: 14px; -fx-fill: white;");
        }
        return text;
    }
    
    
    private static void processMatcherResults(@NotNull Matcher matcher, List<Map.Entry<String, TextStyle>> formattedParts) {
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                formattedParts.add(Map.entry(matcher.group(1), TextStyle.BOLD));
            } else if (matcher.group(2) != null) {
                formattedParts.add(Map.entry(matcher.group(2), TextStyle.ITALIC));
            } else if (matcher.group(3) != null){
                formattedParts.add(Map.entry(matcher.group(3), TextStyle.BIG));
            } else {
                formattedParts.add(Map.entry(matcher.group(4), TextStyle.NORMAL));
            }
        }
    }
    
}
