package game.gui;

import java.util.List;

import game.model.GameStatus;
import game.model.ScoreSheet;
import game.utils.GameConfig;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ScoreBar extends HBox {
    private GameStatus gameStatus;
    private Label[] playerScoreLabels;

    public ScoreBar(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
        this.setPadding(new Insets(10));
        this.setSpacing(20);
        this.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; -fx-border-width: 1;");
        
        int numPlayers = GameConfig.getGamePlayers();
        playerScoreLabels = new Label[numPlayers];
        
        // Create score display for each player
        for (int p = 0; p < numPlayers; p++) {
            VBox playerScore = createPlayerScore(p);
            this.getChildren().add(playerScore);
            
            // Add space between players
            if (p < numPlayers - 1) {
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                this.getChildren().add(spacer);
            }
        }
        
        refresh();
    }

    private VBox createPlayerScore(int playerIndex) {
        VBox vbox = new VBox();
        vbox.setSpacing(5);
        vbox.setStyle("-fx-alignment: center;");
        
        // Player name
        String playerName = gameStatus.getPlayers().get(playerIndex).getName();
        Label nameLabel = new Label(playerName);
        nameLabel.setFont(Font.font("m3x6", FontWeight.BOLD, 20));
        vbox.getChildren().add(nameLabel);
        
        // Current score
        playerScoreLabels[playerIndex] = new Label("Score: 0");
        playerScoreLabels[playerIndex].setFont(Font.font("m3x6", FontWeight.BOLD, 24));
        playerScoreLabels[playerIndex].setStyle("-fx-text-fill: #0066cc;");
        vbox.getChildren().add(playerScoreLabels[playerIndex]);
        
        return vbox;
    }

    public void refresh() {
        ScoreSheet scoreSheet = gameStatus.getScoreSheet();
        int numPlayers = GameConfig.getGamePlayers();
        
        for (int p = 0; p < numPlayers; p++) {
            int finalScore = scoreSheet.getFinalScore(p);
            String scoreText = "Score: " + finalScore;

            if (allPropheciesEntered()) {
                scoreText += "\nProphecy: " + gameStatus.getPlayerProphecies().get(p);
            }

            playerScoreLabels[p].setText(scoreText);
        }
    }

    private boolean allPropheciesEntered() {
        List<Integer> prophecies = gameStatus.getPlayerProphecies();
        int numPlayers = GameConfig.getGamePlayers();

        if (prophecies.size() < numPlayers) {
            return false;
        }

        for (int p = 0; p < numPlayers; p++) {
            if (prophecies.get(p) == -1) {
                return false;
            }
        }

        return true;
    }
}
