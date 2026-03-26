package art.merls.sessiontoolmaven.ui;

import art.merls.sessiontoolmaven.SessionToolController;
import art.merls.sessiontoolmaven.data.Tag;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Pane;


public class TagToggleButten<T extends Pane> {
    private final Tag tag;
    private final SessionToolController sessionToolController;
    private ToggleButton toggleButton;
    
    public TagToggleButten(Tag tag, T parant, SessionToolController controller){
        this.tag = tag;
        sessionToolController = controller;
        createTagToggleButten(parant);
    }
    
    
    private void createTagToggleButten(T parant) {
        var toggleButton = new ToggleButton();
        this.toggleButton = toggleButton;
        toggleButton.setText("#" + tag.getName());
        toggleButton.setSelected(false);
        toggleButton.setMinWidth(50);
        toggleButton.setStyle(" -fx-font-size: 14px; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-style: solid; -fx-border-color: rgba(107, 107, 107, 0.5)");
        parant.getChildren().add(toggleButton);
       
    }
    
    public Tag getTag() {
        return tag;
    }
    
    public ToggleButton getToggleButton() {
        return toggleButton;
    }
}
