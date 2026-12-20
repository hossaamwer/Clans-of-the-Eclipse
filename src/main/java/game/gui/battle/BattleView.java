package game.gui.battle;

import java.net.URL;
import java.util.List;

import game.enums.RoundPhase;
import game.gui.AudioManager;
import game.gui.SceneManager;
import game.gui.animations.AnimationFactory;
import game.gui.animations.EarthKingAnimation;
import game.gui.animations.EarthUnitAnimation;
import game.gui.animations.FireKingAnimation;
import game.gui.animations.FireUnitAnimation;
import game.gui.animations.OracleAnimation;
import game.gui.animations.OverlordAnimation;
import game.gui.animations.RaiderAnimation;
import game.gui.animations.ScoutAnimation;
import game.gui.animations.ShadowKingAnimation;
import game.gui.animations.ShadowUnitAnimation;
import game.gui.animations.UnitAnimator;
import game.gui.animations.WaterKingAnimation;
import game.gui.animations.WaterUnitAnimation;
import game.model.BattleRecord;
import game.model.GameStatus;
import game.model.Player;
import game.units.ClanUnit;
import game.units.KingUnit;
import game.units.Leviathan;
import game.units.Oracle;
import game.units.Overlord;
import game.units.Raider;
import game.units.Scout;
import game.units.Shapeshifter;
import game.units.Unit;
import javafx.animation.PauseTransition;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class BattleView {
    private static final double BATTLE_START_DELAY_MILLIS = 450;

    private final SceneManager sceneManager;

    private StackPane root;
    private HBox player1FightBox;
    private HBox player2FightBox;
    private BattleDestroyedView battleDestroyedView;

    private UnitAnimator player1Animator;
    private UnitAnimator player2Animator;
    private boolean battleStarted;

    private final FireKingAnimation fireKingAnimation = new FireKingAnimation();
    private final FireUnitAnimation fireUnitAnimation = new FireUnitAnimation();
    private final ShadowKingAnimation shadowKingAnimation = new ShadowKingAnimation();
    private final ShadowUnitAnimation shadowUnitAnimation = new ShadowUnitAnimation();
    private final WaterKingAnimation waterKingAnimation = new WaterKingAnimation();
    private final WaterUnitAnimation waterUnitAnimation = new WaterUnitAnimation();
    private final EarthKingAnimation earthKingAnimation = new EarthKingAnimation();
    private final EarthUnitAnimation earthUnitAnimation = new EarthUnitAnimation();
    private final OracleAnimation oracleAnimation = new OracleAnimation();
    private final OverlordAnimation overlordAnimation = new OverlordAnimation();
    private final RaiderAnimation raiderAnimation = new RaiderAnimation();
    private final ScoutAnimation scoutAnimation = new ScoutAnimation();

    public BattleView(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        initialize();
        startBattleAnimation();
    }

    private void initialize() {
        player1FightBox = new HBox();
        player1FightBox.setAlignment(Pos.CENTER);

        player2FightBox = new HBox();
        player2FightBox.setAlignment(Pos.CENTER);

        GridPane arena = new GridPane();
        arena.setMaxHeight(Double.MAX_VALUE);

        ColumnConstraints col1 = new ColumnConstraints();
        ColumnConstraints col2 = new ColumnConstraints();
        col1.setPercentWidth(50);
        col2.setPercentWidth(50);

        RowConstraints row = new RowConstraints();
        row.setPercentHeight(100);
        row.setVgrow(Priority.ALWAYS);

        arena.getColumnConstraints().addAll(col1, col2);
        arena.getRowConstraints().add(row);
        arena.add(player1FightBox, 0, 0);
        arena.add(player2FightBox, 1, 0);
        GridPane.setHalignment(player1FightBox, HPos.CENTER);
        GridPane.setValignment(player1FightBox, VPos.CENTER);
        GridPane.setHalignment(player2FightBox, HPos.CENTER);
        GridPane.setValignment(player2FightBox, VPos.CENTER);

        URL arenaImageUrl = getClass().getResource("/images/Fight Arena.png");
        Image arenaImage = new Image(arenaImageUrl.toExternalForm());

        VBox battleForeground = new VBox(arena);
        battleForeground.setAlignment(Pos.CENTER);

        StackPane battleContent = new StackPane();
        battleContent.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ImageView arenaBackground = new ImageView(arenaImage);
        arenaBackground.setSmooth(false);
        arenaBackground.setMouseTransparent(true);
        arenaBackground.setPreserveRatio(true);
        coverImageToContainer(arenaBackground, arenaImage, battleContent);

        battleContent.getChildren().addAll(arenaBackground, battleForeground);
        StackPane.setAlignment(battleForeground, Pos.CENTER);

        BorderPane layout = new BorderPane();
        layout.setCenter(battleContent);

        root = new StackPane(layout);
        root.setAlignment(Pos.CENTER);

        battleDestroyedView = new BattleDestroyedView();
        root.getChildren().add(battleDestroyedView.getRoot());
    }

    private void startBattleAnimation() {
        if (state().getRoundPhase() != RoundPhase.BATTLE) {
            sceneManager.openGameTable();
            return;
        }

        if (hasPlayedLeviathan()) {
            resolveDestroyedBattle();
            return;
        }

        ensureBattleAnimators();

        PauseTransition pause = new PauseTransition(Duration.millis(BATTLE_START_DELAY_MILLIS));
        pause.setOnFinished(event -> onBattleStart());
        pause.play();
    }

    private void onBattleStart() {
        if (battleStarted) {
            return;
        }

        battleStarted = true;
        ensureBattleAnimators();

        if (player1Animator == null || player2Animator == null) {
            sceneManager.openGameTable();
            return;
        }

        sceneManager.getController().battle();

        player1Animator.playAttack(null);
        player2Animator.playAttack(this::onBattleResolved);
    }

    private void resolveDestroyedBattle() {
        if (battleStarted) {
            return;
        }

        battleStarted = true;
        sceneManager.getController().battle();
        onBattleResolved();
    }

    private void onBattleResolved() {
        GameStatus status = state();
        List<BattleRecord> battles = status.getBattleRecords();
        if (battles.isEmpty()) {
            clearArena();
            sceneManager.openGameTable();
            return;
        }

        BattleRecord record = battles.get(battles.size() - 1);
        Player winner = record.getWinner();

        if (record.isBattleDestroyed()) {
            AudioManager.playLeviathanBattleDestroyed();
            playBattleDestroyedTransition();
            return;
        }

        if (winner == null) {
            clearArena();
            sceneManager.openGameTable();
            return;
        }

        boolean player1Won = winner.equals(status.getPlayers().get(0));
        UnitAnimator loserAnimator = player1Won ? player2Animator : player1Animator;

        if (loserAnimator == null) {
            clearArena();
            sceneManager.openGameTable();
            return;
        }

        loserAnimator.playDeath(() -> {
            clearArena();
            sceneManager.openGameTable();
        });
    }

    private void playBattleDestroyedTransition() {
        battleDestroyedView.play(() -> {
            AudioManager.resumeMainThemeAfterLeviathanAnimation();
            clearArena();
            sceneManager.openGameTable();
        });
    }

    private void clearArena() {
        player1FightBox.getChildren().clear();
        player2FightBox.getChildren().clear();
        player1Animator = null;
        player2Animator = null;
    }

    private AnimationFactory resolveAnimation(Unit unit) {
        if (unit instanceof KingUnit) {
            switch (((KingUnit) unit).getClan()) {
                case FIRE:
                    return fireKingAnimation;
                case SHADOW:
                    return shadowKingAnimation;
                case WATER:
                    return waterKingAnimation;
                case EARTH:
                    return earthKingAnimation;
            }
        }
        if (unit instanceof ClanUnit) {
            switch (((ClanUnit) unit).getClan()) {
                case FIRE:
                    return fireUnitAnimation;
                case SHADOW:
                    return shadowUnitAnimation;
                case WATER:
                    return waterUnitAnimation;
                case EARTH:
                    return earthUnitAnimation;
            }
        }
        if (unit instanceof Oracle)
            return oracleAnimation;
        if (unit instanceof Raider)
            return raiderAnimation;
        if (unit instanceof Overlord)
            return overlordAnimation;
        if (unit instanceof Scout)
            return scoutAnimation;
        if (unit instanceof Shapeshifter) {
            String identity = ((Shapeshifter) unit).getDeclaredIdentity();

            if ("RAIDER".equals(identity))
                return raiderAnimation;

            if ("SCOUT".equals(identity))
                return scoutAnimation;

            throw new IllegalStateException("Shapeshifter identity not declared yet.");
        }

        throw new IllegalArgumentException("No animation registered for: " + unit.getClass());
    }

    private void ensureBattleAnimators() {
        List<Unit> playedUnits = state().getPlayedUnits();

        for (int i = 0; i < playedUnits.size(); i++) {
            Unit unit = playedUnits.get(i);
            if (unit == null) {
                continue;
            }

            if (i == 0 && player1Animator == null) {
                setPlayerAnimator(i, unit);
            } else if (i == 1 && player2Animator == null) {
                setPlayerAnimator(i, unit);
            }
        }
    }

    private boolean hasPlayedLeviathan() {
        for (Unit unit : state().getPlayedUnits()) {
            if (unit instanceof Leviathan) {
                return true;
            }
        }

        return false;
    }

    private void setPlayerAnimator(int idx, Unit unit) {
        HBox activeFightBox = idx == 0 ? player1FightBox : player2FightBox;
        boolean mirrored = idx != 0;

        UnitAnimator animator = resolveAnimation(unit).create(activeFightBox,
                mirrored, unit);
        activeFightBox.getChildren().add(animator.getNode());

        if (idx == 0) {
            player1Animator = animator;
        } else {
            player2Animator = animator;
        }
    }

    private GameStatus state() {
        return sceneManager.getController().getState();
    }

    private void coverImageToContainer(ImageView imageView, Image image, StackPane container) {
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

    public StackPane getRoot() {
        return root;
    }
}
