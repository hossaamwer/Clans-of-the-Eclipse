package game.gui;

import java.net.URL;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public final class AudioManager {
    private static final String MAIN_THEME = "/Audio/Clash Royale Overtime Music OST.mp3";
    private static final String BATTLE_START = "/Audio/Fight_Bell_Long.mp3";
    private static final String LEVIATHAN_DESTROYED = "/Audio/Leviathan_Battle_Destroyed.mp3";
    private static final double MAIN_THEME_VOLUME = 0.28;

    private static MediaPlayer mainThemePlayer;
    private static MediaPlayer leviathanDestroyedPlayer;
    private static AudioClip battleStartClip;
    private static boolean resumeMainThemeAfterLeviathanAnimation;

    private AudioManager() {
    }

    public static void playMainTheme() {
        if (mainThemePlayer == null) {
            URL themeUrl = AudioManager.class.getResource(MAIN_THEME);
            if (themeUrl == null) {
                System.err.println("Missing audio resource: " + MAIN_THEME);
                return;
            }

            mainThemePlayer = new MediaPlayer(new Media(themeUrl.toExternalForm()));
            mainThemePlayer.setCycleCount(MediaPlayer.INDEFINITE);
            mainThemePlayer.setVolume(MAIN_THEME_VOLUME);
        }

        mainThemePlayer.play();
    }

    public static void playBattleStart() {
        if (battleStartClip == null) {
            URL clipUrl = AudioManager.class.getResource(BATTLE_START);
            if (clipUrl == null) {
                System.err.println("Missing audio resource: " + BATTLE_START);
                return;
            }

            battleStartClip = new AudioClip(clipUrl.toExternalForm());
            battleStartClip.setVolume(1.0);
        }

        battleStartClip.play();
    }

    public static void playLeviathanBattleDestroyed() {
        URL clipUrl = AudioManager.class.getResource(LEVIATHAN_DESTROYED);
        if (clipUrl == null) {
            System.err.println("Missing audio resource: " + LEVIATHAN_DESTROYED);
            return;
        }

        resumeMainThemeAfterLeviathanAnimation = resumeMainThemeAfterLeviathanAnimation
                || (mainThemePlayer != null && mainThemePlayer.getStatus() == MediaPlayer.Status.PLAYING);

        if (resumeMainThemeAfterLeviathanAnimation) {
            mainThemePlayer.pause();
        }

        if (leviathanDestroyedPlayer != null) {
            leviathanDestroyedPlayer.stop();
            leviathanDestroyedPlayer.dispose();
        }

        MediaPlayer roarPlayer = new MediaPlayer(new Media(clipUrl.toExternalForm()));
        leviathanDestroyedPlayer = roarPlayer;
        roarPlayer.setVolume(0.82);
        roarPlayer.setOnEndOfMedia(() -> disposeLeviathanBattleDestroyed(roarPlayer));
        roarPlayer.setOnError(() -> {
            System.err.println("Unable to play audio resource: " + LEVIATHAN_DESTROYED);
            disposeLeviathanBattleDestroyed(roarPlayer);
        });
        roarPlayer.play();
    }

    public static void resumeMainThemeAfterLeviathanAnimation() {
        if (leviathanDestroyedPlayer != null) {
            leviathanDestroyedPlayer.stop();
            leviathanDestroyedPlayer.dispose();
            leviathanDestroyedPlayer = null;
        }

        if (resumeMainThemeAfterLeviathanAnimation && mainThemePlayer != null) {
            mainThemePlayer.play();
        }

        resumeMainThemeAfterLeviathanAnimation = false;
    }

    private static void disposeLeviathanBattleDestroyed(MediaPlayer finishedPlayer) {
        if (leviathanDestroyedPlayer != finishedPlayer) {
            finishedPlayer.dispose();
            return;
        }

        leviathanDestroyedPlayer.dispose();
        leviathanDestroyedPlayer = null;
    }

}
