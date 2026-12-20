package game.gui.menus;

import game.gui.SceneManager;
import game.model.GameStatus;
import game.model.ScoreSheet;
import game.utils.GameConfig;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ScoreSheetPanel extends MenuView {
    private GridPane scoreGrid;
    private MenuView parent;
    private Button closePanel;

    public ScoreSheetPanel(SceneManager sceneManager, MenuView parent) {
        this.sceneManager = sceneManager;
        this.parent = parent;
        initialize();
    }

    public ScoreSheetPanel(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        initialize();
    }

    private void initialize() {
        root = new VBox(20);
        
        Label title = new Label("SCORE SHEET");
        title.getStyleClass().add("main-label");

        glassPane = new Pane();
        glassPane.getStyleClass().add("glass-pane");
        glassPane.setVisible(false);
        glassPane.setPickOnBounds(true);
        glassPane.prefWidthProperty().bind(sceneManager.getRoot().widthProperty());
        glassPane.prefHeightProperty().bind(sceneManager.getRoot().heightProperty());

        glassPane.addEventHandler(javafx.scene.input.MouseEvent.ANY, e -> e.consume());
        sceneManager.getRoot().getChildren().add(glassPane);
        
        scoreGrid = new GridPane();
        scoreGrid.setAlignment(Pos.CENTER);
        scoreGrid.setHgap(16); // horizontal gap between columns
        scoreGrid.setVgap(8);  // vertical gap between rows

        closePanel = new Button("x"); 
        closePanel.setOnAction(e -> hide());

        root.getStyleClass().add("settings-panel");
        root.setAlignment(Pos.CENTER);
        root.setPrefSize(620, 360);
        root.setMaxSize(620, 600);
        
        root.getChildren().add(title);
        root.getChildren().add(scoreGrid);
        root.getChildren().add(closePanel);

        root.setVisible(false);
        glassPane.setVisible(false);
    }

    public void refresh() {
        scoreGrid.getChildren().clear();
        
        GameStatus gameStatus = sceneManager.getController().getState();
        ScoreSheet scoreSheet = gameStatus.getScoreSheet();
        int numPlayers = GameConfig.getGamePlayers();
        int currentRound = gameStatus.getRoundNumber();

        // Column headers
        scoreGrid.add(new Label("Round"), 0, 0);
        for (int p = 0; p < numPlayers; p++) {
            String name = gameStatus.getPlayers().get(p).getName();
            Label playerLabel = new Label(name);
            playerLabel.setFont(Font.font("m3x6", FontWeight.BOLD, 20));
            scoreGrid.add(playerLabel, p + 1, 0);
        }

        // Data rows
        for (int round = 1; round <= GameConfig.getGameRounds(); round++) {
            scoreGrid.add(new Label("Round " + round), 0, round);

            for (int p = 0; p < numPlayers; p++) {
                int baseScore = scoreSheet.getBaseScore(round, p);
                int bonusScore = scoreSheet.getBonusScore(round, p);
                int total = baseScore + bonusScore;

                String text = (round <= currentRound) ? String.valueOf(total) : "-";
                Label scoreLabel = new Label(text);
                scoreLabel.setFont(Font.font("m3x6", 20));
                scoreGrid.add(scoreLabel, p + 1, round);
            }
        }

        // Final scores
        int finalRow = GameConfig.getGameRounds() + 1;
        Label finalLabel = new Label("FINAL SCORE");
        finalLabel.setFont(Font.font("m3x6", FontWeight.BOLD, 20));
        scoreGrid.add(finalLabel, 0, finalRow);

        for (int p = 0; p < numPlayers; p++) {
            int finalScore = scoreSheet.getFinalScore(p);
            Label finalScoreLabel = new Label(String.valueOf(finalScore));
            finalScoreLabel.setFont(Font.font("m3x6", FontWeight.BOLD, 24));
            finalScoreLabel.setStyle("-fx-text-fill: #0066cc;");
            scoreGrid.add(finalScoreLabel, p + 1, finalRow);
        }

        // Winner
        int winnerRow = finalRow + 1;
        String winner = scoreSheet.getWinner();
        Label winnerLabel = new Label("Winner: " + (winner != null ? winner : "TBD"));
        winnerLabel.setFont(Font.font("m3x6", FontWeight.BOLD, 24));
        winnerLabel.setStyle("-fx-text-fill: #00aa00;");
        scoreGrid.add(winnerLabel, 0, winnerRow);
    }

    public void show() {
        refresh();
        root.setVisible(true);
        glassPane.setVisible(true);
        glassPane.toFront();
        root.toFront();
        closePanel.requestFocus();
    }

    public void hide() {
        root.setVisible(false);
        glassPane.setVisible(false);
        if (parent != null) parent.show();
    }
}
