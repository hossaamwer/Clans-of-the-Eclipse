package game.gui;

import game.engine.GameController;
import game.gui.GameTable.GameTableView;
import game.gui.battle.BattleView;
import game.gui.GameTable.ProphecyView;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

public class SceneManager {
    private GameController controller;
    private StackPane root;

    public StackPane getRoot() {
        return root;
    }

    public SceneManager(GameController controller, StackPane root) {
        this.controller = controller;
        this.root = root;
    }

    public void openBattle() {
        setView(new BattleView(this).getRoot());
    }

    public void openGameTable() {
        setView(new GameTableView(this, "/images/Game Table2.png").getRoot());
    }

    public void openProphecy() {
        setView(new ProphecyView(this).getRoot());
    }

    public GameController getController() {
        return controller;
    }

    private void setView(Parent view) {
        if (root.getChildren().isEmpty()) {
            root.getChildren().add(view);
        } else {
            root.getChildren().set(0, view);
        }
    }
}
