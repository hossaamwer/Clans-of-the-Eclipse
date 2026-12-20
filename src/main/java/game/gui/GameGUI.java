package game.gui;

import java.io.InputStream;
import java.net.URL;

import game.engine.GameController;
import game.gui.menus.GameMenuView;
import game.gui.menus.MainMenuView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class GameGUI extends Application {

    private static final String FONT_PATH = "/fonts/m3x6.ttf";
    private static final String STYLESHEET_PATH = "/css/styles.css";
    private static final String MAIN_MENU_STYLESHEET_PATH = "/css/main.css";

    private GameController controller = new GameController();

    @Override
    public void start(Stage stage) {
        // load font
        Font.loadFont(requireResourceStream(FONT_PATH), 16);

        // create root scene
        StackPane root = new StackPane();

        // create scene manager
        SceneManager sceneManager = new SceneManager(controller, root);

        // create scene
        Scene scene = new Scene(root);

        // add css
        scene.getStylesheets().addAll(
            requireResource(STYLESHEET_PATH).toExternalForm(),
            requireResource(MAIN_MENU_STYLESHEET_PATH).toExternalForm()
        );

        // full screen
        stage.setScene(scene);
        stage.setFullScreen(true);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        stage.show();
        AudioManager.playMainTheme();

        MainMenuView mainMenu = new MainMenuView(sceneManager);
        root.getChildren().add(mainMenu.getRoot());

        // initialize game menu
        GameMenuView gameMenu = new GameMenuView(sceneManager);
        
        root.getChildren().add(gameMenu.getRoot());
        scene.setOnKeyReleased(e -> {
            boolean mainMenuVisible = mainMenu.getRoot().getScene() == scene && mainMenu.isVisible();
            if (e.getCode() == KeyCode.ESCAPE
                    && sceneManager.getController().getState() != null
                    && !mainMenuVisible)
                gameMenu.toggle();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }

    private InputStream requireResourceStream(String path) {
        InputStream stream = getClass().getResourceAsStream(path);
        if (stream == null) {
            throw new IllegalStateException("Missing resource: " + path);
        }
        return stream;
    }

    private URL requireResource(String path) {
        URL resource = getClass().getResource(path);
        if (resource == null) {
            throw new IllegalStateException("Missing resource: " + path);
        }
        return resource;
    }
}
