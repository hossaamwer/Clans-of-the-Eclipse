package game.gui.menus;

import java.lang.reflect.Field;

import game.gui.AudioManager;
import game.gui.SceneManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.media.MediaPlayer;

public class SettingsView extends MenuView {
    private final MenuView parent;

    private Slider musicSlider;
    SaveManagerView saveManagerGUI;
    private Slider effectsSlider;
    private CheckBox muteMusic;
    private double musicLevel = 0.28;
    private double lastMusicLevel = 0.28;
    private double effectsLevel = 0.82;
    private double lastEffectsLevel = 0.82;
    private CheckBox muteEffects;
    private Label statusLabel;
    private Button manageSaves;
    private Button closeButton;

    public SettingsView(SceneManager sceneManager, MenuView parent) {
        this.sceneManager = sceneManager;
        this.parent = parent;
        initialize();
    }

    private void initialize() {
        root = new VBox();
        root.setFocusTraversable(true);
        root.setAlignment(Pos.CENTER);
        root.setPrefSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.getStyleClass().add("main-menu");

        glassPane = new Pane();
        glassPane.setVisible(false);
        glassPane.setPickOnBounds(true);
        glassPane.prefWidthProperty().bind(sceneManager.getRoot().widthProperty());
        glassPane.prefHeightProperty().bind(sceneManager.getRoot().heightProperty());
        glassPane.addEventHandler(javafx.scene.input.MouseEvent.ANY, e -> e.consume());
        sceneManager.getRoot().getChildren().add(glassPane);

        VBox panel = new VBox(25);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setMaxWidth(760);
        panel.setPrefWidth(760);
        panel.setPadding(new Insets(40));
        panel.getStyleClass().add("settings-panel");

        BorderPane header = new BorderPane();
        mainLabel = new Label("Settings");
        mainLabel.getStyleClass().add("main-menu-title");
        
        closeButton = new Button("Close");
        closeButton.getStyleClass().add("button");
        closeButton.setOnAction(e -> hide());
        
        header.setLeft(mainLabel);
        header.setRight(closeButton);
        BorderPane.setAlignment(mainLabel, Pos.CENTER_LEFT);
        BorderPane.setAlignment(closeButton, Pos.CENTER_RIGHT);
        header.setMaxWidth(Double.MAX_VALUE);

        Label subTitle = new Label("Audio Settings");
        subTitle.getStyleClass().add("menu-subtitle");
        // --- Music Row ---
        Label musicLabel = new Label("Music Volume");
        musicLabel.getStyleClass().add("menu-hint");
        musicLabel.setPrefWidth(180);

        musicLevel = currentMusicVolume();
        musicSlider = new Slider(0.0, 1.0, musicLevel);
        musicSlider.setMajorTickUnit(0.25);
        musicSlider.setMinorTickCount(4);
        musicSlider.setShowTickMarks(true);
        musicSlider.setShowTickLabels(false);
        musicSlider.setPrefWidth(300);
        musicSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            musicLevel = clamp(newVal.doubleValue());
            if (musicLevel <= 0.01) {
                lastMusicLevel = Math.max(lastMusicLevel, 0.01);
                muteMusic.setSelected(true);
                updateMusicVolume(0.0);
            } else {
                lastMusicLevel = musicLevel;
                if (muteMusic.isSelected()) {
                    muteMusic.setSelected(false);
                }
                updateMusicVolume(musicLevel);
            }
        });

        muteMusic = new CheckBox("Mute music");
        muteMusic.getStyleClass().add("modern-checkbox");
        muteMusic.setSelected(false);
        muteMusic.setOnAction(e -> {
            if (muteMusic.isSelected()) {
                lastMusicLevel = Math.max(musicLevel, 0.01);
                musicLevel = 0.0;
                musicSlider.setValue(0.0);
                updateMusicVolume(0.0);
            } else {
                musicLevel = Math.max(lastMusicLevel, 0.01);
                musicSlider.setValue(musicLevel);
                updateMusicVolume(musicLevel);
            }
        });

        HBox musicRow = new HBox(20, musicLabel, musicSlider, muteMusic);
        musicRow.setAlignment(Pos.CENTER_LEFT);
        musicRow.setMaxWidth(Double.MAX_VALUE);

        Label effectsLabel = new Label("Effects Volume");
        effectsLabel.getStyleClass().add("menu-hint");
        effectsLabel.setPrefWidth(180);

        effectsLevel = currentEffectsVolume();
        effectsSlider = new Slider(0.0, 1.0, effectsLevel);
        effectsSlider.setMajorTickUnit(0.25);
        effectsSlider.setMinorTickCount(4);
        effectsSlider.setShowTickMarks(true);
        effectsSlider.setShowTickLabels(false);
        effectsSlider.setPrefWidth(300);
        effectsSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            effectsLevel = clamp(newVal.doubleValue());
            if (effectsLevel <= 0.01) {
                lastEffectsLevel = Math.max(lastEffectsLevel, 0.01);
                muteEffects.setSelected(true);
                updateEffectsVolume(0.0);
            } else {
                lastEffectsLevel = effectsLevel;
                if (muteEffects.isSelected()) {
                    muteEffects.setSelected(false);
                }
                updateEffectsVolume(effectsLevel);
            }
        });

        muteEffects = new CheckBox("Mute effects");
        muteEffects.getStyleClass().add("modern-checkbox");
        muteEffects.setSelected(false);
        muteEffects.setOnAction(e -> {
            if (muteEffects.isSelected()) {
                lastEffectsLevel = Math.max(effectsLevel, 0.01);
                effectsLevel = 0.0;
                effectsSlider.setValue(0.0);
                updateEffectsVolume(0.0);
            } else {
                effectsLevel = Math.max(lastEffectsLevel, 0.01);
                effectsSlider.setValue(effectsLevel);
                updateEffectsVolume(effectsLevel);
            }
        });
        HBox effectsRow = new HBox(20, effectsLabel, effectsSlider, muteEffects);
        effectsRow.setAlignment(Pos.CENTER_LEFT);
        effectsRow.setMaxWidth(Double.MAX_VALUE);

        saveManagerGUI = new SaveManagerView(sceneManager,this);
        sceneManager.getRoot().getChildren().add(saveManagerGUI.getRoot());

        manageSaves = new Button("Manage Saved Games");
        manageSaves.getStyleClass().add("button");
        manageSaves.setMaxWidth(Double.MAX_VALUE);
        manageSaves.setOnAction(e -> {
            saveManagerGUI.show();
            root.setVisible(false);
            glassPane.setVisible(false);
        });

        statusLabel = new Label("Adjust the sound settings or manage saves here.");
        statusLabel.setWrapText(true);
        statusLabel.getStyleClass().add("menu-hint");
        statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
        statusLabel.setVisible(false);

        panel.getChildren().addAll(header, subTitle, musicRow, effectsRow, manageSaves, statusLabel);
        root.getChildren().add(panel);

        root.setVisible(false);
    }

    private double currentMusicVolume() {
        try {
            Field field = AudioManager.class.getDeclaredField("mainThemePlayer");
            field.setAccessible(true);
            Object player = field.get(null);
            return player instanceof MediaPlayer ? ((MediaPlayer) player).getVolume() : 0.28;
        } catch (ReflectiveOperationException ex) {
            return 0.28;
        }
    }

    private double currentEffectsVolume() {
        try {
            Field field = AudioManager.class.getDeclaredField("battleStartClip");
            field.setAccessible(true);
            Object clip = field.get(null);
            return clip instanceof AudioClip ? ((AudioClip) clip).getVolume() : 0.82;
        } catch (ReflectiveOperationException ex) {
            return 0.82;
        }
    }

    private void updateMusicVolume(double volume) {
        try {
            Field field = AudioManager.class.getDeclaredField("mainThemePlayer");
            field.setAccessible(true);
            Object player = field.get(null);
            if (player instanceof MediaPlayer) {
                ((MediaPlayer) player).setVolume(clamp(volume));
            }
        } catch (ReflectiveOperationException ex) {
        }
    }

    private void updateEffectsVolume(double volume) {
        try {
            Field field = AudioManager.class.getDeclaredField("battleStartClip");
            field.setAccessible(true);
            Object clip = field.get(null);
            if (clip instanceof AudioClip) {
                ((AudioClip) clip).setVolume(clamp(volume));
            }
        } catch (ReflectiveOperationException ex) {
        }
        try {
            Field field = AudioManager.class.getDeclaredField("leviathanDestroyedPlayer");
            field.setAccessible(true);
            Object player = field.get(null);
            if (player instanceof MediaPlayer) {
                ((MediaPlayer) player).setVolume(clamp(volume));
            }
        } catch (ReflectiveOperationException ex) {
        }
    }

    private double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public SaveManagerView getSaveManagerGUI(){
        return saveManagerGUI;
    }

    @Override
    public void show() {
        saveManagerGUI.getRoot().setVisible(false);
        saveManagerGUI.getGlassPane().setVisible(false);
        root.setVisible(true);
        glassPane.setVisible(true);
        glassPane.toFront();
        root.toFront();
        closeButton.requestFocus();
    }

    @Override
    public void hide() {
        root.setVisible(false);
        glassPane.setVisible(false);
        if (parent != null) {
            parent.show();
        }
    }

    public boolean isVisible() {
        return root.isVisible();
    }
}