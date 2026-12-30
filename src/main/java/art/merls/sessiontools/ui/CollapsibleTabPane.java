package art.merls.sessiontools.ui;

import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.input.MouseEvent;

public class CollapsibleTabPane extends TabPane {
    private Tab collapsedTab;
    
    public CollapsibleTabPane() {
        skinProperty().addListener((_, _, newSkin) -> {
            if (newSkin != null) {
                setupTabHeaders();
            }
        });
        
        getSelectionModel().selectedItemProperty().addListener((_, _, newTab) -> {
            if (newTab != null) {
                expand(newTab);
            }
        });
    }
    
    private void setupTabHeaders() {
        lookupAll(".tab").forEach(node -> {
            node.addEventFilter(
                    MouseEvent.MOUSE_PRESSED, event -> {
                Tab tab = findTab(node);
                
                if (tab == null) {
                    return;
                }
                
                if (getSelectionModel().getSelectedItem() == tab) {
                    toggleCollapsed(tab);
                    event.consume();
                }
            });
        });
    }
    
    private void expand(Tab tab) {
        tab.getContent().setVisible(true);
        tab.getContent().setManaged(true);
        
        setPrefHeight(USE_COMPUTED_SIZE);
        setMinHeight(USE_COMPUTED_SIZE);
        setMaxHeight(Double.MAX_VALUE);
        
        collapsedTab = null;
    }
    
    private Tab findTab(Node node) {
        String text = node.lookup(".tab-label") instanceof Labeled labeled ? labeled.getText() : null;
        
        if (text == null) {
            return null;
        }
        
        return getTabs().stream().filter(tab -> text.equals(tab.getText())).findFirst().orElse(null);
    }
    
    private void toggleCollapsed(Tab tab) {
        if (collapsedTab == tab) {
            expand(tab);
        } else {
            tab.getContent().setVisible(false);
            tab.getContent().setManaged(false);
            
            setPrefHeight(30);
            setMinHeight(30);
            setMaxHeight(30);
            
            collapsedTab = tab;
        }
    }
    
}
