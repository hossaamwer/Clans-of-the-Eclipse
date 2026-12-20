package game.gui.menus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import game.gui.SceneManager;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class GameMenuView extends MenuView{
    private BorderPane top;
    private SceneManager sceneManager;
    private SettingsView settingsView;
    private GameSaveView gameSave;
    private GameExitView gameExit;
    private SaveManagerView saveManagerGUI;
    private Button closeMenu;
    private Button settings;
    private Button save;
    private Button exit;
    private List<MenuView> childrenMenus;
    private Map<Node,Boolean> disabledNodes;
    private Button scoreSheet;

        
    public GameMenuView(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        initialize();
    }
    
    private void initialize() {

        root = new VBox(20);
        root.setFocusTraversable(true);

        childrenMenus = new ArrayList<>();

        settingsView = new SettingsView(sceneManager,this);
        sceneManager.getRoot().getChildren().add(settingsView.getRoot());
        childrenMenus.add(settingsView);

        saveManagerGUI = settingsView.getSaveManagerGUI();
        childrenMenus.add(saveManagerGUI);
        
        gameSave = new GameSaveView(sceneManager,this);
        sceneManager.getRoot().getChildren().add(gameSave.getRoot());
        childrenMenus.add(gameSave);
        

        gameExit = new GameExitView(sceneManager,this);
        sceneManager.getRoot().getChildren().add(gameExit.getRoot());
        childrenMenus.add(gameExit);
        
        ScoreSheetPanel ss = new ScoreSheetPanel(sceneManager,this);
        sceneManager.getRoot().getChildren().add(ss.getRoot());
        childrenMenus.add(ss);

        glassPane = new Pane();
        glassPane.getStyleClass().add("glass-pane");
        glassPane.setVisible(false);
        glassPane.setPickOnBounds(true);
        glassPane.prefWidthProperty().bind(sceneManager.getRoot().widthProperty());
        glassPane.prefHeightProperty().bind(sceneManager.getRoot().heightProperty());

        glassPane.addEventHandler(javafx.scene.input.MouseEvent.ANY, e -> e.consume());
        sceneManager.getRoot().getChildren().add(glassPane);

        
        mainLabel = new Label("MENU");
        mainLabel.getStyleClass().add("main-label");

        closeMenu = new Button("x");
        closeMenu.setOnAction(e -> enableAndHide());
        
        settings = new Button("Settings");
        settings.setMaxWidth(Double.MAX_VALUE);
        settings.setOnAction(e -> {
            settingsView.show();
            hide();
        });
        
        save = new Button("Save Game");
        save.setMaxWidth(Double.MAX_VALUE);
        save.setOnAction(e -> {            
            gameSave.show();
            hide();
        });

        scoreSheet = new Button("Score Sheet");
        scoreSheet.setMaxWidth(Double.MAX_VALUE);
        scoreSheet.setOnAction(e -> {
            ss.show();
            hide();
        });



        
        exit = new Button("Exit");
        exit.setMaxWidth(Double.MAX_VALUE);
        exit.setOnAction(e -> {
            gameExit.show();
            hide();
        });

        top = new BorderPane();
        top.setCenter(mainLabel);
        top.setRight(closeMenu);
        BorderPane.setAlignment(mainLabel, Pos.CENTER);
        BorderPane.setAlignment(closeMenu, Pos.CENTER_RIGHT);
        top.setMaxWidth(Double.MAX_VALUE);

        root.getChildren().addAll(top, settings, scoreSheet, save, exit);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("settings-panel");
        root.setMaxSize(400, 300);
        
        glassPane.setVisible(false);
        root.setVisible(false);
    }
    
    public void toggle() {
        if (root.isVisible()) enableAndHide(); else disableAndShow();
    }

    public void disableAndShow() {

        if (disabledNodes!=null) {
            show();
            return;
        }

        disabledNodes = new HashMap<>();

        for (Node n : sceneManager.getRoot().getChildren()) {
            if (n == glassPane || n == root) continue;
            disabledNodes.put(n, n.isDisable());
            n.setDisable(true);
        }

        for (MenuView m : childrenMenus){
            m.getRoot().setDisable(false);
            disabledNodes.remove(m.getRoot());
            m.getRoot().setVisible(false);
            m.getGlassPane().setVisible(false);
        }
        root.setVisible(true);
        glassPane.setVisible(true);
        glassPane.toFront();
        root.toFront();
        settings.requestFocus();
    }

    public void show() {
        for (MenuView m : childrenMenus){
            m.getRoot().setDisable(false);
            if (disabledNodes!=null) disabledNodes.remove(m.getRoot());
            m.getRoot().setVisible(false);
            m.getGlassPane().setVisible(false);
        }
        root.setVisible(true);
        glassPane.setVisible(true);
        glassPane.toFront();
        root.toFront();
        settings.requestFocus();
    }

    public void hide() {
        root.setVisible(false);
        glassPane.setVisible(false);
    }

    public void enableAndHide() {

        for (Node n : disabledNodes.keySet()) {
            n.setDisable(disabledNodes.get(n));
        } 
        disabledNodes = null;
        hide();
    }
}


