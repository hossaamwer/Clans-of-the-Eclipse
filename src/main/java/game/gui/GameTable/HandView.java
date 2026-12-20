package game.gui.GameTable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import game.units.Unit;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

public class HandView {
    private static final double DEAL_START_OFFSET_Y = 34;
    private static final double DEAL_GAP_MILLIS = 80;
    private static final double DEAL_MIN_GAP_MILLIS = 25;
    private static final double DEAL_GAP_SPEEDUP_PER_EXTRA_CARD_MILLIS = 12;
    private static final double DEAL_DURATION_MILLIS = 650;
    private static final double DEAL_MIN_DURATION_MILLIS = 360;
    private static final double DEAL_DURATION_SPEEDUP_PER_EXTRA_CARD_MILLIS = 70;

    private HBox root;
    private String cardBackResource;
    private UnitView selectedCard = null;
    private List<Unit> currentHand;
    private boolean currentSelectable;
    private boolean revealed;
    private Consumer<Unit> selectionListener;
    private boolean dealAnimationRequested;
    private Set<String> revealedHandKeys = new HashSet<>();
    private String revealScope = "";

    public HandView(HBox root) {
        this(root, UnitView.PLAYER_CARD_BACK_RESOURCE);
    }

    public HandView(HBox root, String cardBackResource) {
        this.root = root;
        this.cardBackResource = cardBackResource;
    }

    public void show(List<Unit> hand) {
        show(hand, true);
    }

    public void show(List<Unit> hand, boolean selectable) {
        show(hand, selectable, true, true);
    }

    public void showHidden(List<Unit> hand, boolean selectable) {
        showHidden(hand, selectable, "");
    }

    public void showHidden(List<Unit> hand, boolean selectable, String revealScope) {
        this.revealScope = revealScope == null ? "" : revealScope;
        show(hand, selectable, revealedHandKeys.contains(revealKey(hand)), false);
    }

    public void reveal() {
        if (currentHand != null) {
            revealedHandKeys.add(revealKey(currentHand));
            show(currentHand, currentSelectable, true, true);
        }
    }

    public boolean isRevealed() {
        return revealed;
    }

    public void setSelectionListener(Consumer<Unit> selectionListener) {
        this.selectionListener = selectionListener;
    }

    public void requestDealAnimation() {
        dealAnimationRequested = true;
    }

    private void show(List<Unit> hand, boolean selectable, boolean revealCards, boolean rememberReveal) {
        currentHand = hand;
        currentSelectable = selectable;
        revealed = revealCards;

        if (rememberReveal && revealCards) {
            revealedHandKeys.add(revealKey(hand));
        }

        boolean animateDeal = dealAnimationRequested;
        dealAnimationRequested = false;

        root.getChildren().clear();
        selectedCard = null;
        List<Node> cardNodes = new ArrayList<>();

        for (int i = 0; i < hand.size(); i++) {
            Unit unit = hand.get(i);
            UnitView card = new UnitView(unit, !revealCards, cardBackResource);
            Node cardNode = card.getRoot();

            if (selectable && revealCards) {
                cardNode.setOnMouseClicked(e -> select(card));
                cardNode.setOnMouseEntered(e -> {
                    if (card != selectedCard)
                        cardNode.setTranslateY(-10);
                });

                cardNode.setOnMouseExited(e -> {
                    if (card != selectedCard)
                        cardNode.setTranslateY(0);
                });
            }

            if (animateDeal) {
                prepareDealStart(cardNode, i, hand.size());
            }

            root.getChildren().add(cardNode);
            cardNodes.add(cardNode);
        }

        root.setVisible(true);
        root.setManaged(true);

        if (animateDeal) {
            playDealAnimation(cardNodes);
        }
    }

    public void hide() {
        root.setVisible(false);
        root.setManaged(false);
    }

    public void clear() {
        root.getChildren().clear();
        selectedCard = null;
        currentHand = null;
        revealed = false;
        revealedHandKeys.clear();
        revealScope = "";
        dealAnimationRequested = false;
    }

    public Unit getSelectedUnit() {
        if (!revealed || selectedCard == null)
            return null;

        return selectedCard.getUnit();
    }

    public Node getSelectedCardNode() {
        return selectedCard == null ? null : selectedCard.getRoot();
    }

    private void select(UnitView card) {
        if (selectedCard != null) {
            selectedCard.getRoot().setTranslateY(0);
            selectedCard.getRoot().getStyleClass().remove("card-selected");
        }

        if (selectedCard == card) {
            selectedCard = null;
            notifySelectionChanged(null);
            return;
        }

        selectedCard = card;
        card.getRoot().setTranslateY(-20);
        card.getRoot().getStyleClass().add("card-selected");
        notifySelectionChanged(card.getUnit());
    }

    private void notifySelectionChanged(Unit selectedUnit) {
        if (selectionListener != null) {
            selectionListener.accept(selectedUnit);
        }
    }

    private String handKey(List<Unit> hand) {
        if (hand == null || hand.isEmpty()) {
            return "";
        }

        StringBuilder key = new StringBuilder();
        for (Unit unit : hand) {
            key.append(unit == null ? "null" : unit.toString()).append('|');
        }

        return key.toString();
    }

    private String revealKey(List<Unit> hand) {
        return revealScope + "::" + handKey(hand);
    }

    private void prepareDealStart(Node cardNode, int cardIndex, int cardCount) {
        double centeredIndex = cardIndex - ((cardCount - 1) / 2.0);
        cardNode.setOpacity(0);
        cardNode.setTranslateX(dealStartOffsetX() - (centeredIndex * 16));
        cardNode.setTranslateY(DEAL_START_OFFSET_Y);
        cardNode.setScaleX(0.9);
        cardNode.setScaleY(0.9);
        cardNode.setRotate(0);
        cardNode.setMouseTransparent(true);
    }

    private double dealStartOffsetX() {
        if (root.getScene() == null) {
            return -420;
        }

        return -Math.max(420, root.getScene().getWidth() * 0.46);
    }

    private void playDealAnimation(List<Node> cardNodes) {
        SequentialTransition deal = new SequentialTransition();
        int extraCardCount = Math.max(0, cardNodes.size() - 1);
        double dealDuration = Math.max(DEAL_MIN_DURATION_MILLIS,
                DEAL_DURATION_MILLIS - (extraCardCount * DEAL_DURATION_SPEEDUP_PER_EXTRA_CARD_MILLIS));
        double dealGap = Math.max(DEAL_MIN_GAP_MILLIS,
                DEAL_GAP_MILLIS - (extraCardCount * DEAL_GAP_SPEEDUP_PER_EXTRA_CARD_MILLIS));

        for (int i = cardNodes.size() - 1; i >= 0; i--) {
            Node cardNode = cardNodes.get(i);

            FadeTransition fade = new FadeTransition(Duration.millis(dealDuration * 0.7), cardNode);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition slide = new TranslateTransition(Duration.millis(dealDuration), cardNode);
            slide.setToX(0);
            slide.setToY(0);
            slide.setInterpolator(Interpolator.EASE_OUT);

            ScaleTransition scale = new ScaleTransition(Duration.millis(dealDuration), cardNode);
            scale.setToX(1);
            scale.setToY(1);
            scale.setInterpolator(Interpolator.EASE_OUT);

            ParallelTransition cardDeal = new ParallelTransition(fade, slide, scale);
            deal.getChildren().add(cardDeal);

            if (i > 0) {
                deal.getChildren().add(new PauseTransition(Duration.millis(dealGap)));
            }
        }

        deal.setOnFinished(event -> {
            for (Node cardNode : cardNodes) {
                cardNode.setRotate(0);
                cardNode.setMouseTransparent(false);
            }
        });
        deal.play();
    }

}
