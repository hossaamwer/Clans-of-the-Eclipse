package game.gui.menus;

import game.gui.SceneManager;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public abstract class MenuView {
    protected VBox root;
    protected Label mainLabel;
    protected SceneManager sceneManager;
    protected Pane glassPane;

    public abstract void show();
    public abstract void hide();
    
    public void toggle() {
        if (root.isVisible()) hide(); else show();
    }
    
    public VBox getRoot() {
        return root;
    }
    
    public Pane getGlassPane() {
        return glassPane;
    }
}
