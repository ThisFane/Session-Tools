package art.merls.sessiontoolmaven.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;

import java.util.Arrays;
import java.util.List;

public class EmojiPicker {

    private static final List<String> EMOJIS = Arrays.asList(
        // Smileys & Emotions
        "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂",
        "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍", "🤩",
        "😘", "😗", "😚", "😙", "😋", "😛", "😜", "🤪",
        "😝", "🤑", "🤗", "🤭", "🤫", "🤔", "🤐", "🤨",
        // Gestures
        "👍", "👎", "👏", "🙌", "🤝", "🙏",
        // Symbols
        "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
        "⭐", "✨", "🔥", "💯", "✅", "❌", "❓", "❗",
        // Objects
        "📝", "📚", "🎲", "🎯", "🏆", "🎵", "🎶", "🎸",
        // Animals & Nature
        "🐉", "🦅", "🐺", "🦁", "🐍", "🦇", "🌟", "🌙"
    );

    private final Popup popup;
    private final TextField targetField;

    public EmojiPicker(TextField targetField) {
        this.targetField = targetField;
        this.popup = new Popup();

        VBox container = new VBox(10);
        container.setStyle("-fx-background-color: #2b2b2b; -fx-padding: 10; -fx-border-color: #555; -fx-border-width: 1;");

        FlowPane emojiGrid = new FlowPane(5, 5);
        emojiGrid.setPrefWrapLength(300);
        emojiGrid.setAlignment(Pos.CENTER);

        for (String emoji : EMOJIS) {
            Button emojiButton = new Button(emoji);
            emojiButton.setStyle(
                "-fx-background-color: #3c3f41;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 20;" +
                "-fx-padding: 5 8 5 8;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            );
            final String selectedEmoji = emoji;
            emojiButton.setOnAction(e -> {
                insertEmojiAtCursor(selectedEmoji);
                popup.hide();
            });
            emojiButton.setOnMouseEntered(e -> {
                emojiButton.setStyle(
                    "-fx-background-color: #505355;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 20;" +
                    "-fx-padding: 5 8 5 8;" +
                    "-fx-background-radius: 5;" +
                    "-fx-cursor: hand;"
                );
            });
            emojiButton.setOnMouseExited(e -> {
                emojiButton.setStyle(
                    "-fx-background-color: #3c3f41;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 20;" +
                    "-fx-padding: 5 8 5 8;" +
                    "-fx-background-radius: 5;" +
                    "-fx-cursor: hand;"
                );
            });
            emojiGrid.getChildren().add(emojiButton);
        }

        container.getChildren().add(emojiGrid);
        popup.getContent().add(container);
    }

    private void insertEmojiAtCursor(String emoji) {
        int cursorPos = targetField.getCaretPosition();
        String currentText = targetField.getText();
        String newText = currentText.substring(0, cursorPos) + emoji + currentText.substring(cursorPos);
        targetField.setText(newText);
        targetField.positionCaret(cursorPos + emoji.length());
        targetField.deselect();
    }

    public void show(double x, double y) {
        popup.show(targetField.getScene().getWindow());
        popup.setX(x);
        popup.setY(y);
    }

    public void hide() {
        popup.hide();
    }
}
