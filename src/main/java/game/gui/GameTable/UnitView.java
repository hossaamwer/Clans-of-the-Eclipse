package game.gui.GameTable;

import java.net.URL;
import java.util.Locale;

import game.units.ClanUnit;
import game.units.KingUnit;
import game.units.Leviathan;
import game.units.Oracle;
import game.units.Overlord;
import game.units.Raider;
import game.units.Scout;
import game.units.Shapeshifter;
import game.units.Unit;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Popup;
import javafx.stage.Window;
import lombok.Getter;

@Getter
public class UnitView {
    public static final String PLAYER_CARD_BACK_RESOURCE = "/images/Card.png";
    private static final double CARD_WIDTH = 114.3;
    private static final double CARD_HEIGHT = 171.4;
    private static final double CARD_NAME_MAX_WIDTH = CARD_WIDTH - 16;
    private static final double CARD_NAME_MIN_FONT_SIZE = 12;
    private static final double PREVIEW_MAX_WIDTH = CARD_WIDTH - 14;
    private static final double PREVIEW_MAX_HEIGHT = 68;
    private static final double LEVIATHAN_PREVIEW_FRAME_HEIGHT = 86;
    private static final double LEVIATHAN_PREVIEW_IMAGE_WIDTH = PREVIEW_MAX_WIDTH * 1.5;
    private static final double CARD_INFO_POPUP_WIDTH = 480;
    private static final double CARD_INFO_POPUP_HEIGHT = 530;

    private StackPane root;
    private Node node;
    private Unit unit;

    public UnitView(Unit unit) {
        this(unit, false);
    }

    public UnitView(Unit unit, boolean faceDown) {
        this(unit, faceDown, PLAYER_CARD_BACK_RESOURCE);
    }

    public UnitView(Unit unit, boolean faceDown, String cardBackResource) {
        this(unit, faceDown, cardBackResource, false);
    }

    public UnitView(Unit unit, boolean faceDown, String cardBackResource, boolean mirrorPreview) {
        this.unit = unit;

        if (faceDown) {
            root = new StackPane(createCardBackPreview(cardBackResource));
            root.getStyleClass().add("card");
            root.getStyleClass().add("card-back");
            setCardSize(root);
            node = root;
            return;
        }

        Node preview = createPreview(unit);
        if (mirrorPreview) {
            preview.setScaleX(-1);
        }

        Label name = new Label(displayLabel(unit));
        name.getStyleClass().add("label-title");
        name.setAlignment(Pos.CENTER);
        name.setWrapText(true);
        name.setMaxWidth(CARD_NAME_MAX_WIDTH);
        fitNameWhenShown(name, CARD_NAME_MAX_WIDTH, CARD_NAME_MIN_FONT_SIZE);

        VBox content = new VBox(6, preview, name);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(6));

        root = new StackPane(content);
        root.getStyleClass().add("card");
        setCardSize(root);
        addInfoButton();
        node = root;
    }

    private void addInfoButton() {
        Button infoButton = new Button("?");
        infoButton.getStyleClass().add("card-info-button");
        infoButton.setVisible(false);
        infoButton.setManaged(false);
        infoButton.setFocusTraversable(false);
        infoButton.addEventHandler(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);
        infoButton.setOnAction(event -> {
            event.consume();
            showCardInfoDialog();
        });

        root.getChildren().add(infoButton);
        StackPane.setAlignment(infoButton, Pos.TOP_RIGHT);
        StackPane.setMargin(infoButton, new Insets(7, 7, 0, 0));

        root.addEventHandler(MouseEvent.MOUSE_ENTERED, event -> {
            infoButton.setVisible(true);
            infoButton.setManaged(true);
        });
        root.addEventHandler(MouseEvent.MOUSE_EXITED, event -> {
            infoButton.setVisible(false);
            infoButton.setManaged(false);
        });
    }

    private Node createCardBackPreview(String cardBackResource) {
        URL cardBackUrl = getClass().getResource(cardBackResource);
        if (cardBackUrl != null) {
            ImageView preview = new ImageView(new Image(cardBackUrl.toExternalForm()));
            preview.setFitWidth(CARD_WIDTH);
            preview.setFitHeight(CARD_HEIGHT);
            preview.setPreserveRatio(false);
            preview.setSmooth(false);
            return preview;
        }

        Label placeholder = new Label("CARD BACK");
        placeholder.getStyleClass().add("unit-card-back-placeholder");
        placeholder.setMinSize(CARD_WIDTH, CARD_HEIGHT);
        placeholder.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        placeholder.setMaxSize(CARD_WIDTH, CARD_HEIGHT);
        placeholder.setAlignment(Pos.CENTER);
        return placeholder;
    }

    private void setCardSize(StackPane card) {
        card.setMinSize(CARD_WIDTH, CARD_HEIGHT);
        card.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        card.setMaxSize(CARD_WIDTH, CARD_HEIGHT);
    }

    private void fitNameWhenShown(Label label, double maxWidth, double minFontSize) {
        label.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> shrinkLabelToFit(label, maxWidth, minFontSize));
            }
        });
    }

    private void shrinkLabelToFit(Label label, double maxWidth, double minFontSize) {
        label.applyCss();

        Font font = label.getFont();
        if (font == null || label.getText() == null || label.getText().isEmpty()) {
            return;
        }

        double size = font.getSize();
        Text measurement = new Text(label.getText());

        while (size > minFontSize) {
            measurement.setFont(Font.font(font.getFamily(), size));
            if (measurement.getLayoutBounds().getWidth() <= maxWidth) {
                break;
            }
            size -= 1;
        }

        label.setStyle(String.format(Locale.US, "-fx-font-size: %.0fpx;", size));
    }

    private URL requireResource(String path) {
        URL resource = getClass().getResource(path);
        if (resource == null) {
            throw new IllegalStateException("Missing resource: " + path);
        }
        return resource;
    }

    private Node createPreview(Unit unit) {
        if (unit instanceof Leviathan) {
            return createLeviathanPreview();
        }

        ImageView preview = createImagePreview(imagePath(unit));
        preview.setFitWidth(PREVIEW_MAX_WIDTH);
        preview.setFitHeight(PREVIEW_MAX_HEIGHT);
        preview.setTranslateY(0);
        return preview;
    }

    private Node createLeviathanPreview() {
        ImageView preview = createImagePreview("/images/leviathan/gifs/idle.gif");
        preview.setFitWidth(LEVIATHAN_PREVIEW_IMAGE_WIDTH);
        preview.setTranslateY(0);

        StackPane previewFrame = new StackPane(preview);
        previewFrame.setMinSize(PREVIEW_MAX_WIDTH, LEVIATHAN_PREVIEW_FRAME_HEIGHT);
        previewFrame.setPrefSize(PREVIEW_MAX_WIDTH, LEVIATHAN_PREVIEW_FRAME_HEIGHT);
        previewFrame.setMaxSize(PREVIEW_MAX_WIDTH, LEVIATHAN_PREVIEW_FRAME_HEIGHT);
        previewFrame.setClip(new Rectangle(PREVIEW_MAX_WIDTH, LEVIATHAN_PREVIEW_FRAME_HEIGHT));
        return previewFrame;
    }

    private ImageView createImagePreview(String path) {
        ImageView preview = new ImageView(new Image(requireResource(path).toExternalForm()));
        preview.setPreserveRatio(true);
        preview.setSmooth(false);
        return preview;
    }

    private String imageDirectory(Unit unit) {
        if (unit instanceof KingUnit) {
            switch (((KingUnit) unit).getClan()) {
                case FIRE:
                    return "fire_king";
                case SHADOW:
                    return "shadow_king";
                case WATER:
                    return "water_king";
                case EARTH:
                    return "earth_king";
            }
        }
        if (unit instanceof ClanUnit) {
            switch (((ClanUnit) unit).getClan()) {
                case FIRE:
                    return "fire_unit";
                case SHADOW:
                    return "shadow_unit";
                case WATER:
                    return "water_unit";
                case EARTH:
                    return "earth_unit";
            }
        }
        if (unit instanceof Leviathan)
            return "leviathan";
        if (unit instanceof Oracle)
            return "oracle";
        if (unit instanceof Raider)
            return "raider";
        if (unit instanceof Overlord)
            return "overlord";
        if (unit instanceof Scout)
            return "scout";
        if (unit instanceof Shapeshifter)
            return shapeshifterImageDirectory((Shapeshifter) unit);

        throw new IllegalArgumentException("No image registered for: " + unit.getClass());
    }

    private String imagePath(Unit unit) {
        return "/images/" + imageDirectory(unit) + "/gifs/image.gif";
    }

    private String shapeshifterImageDirectory(Shapeshifter shapeshifter) {
        String identity = shapeshifter.getDeclaredIdentity();
        if ("RAIDER".equals(identity))
            return "raider";
        if ("SCOUT".equals(identity))
            return "scout";
        return "shapeshifter";
    }

    private String displayLabel(Unit unit) {
        if (unit instanceof Shapeshifter) {
            String identity = ((Shapeshifter) unit).getDeclaredIdentity();
            if (identity != null && !identity.trim().isEmpty()) {
                return unit.toString() + " (" + identity + ")";
            }
        }

        String label = unit.toString();
        char last = label.charAt(label.length() - 1);

        if (Character.isDigit(last)) {
            String[] names = label.split(" ");
            return names[0] + " " + names[names.length - 1];
        }

        return label;
    }

    private void showCardInfoDialog() {
        if (root.getScene() == null || root.getScene().getWindow() == null) {
            return;
        }

        Popup popup = new Popup();
        popup.setAutoHide(true);
        popup.setHideOnEscape(true);

        StackPane popupRoot = createCardInfoPopup(popup);
        popupRoot.getStylesheets().addAll(root.getScene().getStylesheets());
        popup.getContent().add(popupRoot);

        Window window = root.getScene().getWindow();
        popup.show(window);
        popupRoot.applyCss();
        popupRoot.layout();
        popup.setX(window.getX() + ((root.getScene().getWidth() - CARD_INFO_POPUP_WIDTH) / 2));
        popup.setY(window.getY() + ((root.getScene().getHeight() - CARD_INFO_POPUP_HEIGHT) / 2));
    }

    private StackPane createCardInfoPopup(Popup popup) {
        ScrollPane scrollPane = new ScrollPane(createCardInfoContent());
        scrollPane.getStyleClass().add("card-info-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportWidth(CARD_INFO_POPUP_WIDTH - 36);
        scrollPane.setPrefViewportHeight(CARD_INFO_POPUP_HEIGHT - 28);
        scrollPane.setPrefSize(CARD_INFO_POPUP_WIDTH, CARD_INFO_POPUP_HEIGHT);
        scrollPane.setMaxSize(CARD_INFO_POPUP_WIDTH, CARD_INFO_POPUP_HEIGHT);

        Button closeButton = new Button("x");
        closeButton.getStyleClass().add("card-info-close-button");
        closeButton.setFocusTraversable(false);
        closeButton.setOnAction(event -> popup.hide());

        StackPane popupRoot = new StackPane(scrollPane, closeButton);
        popupRoot.getStyleClass().add("card-info-popup");
        popupRoot.setMinSize(CARD_INFO_POPUP_WIDTH, CARD_INFO_POPUP_HEIGHT);
        popupRoot.setPrefSize(CARD_INFO_POPUP_WIDTH, CARD_INFO_POPUP_HEIGHT);
        popupRoot.setMaxSize(CARD_INFO_POPUP_WIDTH, CARD_INFO_POPUP_HEIGHT);
        popupRoot.addEventHandler(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        StackPane.setMargin(closeButton, new Insets(10, 12, 0, 0));

        return popupRoot;
    }

    private VBox createCardInfoContent() {
        Label title = new Label(displayLabel(unit));
        title.getStyleClass().add("card-info-title");

        Label type = new Label(infoSubtitle());
        type.getStyleClass().add("card-info-subtitle");

        VBox content = new VBox(14,
                title,
                type,
                infoSection("Description", descriptionText()),
                infoSection("Beats", beatsText()),
                infoSection("When", timingText()));
        content.getStyleClass().add("card-info-panel");
        return content;
    }

    private VBox infoSection(String titleText, String bodyText) {
        Label title = new Label(titleText);
        title.getStyleClass().add("card-info-section-title");

        Label body = new Label(bodyText);
        body.getStyleClass().add("card-info-body");
        body.setWrapText(true);

        VBox section = new VBox(5, title, body);
        section.getStyleClass().add("card-info-section");
        return section;
    }

    private String infoSubtitle() {
        if (unit instanceof ClanUnit) {
            ClanUnit clanUnit = (ClanUnit) unit;
            return clanUnit.getClan() + " clan unit | Power " + clanUnit.getPower();
        }

        if (unit instanceof KingUnit) {
            return ((KingUnit) unit).getClan() + " king";
        }

        if (unit instanceof Shapeshifter) {
            String identity = ((Shapeshifter) unit).getDeclaredIdentity();
            return identity == null || identity.trim().isEmpty()
                    ? "Special unit | Declares as Raider or Scout"
                    : "Special unit | Currently declared as " + identity;
        }

        return "Special unit";
    }

    private String descriptionText() {
        if (unit instanceof Leviathan) {
            return "A catastrophic special unit. When it appears, the battle is destroyed instead of producing a winner.";
        }
        if (unit instanceof Overlord) {
            return "The highest normal hierarchy card. It dominates most battles, but Oracle has a special answer to it.";
        }
        if (unit instanceof Raider) {
            return "A fast special unit just below Overlord. It overpowers Oracle in normal hierarchy battles.";
        }
        if (unit instanceof Oracle) {
            return "A special unit that reverses the Overlord matchup. Its prophecy beats Overlord even though Raider normally outranks it.";
        }
        if (unit instanceof Scout) {
            return "A low hierarchy special unit. It is flexible because it can always be played, but it rarely wins directly.";
        }
        if (unit instanceof Shapeshifter) {
            return "A special unit that must declare itself as Raider or Scout, then follows that card's battle behavior.";
        }
        if (unit instanceof KingUnit) {
            return "A clan ruler. Kings rank above normal clan units and can win king ties by being played first.";
        }
        if (unit instanceof ClanUnit) {
            return "A numbered clan fighter. Battle clan and power decide which clan unit wins among equal hierarchy cards.";
        }

        return "A battle card used to compete for the current battle.";
    }

    private String beatsText() {
        if (unit instanceof Leviathan) {
            return "Cancels every card by destroying the battle. No player wins that battle.";
        }
        if (unit instanceof Overlord) {
            return "Beats Raider, Oracle, Shadow, Kings, clan units, and Scouts by hierarchy, unless Oracle is present.";
        }
        if (unit instanceof Raider) {
            return "Beats Oracle, Shadow, Kings, clan units, and Scouts by hierarchy. Loses to Overlord.";
        }
        if (unit instanceof Oracle) {
            return "Beats Overlord whenever both are in battle. Otherwise beats Shadow, Kings, clan units, and Scouts by hierarchy.";
        }
        if (unit instanceof Scout) {
            return "Beats other Scouts only when played first among tied Scouts.";
        }
        if (unit instanceof Shapeshifter) {
            return "If declared Raider, it uses Raider matchups. If declared Scout, it uses Scout matchups.";
        }
        if (unit instanceof KingUnit) {
            if (((KingUnit) unit).getClan() == game.enums.Clan.SHADOW) {
                return "Beats normal Kings, normal clan units, and Scouts by hierarchy. Also beats Shadow clan units in Shadow resolution.";
            }
            return "Beats normal clan units and Scouts by hierarchy. Beats other normal Kings when played first in a tie.";
        }
        if (unit instanceof ClanUnit) {
            ClanUnit clanUnit = (ClanUnit) unit;
            if (clanUnit.getClan() == game.enums.Clan.SHADOW) {
                return "Beats normal Kings, normal clan units, and Scouts by Shadow hierarchy. Among Shadow units, highest power wins unless a Shadow King is present.";
            }
            return "Beats Scouts. Beats off-clan clan units when this card matches the battle clan. Beats same-clan lower power units.";
        }

        return "Uses the standard battle hierarchy.";
    }

    private String timingText() {
        if (unit instanceof Leviathan) {
            return "Any time it is played, resolution stops and the battle is destroyed. It does not count toward prophecy wins.";
        }
        if (unit instanceof Overlord) {
            return "Strong unless Oracle appears. If Raider is present and Oracle is not, Overlord wins the special Overlord vs Raider matchup.";
        }
        if (unit instanceof Raider) {
            return "Wins over Oracle in normal hierarchy, but Overlord defeats Raider. If Oracle and Overlord are both present, Oracle's override wins.";
        }
        if (unit instanceof Oracle) {
            return "Use it into Overlord to trigger the Oracle override. Without Overlord, Raider still ranks above Oracle.";
        }
        if (unit instanceof Scout) {
            return "Best as a safe special play when following clan is hard. It wins only in Scout ties by first play order.";
        }
        if (unit instanceof Shapeshifter) {
            return "Declare Raider or Scout before resolution. Its timing and matchups become the declared identity.";
        }
        if (unit instanceof KingUnit) {
            return "Wins after special units and Shadow units are checked, but before normal clan units and Scouts.";
        }
        if (unit instanceof ClanUnit) {
            return "If a battle clan exists, players must follow it when possible. Matching the battle clan matters before power is compared.";
        }

        return "Resolved according to the normal battle order.";
    }
}
