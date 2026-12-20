package game.gui.menus;

import game.gui.SceneManager;
import game.utils.GameConfig;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class MainMenuView extends MenuView {

    
    private GameLoaderView gameLoader;
    private GameExitView gameExit;
    private SettingsView settingsView;
    
    private boolean isAI = false;
    private HBox isAIHBox;
    private Label isAILabel;
    private ToggleButton isAIButton;

    private Button newGame;
    private Button loadGame;
    private Button settings;
    private Button exit;

    private TextField playerVsAIName;
    private TextField player1Name;
    private TextField player2Name;
    
    private Button toggleAiMode;

    private VBox buttonContainer;
    private Label nameHintLabel;
    
    public MainMenuView(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        initialize();
    }

    private void initialize() {
        
        Label title = new Label("Clans of the Eclipse");
        title.getStyleClass().add("main-menu-title");


        playerVsAIName = new TextField();
        playerVsAIName.setPromptText("Player Name");
        playerVsAIName.getStyleClass().add("player-name-field");
        playerVsAIName.setPrefWidth(320);
        playerVsAIName.setMinHeight(70);
        playerVsAIName.setMaxHeight(70);

        player1Name = new TextField();
        player1Name.setPromptText("Player 1 Name");
        player1Name.getStyleClass().add("player-name-field");
        player1Name.setPrefWidth(320);
        player1Name.setMinHeight(70);
        player1Name.setMaxHeight(70);

        player2Name = new TextField();
        player2Name.setPromptText("Player 2 Name");
        player2Name.getStyleClass().add("player-name-field");
        player2Name.setPrefWidth(320);
        player2Name.setMinHeight(70);
        player2Name.setMaxHeight(70);

        nameHintLabel = new Label("Enter both names to unlock Start Game.");
        nameHintLabel.getStyleClass().add("menu-hint");





        HBox twoNamesBox = new HBox(18, player1Name, player2Name);
        twoNamesBox.setAlignment(Pos.CENTER);
        twoNamesBox.setMaxWidth(700);
        twoNamesBox.setSpacing(18);
        setVisibleManaged(twoNamesBox, true);


        HBox oneNameBox = new HBox(18, playerVsAIName);
        oneNameBox.setAlignment(Pos.CENTER);
        oneNameBox.setMaxWidth(700);
        oneNameBox.setSpacing(18);
        setVisibleManaged(oneNameBox, false);

        isAILabel = new Label();
        isAILabel.setMinWidth(180);
        isAILabel.setAlignment(Pos.CENTER_LEFT);
        isAILabel.getStyleClass().add("main-menu-hint");

        isAIButton = new ToggleButton();
        isAIButton.getStyleClass().add("main-menu-button");
        isAIButton.setOnAction(e -> {
            isAI = !isAI;
            setVisibleManaged(oneNameBox, isAI);
            setVisibleManaged(twoNamesBox, !isAI);
            nameHintLabel.setText(isAI ? "Enter your name to unlock Start Game." :
                                    "Enter both names to unlock Start Game.");
            player1Name.clear();
            player2Name.clear();
            playerVsAIName.clear();
            updateAILabel();
        });

        isAIHBox = new HBox(12, isAIButton, isAILabel);
        isAIHBox.setAlignment(Pos.CENTER);
        isAIHBox.setMaxWidth(700);

        updateAILabel();


        newGame = createMenuButton("Start Game");
        newGame.setOnAction(e -> {
            if (isAI) startNewVsAIGame();
            else startNew2PlayerGame();
        });

        loadGame = createMenuButton("Load Game");
        loadGame.setOnAction(event -> {
            gameLoader.show();
        });


        settings = createMenuButton("Settings");
        settings.setOnAction(event -> {
            settingsView.show();
        });

        exit = createMenuButton("Exit");
        exit.setOnAction(event -> {
            gameExit.show();
        });

        buttonContainer = new VBox(10, isAIHBox, oneNameBox, twoNamesBox, newGame, loadGame, settings, exit,nameHintLabel);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setMaxWidth(700);

        root = new VBox(30, title, buttonContainer);
        root.getStyleClass().addAll("overlay", "main-menu", "main-menu-root");
        root.setStyle("-fx-background-image: url('/images/main_menu/background.png'); " +
                "-fx-background-repeat: no-repeat; " +
                "-fx-background-size: cover; " +
                "-fx-background-position: center center;");
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.setPrefSize(1280, 720);
        root.setAlignment(Pos.CENTER);

        gameLoader = new GameLoaderView(sceneManager, this);
        sceneManager.getRoot().getChildren().add(gameLoader.getRoot());

        settingsView = new SettingsView(sceneManager, this);
        sceneManager.getRoot().getChildren().add(settingsView.getRoot());

        gameExit = new GameExitView(sceneManager, this);
        sceneManager.getRoot().getChildren().add(gameExit.getRoot());

    }

    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("main-menu-button");
        button.setMaxWidth(300);
        button.setPrefWidth(300);
        applyButtonAnimation(button);
        return button;
    }

    private void applyButtonAnimation(Button button) {
        button.setOnMouseEntered(event -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(140), button);
            scale.setToX(1.04);
            scale.setToY(1.04);
            scale.playFromStart();

            TranslateTransition lift = new TranslateTransition(Duration.millis(140), button);
            lift.setToY(-8);
            lift.playFromStart();
        });

        button.setOnMouseExited(event -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(140), button);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.playFromStart();

            TranslateTransition lift = new TranslateTransition(Duration.millis(140), button);
            lift.setToY(0);
            lift.playFromStart();
        });

        button.setOnMousePressed(event -> {
            ScaleTransition press = new ScaleTransition(Duration.millis(90), button);
            press.setToX(0.97);
            press.setToY(0.97);
            press.playFromStart();
        });

        button.setOnMouseReleased(event -> {
            ScaleTransition release = new ScaleTransition(Duration.millis(90), button);
            release.setToX(1.04);
            release.setToY(1.04);
            release.playFromStart();
        });
    }


    private void setVisibleManaged(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void startNew2PlayerGame() {
        if (player1Name.getText().isBlank() || player2Name.getText().isBlank()) {
            nameHintLabel.setText("Write your names.");
            return;
        }

        String p1 = player1Name.getText().trim();
        String p2 = player2Name.getText().trim();

        System.out.println("Starting game with: " + p1 + " vs " + p2);

        sceneManager.getController().startGame(p1, p2);
        toGame();
    }

    private void startNewVsAIGame() {
        if (playerVsAIName.getText().isBlank() ) {
            nameHintLabel.setText("Write your name.");
            return;
        }

        String p1 = playerVsAIName.getText().trim();
        
        int playersCount = GameConfig.getGamePlayers();
        if (playersCount!=2) {
            nameHintLabel.setText("VS AI is vaid only for 2 Players");
            return;
        }
        
        int[] isAI = new int[2];
        
        isAI[0] = 0;
        isAI[1] = 1;
        
        sceneManager.getController().startGame(p1, "AI");
        sceneManager.getController().setIsAIPlayers(isAI);
        toGame();
        
    }
    
    public void toGame() {
        hide();
        sceneManager.openGameTable();
    }

    @Override
    public void show() {
        root.setVisible(true);
        root.toFront();
        
        buttonContainer.setTranslateY(-90);
        playSlideUpAnimation();
        
        newGame.requestFocus();
    }

    private void playSlideUpAnimation() {
        TranslateTransition slideUp = new TranslateTransition(Duration.millis(800), buttonContainer);
        slideUp.setFromY(300);
        slideUp.setToY(0);
        slideUp.play();
    }

    @Override
    public void hide() {
        root.setVisible(false);
    }

    public boolean isVisible() {
        return root.isVisible();
    }

    private void updateAILabel() {
        if (isAI) isAILabel.setText("Play VS Computer");
        else isAILabel.setText("2 Players");
    }

}
