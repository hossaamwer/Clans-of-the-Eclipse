package game.gui.GameTable;

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import game.cli.AIPhaseHandler;
import game.engine.GameController;
import game.enums.RoundPhase;
import game.exceptions.IllegalFollowRuleException;
import game.exceptions.InvalidProphecyException;
import game.exceptions.InvalidShapeshifterIdentityException;
import game.exceptions.InvalidUnitSelectionException;
import game.gui.AudioManager;
import game.gui.SceneManager;
import game.model.BattleRecord;
import game.model.GameStatus;
import game.model.Player;
import game.units.Leviathan;
import game.units.Raider;
import game.units.Scout;
import game.units.Shapeshifter;
import game.units.Unit;
import game.utils.Validator;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

public class GameTableView {
    private static final double PLAY_CARD_DURATION_MILLIS = 430;
    private static final double BATTLE_CARD_SLIDE_DURATION_MILLIS = 1050;
    private static final Insets DEFAULT_TABLE_PADDING = new Insets(18, 32, 6, 32);
    private static final Insets PLAYED_TABLE_PADDING = new Insets(18, 32, 6, 32);
    private static final Insets DEFAULT_PROMPT_PADDING = new Insets(26);
    private static final Insets PLAYED_PROMPT_PADDING = new Insets(12, 26, 4, 26);

    private final SceneManager sceneManager;
    private final GameController controller;
    private final String backgroundImagePath;
    private final AIPhaseHandler aiPhaseHandler;

    private StackPane viewRoot;
    private BorderPane root;
    private Label playerOneScoreLabel;
    private Label playerTwoScoreLabel;
    private Label roundLabel;
    private Label battleLabel;
    private Label actionTitle;
    private Label errorLabel;
    private Label battleResultLabel;
    private VBox promptPane;
    private VBox bottomPane;
    private HBox handRow;
    private HBox identityRow;
    private HBox prophecyRow;
    private HBox tablePlayedCardsRow;
    private HandView handView;
    private HandView identityView;
    private Button primaryButton;
    private Button revealHandButton;
    private Integer selectedProphecy;
    private boolean battleTransitionPlaying;
    private int lastDealtAnimationRound;

    public GameTableView(SceneManager sceneManager) {
        this(sceneManager, "");
    }

    public GameTableView(SceneManager sceneManager, String backgroundImagePath) {
        this.sceneManager = sceneManager;
        this.controller = sceneManager.getController();
        this.backgroundImagePath = backgroundImagePath;
        this.aiPhaseHandler = new AIPhaseHandler(controller);
        initialize();
        refresh();
    }

    private void initialize() {
        root = new BorderPane();
        viewRoot = new StackPane(root);
        root.getStyleClass().add("game-table");
        root.setPadding(DEFAULT_TABLE_PADDING);
        applyBackground();

        playerOneScoreLabel = new Label();
        playerOneScoreLabel.getStyleClass().add("score-panel");
        configureScoreLabel(playerOneScoreLabel);

        playerTwoScoreLabel = new Label();
        playerTwoScoreLabel.getStyleClass().add("score-panel");
        configureScoreLabel(playerTwoScoreLabel);

        roundLabel = new Label();
        roundLabel.getStyleClass().add("game-table-title");

        battleLabel = new Label();
        battleLabel.getStyleClass().add("game-table-title");

        VBox roundBattleBox = new VBox(6, roundLabel, battleLabel);
        roundBattleBox.setAlignment(Pos.CENTER);

        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        HBox hudPane = new HBox(28, playerOneScoreLabel, leftSpacer, roundBattleBox, rightSpacer, playerTwoScoreLabel);
        hudPane.getStyleClass().add("top-pane");
        hudPane.setAlignment(Pos.CENTER);

        VBox topPane = new VBox(hudPane);
        topPane.setAlignment(Pos.TOP_CENTER);
        root.setTop(topPane);

        actionTitle = new Label();
        actionTitle.getStyleClass().add("game-table-action-title");

        prophecyRow = new HBox(10);
        prophecyRow.getStyleClass().add("prophecy-button-row");
        prophecyRow.setAlignment(Pos.CENTER);

        tablePlayedCardsRow = new HBox(44);
        tablePlayedCardsRow.getStyleClass().add("table-played-card-row");
        tablePlayedCardsRow.setAlignment(Pos.CENTER);

        identityRow = new HBox(18);
        identityRow.setAlignment(Pos.CENTER);
        identityView = new HandView(identityRow);

        primaryButton = new Button();
        primaryButton.setOnAction(event -> handlePrimaryAction());

        errorLabel = new Label();
        errorLabel.getStyleClass().add("label-error");

        battleResultLabel = new Label();
        battleResultLabel.getStyleClass().add("battle-result-label");
        battleResultLabel.setWrapText(true);

        promptPane = new VBox(18, actionTitle, battleResultLabel, tablePlayedCardsRow, prophecyRow, identityRow,
                primaryButton, errorLabel);
        promptPane.getStyleClass().add("center-prompt");
        promptPane.setAlignment(Pos.CENTER);
        promptPane.setMinHeight(0);
        root.setCenter(promptPane);

        handRow = new HBox(10);
        handRow.setAlignment(Pos.CENTER);
        handView = new HandView(handRow);
        handView.setSelectionListener(this::handleHandSelection);

        revealHandButton = new Button("Reveal Cards");
        revealHandButton.setOnAction(event -> revealHand());

        bottomPane = new VBox(12, revealHandButton, handRow);
        bottomPane.getStyleClass().add("bottom-card-pane");
        bottomPane.setAlignment(Pos.BOTTOM_CENTER);
        root.setBottom(bottomPane);
    }

    private void configureScoreLabel(Label scoreLabel) {
        scoreLabel.setMinSize(220, 128);
        scoreLabel.setPrefSize(220, 128);
        scoreLabel.setTextAlignment(TextAlignment.CENTER);
        scoreLabel.setAlignment(Pos.CENTER);
    }

    private void applyBackground() {
        if (backgroundImagePath == null || backgroundImagePath.trim().isEmpty()) {
            return;
        }

        URL backgroundUrl = getClass().getResource(backgroundImagePath);
        if (backgroundUrl != null) {
            root.setStyle("-fx-background-image: url('" + backgroundUrl.toExternalForm()
                    + "'); -fx-background-size: cover; -fx-background-repeat: no-repeat; -fx-background-position: center center;");
        }
    }

    private void refresh() {
        clearError();

        while (shouldProcessCurrentAIMove(controller.getState())) {
            aiPhaseHandler.handle();
        }

        GameStatus status = controller.getState();
        playerOneScoreLabel.setText(playerScoreText(status, 0));
        playerTwoScoreLabel.setText(playerScoreText(status, 1));
        roundLabel.setText("Round " + status.getRoundNumber());
        battleLabel.setText("Battle " + status.getBattleNumber());

        renderTablePlayedCards(status);
        configureAction(status);

        if (status.getRoundPhase() == RoundPhase.BATTLE && allPlayersAreAI(status)) {
            scheduleAutoBattle();
        }
    }

    private void renderTablePlayedCards(GameStatus status) {
        boolean showPlayedCards = hasPlayedUnits(status)
                && (status.getRoundPhase() == RoundPhase.PLAY_UNIT
                        || status.getRoundPhase() == RoundPhase.DECLARE_SHAPESHIFTER_IDENTITY
                        || status.getRoundPhase() == RoundPhase.BATTLE);

        tablePlayedCardsRow.getChildren().clear();
        tablePlayedCardsRow.setOpacity(1);
        setVisible(tablePlayedCardsRow, showPlayedCards);
        applyPlayedCardLayout(showPlayedCards);

        if (!showPlayedCards) {
            return;
        }

        populatePlayedCardsRow(tablePlayedCardsRow, status, "table-played-card");
    }

    private void applyPlayedCardLayout(boolean showPlayedCards) {
        if (showPlayedCards) {
            root.setPadding(PLAYED_TABLE_PADDING);
            promptPane.setPadding(PLAYED_PROMPT_PADDING);
            promptPane.setSpacing(10);
            bottomPane.setSpacing(4);
            return;
        }

        root.setPadding(DEFAULT_TABLE_PADDING);
        promptPane.setPadding(DEFAULT_PROMPT_PADDING);
        promptPane.setSpacing(18);
        bottomPane.setSpacing(12);
    }

    private List<Node> populatePlayedCardsRow(HBox row, GameStatus status, String cardStyleClass) {
        List<Node> cardNodes = new ArrayList<>();
        int playerCount = status.getPlayers().size();

        for (int i = 0; i < playerCount; i++) {
            Unit playedUnit = playedUnitAt(status, i);

            if (playedUnit == null) {
                Region placeholder = new Region();
                placeholder.getStyleClass().add("table-played-card-placeholder");
                placeholder.setOpacity(0);
                row.getChildren().add(placeholder);
                continue;
            }

            Node playedCard = createPlayedCardNode(playedUnit, i, playerCount, cardStyleClass);
            row.getChildren().add(playedCard);
            cardNodes.add(playedCard);
        }

        return cardNodes;
    }

    private Node createPlayedCardNode(Unit playedUnit, int playerIndex, int playerCount, String cardStyleClass) {
        UnitView playedCard = new UnitView(playedUnit, false, UnitView.PLAYER_CARD_BACK_RESOURCE,
                isRightSideCard(playerIndex, playerCount));
        playedCard.getRoot().getStyleClass().add(cardStyleClass);
        return playedCard.getRoot();
    }

    private boolean isRightSideCard(int playerIndex, int playerCount) {
        return playerIndex >= (playerCount + 1) / 2;
    }

    private boolean hasPlayedUnits(GameStatus status) {
        for (Unit playedUnit : status.getPlayedUnits()) {
            if (playedUnit != null) {
                return true;
            }
        }

        return false;
    }

    private void playBattleTransition() {
        if (battleTransitionPlaying) {
            return;
        }

        GameStatus status = controller.getState();
        if (!hasPlayedUnits(status)) {
            sceneManager.openBattle();
            return;
        }

        battleTransitionPlaying = true;
        primaryButton.setDisable(true);
        if (hasPlayedLeviathan(status)) {
            sceneManager.openBattle();
            return;
        }

        AudioManager.playBattleStart();

        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("battle-transition-overlay");
        overlay.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        overlay.prefWidthProperty().bind(viewRoot.widthProperty());
        overlay.prefHeightProperty().bind(viewRoot.heightProperty());

        Region dimmer = createBattleDimmer();

        ImageView battleBackground = createBattleBackgroundView(overlay);
        battleBackground.setOpacity(0);

        HBox cinematicCards = new HBox(44);
        cinematicCards.getStyleClass().add("cinematic-card-row");
        cinematicCards.setAlignment(Pos.CENTER);
        List<Node> cardNodes = populatePlayedCardsRow(cinematicCards, status, "cinematic-played-card");

        overlay.getChildren().addAll(dimmer, battleBackground, cinematicCards);
        StackPane.setAlignment(cinematicCards, Pos.CENTER);
        viewRoot.getChildren().add(overlay);

        double width = viewRoot.getWidth();
        if (width <= 0 && viewRoot.getScene() != null) {
            width = viewRoot.getScene().getWidth();
        }
        double cardTravel = Math.max(260, width * 0.22);

        FadeTransition fadeDimmer = new FadeTransition(Duration.millis(820), dimmer);
        fadeDimmer.setFromValue(0);
        fadeDimmer.setToValue(1);
        fadeDimmer.setInterpolator(Interpolator.EASE_BOTH);

        FadeTransition fadeBackground = new FadeTransition(Duration.millis(1050), battleBackground);
        fadeBackground.setDelay(Duration.millis(180));
        fadeBackground.setFromValue(0);
        fadeBackground.setToValue(1);
        fadeBackground.setInterpolator(Interpolator.EASE_BOTH);

        ParallelTransition transition = new ParallelTransition(fadeDimmer, fadeBackground);
        for (int i = 0; i < cardNodes.size(); i++) {
            Node cardNode = cardNodes.get(i);
            TranslateTransition slide = new TranslateTransition(Duration.millis(BATTLE_CARD_SLIDE_DURATION_MILLIS),
                    cardNode);
            slide.setDelay(Duration.millis(180));
            slide.setInterpolator(Interpolator.EASE_BOTH);
            double centeredIndex = i - ((cardNodes.size() - 1) / 2.0);
            slide.setByX(centeredIndex <= 0 ? -cardTravel : cardTravel);
            transition.getChildren().add(slide);
        }

        transition.setOnFinished(event -> sceneManager.openBattle());
        transition.play();
    }

    private boolean hasPlayedLeviathan(GameStatus status) {
        for (Unit playedUnit : status.getPlayedUnits()) {
            if (playedUnit instanceof Leviathan) {
                return true;
            }
        }

        return false;
    }

    private Region createBattleDimmer() {
        Region dimmer = new Region();
        dimmer.getStyleClass().add("battle-transition-dimmer");
        dimmer.setOpacity(0);
        dimmer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        dimmer.prefWidthProperty().bind(viewRoot.widthProperty());
        dimmer.prefHeightProperty().bind(viewRoot.heightProperty());
        return dimmer;
    }

    private ImageView createBattleBackgroundView(StackPane container) {
        URL arenaImageUrl = getClass().getResource("/images/Fight Arena.png");
        if (arenaImageUrl == null) {
            throw new IllegalStateException("Missing resource: /images/Fight Arena.png");
        }

        Image arenaImage = new Image(arenaImageUrl.toExternalForm());
        ImageView background = new ImageView(arenaImage);
        background.setSmooth(false);
        background.setMouseTransparent(true);
        coverImageToContainer(background, arenaImage, container);
        return background;
    }

    private void coverImageToContainer(ImageView imageView, Image image, StackPane container) {
        imageView.setPreserveRatio(true);

        Runnable resize = () -> {
            double containerWidth = container.getWidth();
            double containerHeight = container.getHeight();
            double imageWidth = image.getWidth();
            double imageHeight = image.getHeight();

            if (containerWidth <= 0 || containerHeight <= 0 || imageWidth <= 0 || imageHeight <= 0) {
                return;
            }

            double imageRatio = imageWidth / imageHeight;
            double containerRatio = containerWidth / containerHeight;

            if (containerRatio > imageRatio) {
                imageView.setFitWidth(containerWidth);
                imageView.setFitHeight(containerWidth / imageRatio);
            } else {
                imageView.setFitHeight(containerHeight);
                imageView.setFitWidth(containerHeight * imageRatio);
            }
        };

        container.widthProperty().addListener((observable, oldValue, newValue) -> resize.run());
        container.heightProperty().addListener((observable, oldValue, newValue) -> resize.run());
        image.widthProperty().addListener((observable, oldValue, newValue) -> resize.run());
        image.heightProperty().addListener((observable, oldValue, newValue) -> resize.run());
        resize.run();
    }

    private void configureAction(GameStatus status) {
        RoundPhase phase = status.getRoundPhase();
        boolean showHand = phase == RoundPhase.PROPHECY || phase == RoundPhase.PLAY_UNIT;

        setVisible(prophecyRow, phase == RoundPhase.PROPHECY);
        setVisible(identityRow, phase == RoundPhase.DECLARE_SHAPESHIFTER_IDENTITY);
        setVisible(handRow, showHand);
        setVisible(revealHandButton, false);
        setVisible(battleResultLabel, phase == RoundPhase.ROUND_SUMMARY || phase == RoundPhase.GAME_OVER);
        setVisible(primaryButton, true);

        if (phase == RoundPhase.PROPHECY) {
            renderProphecyButtons(status);
        } else {
            prophecyRow.getChildren().clear();
            selectedProphecy = null;
        }

        if (showHand) {
            revealHandButton.setDisable(false);
            if (shouldPlayRoundDealAnimation(status)) {
                handView.requestDealAnimation();
                lastDealtAnimationRound = status.getRoundNumber();
            }
            handView.showHidden(currentHand(status), phase == RoundPhase.PLAY_UNIT, revealScope(status, phase));
            setVisible(revealHandButton, !handView.isRevealed());
        } else {
            handView.clear();
            setVisible(revealHandButton, false);
        }

        if (phase == RoundPhase.DECLARE_SHAPESHIFTER_IDENTITY) {
            showShapeshifterIdentityOptions();
        } else {
            identityView.clear();
        }

        switch (phase) {
            case PROPHECY:
                actionTitle.setText(playerName(status.getCurrentPlayer()) + ", choose your prophecy");
                primaryButton.setText("Confirm Prophecy");
                primaryButton.setDisable(selectedProphecy == null);
                break;
            case PLAY_UNIT:
                actionTitle.setText(playerName(status.getCurrentPlayer()) + ", choose a card");
                primaryButton.setText("Play Card");
                primaryButton.setDisable(false);
                break;
            case DECLARE_SHAPESHIFTER_IDENTITY:
                actionTitle.setText("Declare the Shapeshifter");
                primaryButton.setText("Confirm");
                primaryButton.setDisable(false);
                break;
            case BATTLE:
                actionTitle.setText("Battle ready");
                primaryButton.setText("Start Battle");
                primaryButton.setDisable(false);
                break;
            case ROUND_SUMMARY:
                actionTitle.setText("Round complete");
                battleResultLabel.setText(battleSummaryText(status));
                primaryButton.setText("Next Round");
                primaryButton.setDisable(false);
                break;
            case GAME_OVER:
                actionTitle.setText("Game over");
                battleResultLabel.setText(finalSummaryText(status));
                primaryButton.setText("Finished");
                primaryButton.setOnAction(e -> Platform.exit());
                primaryButton.setDisable(false);
                break;
        }
    }

    private boolean shouldProcessCurrentAIMove(GameStatus status) {
        int currentPlayerIdx = status.getCurrentPlayerIdx();
        int[] aiPlayers = status.getIsAIPlayers();
        return currentPlayerIdx >= 0
                && aiPlayers != null
                && currentPlayerIdx < aiPlayers.length
                && aiPlayers[currentPlayerIdx] != 0
                && (status.getRoundPhase() == RoundPhase.PROPHECY
                        || status.getRoundPhase() == RoundPhase.PLAY_UNIT
                        || status.getRoundPhase() == RoundPhase.DECLARE_SHAPESHIFTER_IDENTITY);
    }

    private boolean allPlayersAreAI(GameStatus status) {
        int[] aiPlayers = status.getIsAIPlayers();
        if (aiPlayers == null || aiPlayers.length != status.getPlayers().size()) {
            return false;
        }

        for (int aiPlayer : aiPlayers) {
            if (aiPlayer == 0) {
                return false;
            }
        }

        return true;
    }

    private void scheduleAutoBattle() {
        if (battleTransitionPlaying) {
            return;
        }

        PauseTransition delay = new PauseTransition(Duration.millis(200));
        delay.setOnFinished(event -> {
            if (controller.getState().getRoundPhase() == RoundPhase.BATTLE) {
                playBattleTransition();
            }
        });
        delay.play();
    }

    private boolean shouldPlayRoundDealAnimation(GameStatus status) {
        return status.getRoundPhase() == RoundPhase.PROPHECY
                && status.getBattleNumber() == 1
                && status.getRoundNumber() != lastDealtAnimationRound;
    }

    private String revealScope(GameStatus status, RoundPhase phase) {
        return status.getRoundNumber()
                + ":" + status.getBattleNumber()
                + ":" + phase
                + ":" + status.getCurrentPlayerIdx();
    }

    private void handlePrimaryAction() {
        try {
            GameStatus status = controller.getState();

            switch (status.getRoundPhase()) {
                case PROPHECY:
                    if (!confirmSelectedProphecy(status)) {
                        return;
                    }
                    break;
                case PLAY_UNIT:
                    if (!playSelectedUnit(status)) {
                        return;
                    }
                    break;
                case DECLARE_SHAPESHIFTER_IDENTITY:
                    declareShapeshifter(status);
                    break;
                case BATTLE:
                    playBattleTransition();
                    return;
                case ROUND_SUMMARY:
                    controller.startRound();
                    break;
                case GAME_OVER:
                    break;
            }

            refresh();
        } catch (NumberFormatException exception) {
            showError("Enter a valid number.");
        } catch (InvalidProphecyException | IllegalFollowRuleException
                | InvalidShapeshifterIdentityException exception) {
            showError(exception.getMessage());
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private String battleSummaryText(GameStatus status) {
        if (status.getBattleRecords().isEmpty()) {
            return "";
        }

        BattleRecord record = status.getBattleRecords().get(status.getBattleRecords().size() - 1);
        if (record.isBattleDestroyed() || record.getWinner() == null) {
            return "Battle destroyed. No winner.";
        }

        return playerName(record.getWinner()) + " wins the battle.";
    }

    private String finalSummaryText(GameStatus status) {
        int[] scores = status.getScoreSheet().getFinalScore();
        int bestScore = Integer.MIN_VALUE;
        String winner = "";

        for (int i = 0; i < scores.length && i < status.getPlayers().size(); i++) {
            if (scores[i] > bestScore) {
                bestScore = scores[i];
                winner = playerName(status.getPlayers().get(i));
            } else if (scores[i] == bestScore) {
                winner += " and " + playerName(status.getPlayers().get(i));
            }
        }

        return winner.isEmpty() ? "" : "Winner: " + winner + " | Score: " + bestScore;
    }

    private void renderProphecyButtons(GameStatus status) {
        prophecyRow.getChildren().clear();
        int maxProphecy = currentHand(status).size();

        for (int prophecy = 0; prophecy <= maxProphecy; prophecy++) {
            int prophecyValue = prophecy;
            Button prophecyButton = new Button(String.valueOf(prophecy));
            prophecyButton.getStyleClass().add("prophecy-button");
            if (selectedProphecy != null && selectedProphecy == prophecy) {
                prophecyButton.getStyleClass().add("prophecy-button-selected");
            }
            prophecyButton.setOnAction(event -> selectProphecy(prophecyValue));
            prophecyRow.getChildren().add(prophecyButton);
        }
    }

    private void selectProphecy(int prophecy) {
        selectedProphecy = prophecy;
        renderProphecyButtons(controller.getState());
        primaryButton.setDisable(false);
        clearError();
    }

    private boolean confirmSelectedProphecy(GameStatus status) {
        if (selectedProphecy == null) {
            showError("Choose a prophecy first.");
            return false;
        }

        Validator.validateProphecy(selectedProphecy, currentHand(status));
        controller.enterProphecy(selectedProphecy);
        selectedProphecy = null;
        return true;
    }

    private boolean playSelectedUnit(GameStatus status) {
        Unit selectedUnit = handView.getSelectedUnit();

        if (selectedUnit == null) {
            throw new InvalidUnitSelectionException("Choose a card first.");
        }

        Validator.validateFollowRule(status.getCurrentClan(), selectedUnit, currentHand(status));
        if (selectedUnit instanceof Shapeshifter) {
            prepareShapeshifterForPlay((Shapeshifter) selectedUnit, status);
        }

        Node selectedCardNode = handView.getSelectedCardNode();
        if (selectedCardNode == null) {
            controller.playUnit(selectedUnit);
            return true;
        }

        playSelectedCardAnimation(selectedCardNode, () -> {
            try {
                controller.playUnit(selectedUnit);
                refresh();
            } catch (RuntimeException exception) {
                resetAnimatedCard(selectedCardNode);
                showError(exception.getMessage());
                primaryButton.setDisable(false);
                revealHandButton.setDisable(false);
            }
        });

        return false;
    }

    private void playSelectedCardAnimation(Node cardNode, Runnable onFinished) {
        primaryButton.setDisable(true);
        cardNode.setMouseTransparent(true);

        double startTranslateY = cardNode.getTranslateY();
        double targetTranslateY = startTranslateY + playCardTravelY(cardNode);

        TranslateTransition slide = new TranslateTransition(Duration.millis(PLAY_CARD_DURATION_MILLIS), cardNode);
        slide.setFromY(startTranslateY);
        slide.setToY(targetTranslateY);
        slide.setInterpolator(Interpolator.EASE_BOTH);

        ScaleTransition scale = new ScaleTransition(Duration.millis(PLAY_CARD_DURATION_MILLIS), cardNode);
        scale.setToX(1.1);
        scale.setToY(1.1);
        scale.setInterpolator(Interpolator.EASE_BOTH);

        FadeTransition fade = new FadeTransition(Duration.millis(PLAY_CARD_DURATION_MILLIS), cardNode);
        fade.setFromValue(cardNode.getOpacity());
        fade.setToValue(0.94);
        fade.setInterpolator(Interpolator.EASE_BOTH);

        ParallelTransition animation = new ParallelTransition(slide, scale, fade);
        animation.setOnFinished(event -> onFinished.run());
        animation.play();
    }

    private double playCardTravelY(Node cardNode) {
        double fallback = fallbackPlayCardTravelY();

        if (!tablePlayedCardsRow.isVisible()
                || cardNode.getScene() == null
                || tablePlayedCardsRow.getScene() == null) {
            return fallback;
        }

        Bounds cardBounds = cardNode.localToScene(cardNode.getBoundsInLocal());
        Bounds targetBounds = tablePlayedCardsRow.localToScene(tablePlayedCardsRow.getBoundsInLocal());

        if (cardBounds == null || targetBounds == null || targetBounds.getHeight() <= 0) {
            return fallback;
        }

        double cardCenterY = cardBounds.getMinY() + (cardBounds.getHeight() / 2);
        double targetCenterY = targetBounds.getMinY() + (targetBounds.getHeight() / 2);
        return targetCenterY - cardCenterY;
    }

    private double fallbackPlayCardTravelY() {
        double tableHeight = viewRoot.getHeight();
        if (tableHeight <= 0) {
            return -220;
        }

        return -Math.min(300, Math.max(190, tableHeight * 0.28));
    }

    private void resetAnimatedCard(Node cardNode) {
        cardNode.setTranslateY(0);
        cardNode.setScaleX(1);
        cardNode.setScaleY(1);
        cardNode.setOpacity(1);
        cardNode.setMouseTransparent(false);
    }

    private void prepareShapeshifterForPlay(Shapeshifter shapeshifter, GameStatus status) {
        Unit selectedIdentity = identityView.getSelectedUnit();

        if (selectedIdentity == null) {
            showShapeshifterIdentityPrompt(status);
            throw new InvalidUnitSelectionException("Choose Raider or Scout before playing Shapeshifter.");
        }

        shapeshifter.setDeclaredIdentity(selectedIdentity.toString());
    }

    private void revealHand() {
        handView.reveal();
        setVisible(revealHandButton, false);
    }

    private void declareShapeshifter(GameStatus status) {
        Unit playedUnit = status.getPlayedUnits().get(status.getCurrentPlayerIdx());
        Shapeshifter shapeshifter = (Shapeshifter) playedUnit;
        Unit selectedIdentity = identityView.getSelectedUnit();

        if (selectedIdentity == null) {
            throw new InvalidUnitSelectionException("Choose Raider or Scout first.");
        }

        controller.declareShapeshifterIdentity(shapeshifter, selectedIdentity.toString());
    }

    private void handleHandSelection(Unit selectedUnit) {
        GameStatus status = controller.getState();
        if (status.getRoundPhase() != RoundPhase.PLAY_UNIT) {
            return;
        }

        if (selectedUnit instanceof Shapeshifter) {
            showShapeshifterIdentityPrompt(status);
            return;
        }

        hideShapeshifterIdentityPrompt(status);
    }

    private void showShapeshifterIdentityPrompt(GameStatus status) {
        showShapeshifterIdentityOptions();
        setVisible(identityRow, true);
        actionTitle.setText(playerName(status.getCurrentPlayer()) + ", choose the Shapeshifter identity");
        primaryButton.setText("Play Shapeshifter");
    }

    private void hideShapeshifterIdentityPrompt(GameStatus status) {
        identityView.clear();
        setVisible(identityRow, false);
        actionTitle.setText(playerName(status.getCurrentPlayer()) + ", choose a card");
        primaryButton.setText("Play Card");
        clearError();
    }

    private void showShapeshifterIdentityOptions() {
        identityView.show(Arrays.asList(new Raider(), new Scout()), true);
    }

    private List<Unit> currentHand(GameStatus status) {
        return status.getPlayerHands().get(status.getCurrentPlayerIdx());
    }

    private Unit playedUnitAt(GameStatus status, int playerIndex) {
        if (playerIndex < 0 || playerIndex >= status.getPlayedUnits().size()) {
            return null;
        }

        return status.getPlayedUnits().get(playerIndex);
    }

    private String playerScoreText(GameStatus status, int playerIndex) {
        if (playerIndex >= status.getPlayers().size()) {
            return "";
        }

        Player player = status.getPlayers().get(playerIndex);
        int score = status.getScoreSheet().getFinalScore(playerIndex);
        String text = playerName(player) + "\nScore: " + score;

        if (allPropheciesEntered(status)) {
            text += "\nProphecy: " + status.getPlayerProphecies().get(playerIndex);
        }

        return text;
    }

    private boolean allPropheciesEntered(GameStatus status) {
        List<Integer> prophecies = status.getPlayerProphecies();

        if (prophecies.size() < status.getPlayers().size()) {
            return false;
        }

        for (int playerIndex = 0; playerIndex < status.getPlayers().size(); playerIndex++) {
            if (prophecies.get(playerIndex) == -1) {
                return false;
            }
        }

        return true;
    }

    private String playerName(Player player) {
        String name = player.getName();
        if (name == null || name.trim().isEmpty()) {
            return "Player " + (player.getIdx() + 1);
        }

        return name;
    }

    private void setVisible(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void showError(String message) {
        errorLabel.setText(message == null ? "" : message);
    }

    private void clearError() {
        errorLabel.setText("");
    }

    public StackPane getRoot() {
        return viewRoot;
    }
}
