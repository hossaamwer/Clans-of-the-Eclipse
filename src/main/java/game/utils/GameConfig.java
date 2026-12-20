package game.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import game.enums.Clan;

public class GameConfig {

    private static Properties gameProperties;
    private static Properties scoreProperties;
    private static Properties unitProperties;

    static {
        gameProperties = new Properties();
        scoreProperties = new Properties();
        unitProperties = new Properties();
        loadProperties(gameProperties, "ClansOfTheEclipseGame.properties");
        loadProperties(scoreProperties, "ClansOfTheEclipseRewards.properties");
        loadProperties(unitProperties, "ClansOfTheEclipseUnitsDistribution.properties");
    }

    private static void loadProperties(Properties props, String filename) {
        String resourcePath = "config/" + filename;
        try (InputStream input = GameConfig.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new RuntimeException("Missing config resource: " + resourcePath);
            }
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config: " + filename, e);
        }
    }

    public static String getGameName() {
        return gameProperties.getProperty("game.name");
    }

    public static int getGameRounds() {
        return Integer.parseInt(gameProperties.getProperty("game.rounds"));
    }

    public static int getGamePlayers() {
        return Integer.parseInt(gameProperties.getProperty("game.players"));
    }

    public static int getStartingDrawCount() {
        return Integer.parseInt(gameProperties.getProperty("round.starting.draw.count"));
    }

    public static int getDrawIncrementPerRound() {
        return Integer.parseInt(gameProperties.getProperty("round.draw.increment.per.round"));
    }

    public static int getUnitCount(String type) {
        return Integer.parseInt(unitProperties.getProperty("unit." + type + ".count"));
    }

    public static int getUnitCount(String clan, String power) {
        return Integer.parseInt(unitProperties.getProperty("unit." + clan + "." + power + ".count"));
    }

    public static Map<Integer,Integer> getUnits(String clanName) {
        Map<Integer,Integer> units = new HashMap<>();
        for (Object key : unitProperties.keySet()) {
            String s = (String) key;
            if (s.contains("unit." + clanName) && '0'<=s.charAt(6+clanName.length()) && s.charAt(6+clanName.length())<='9') {
                String power = "";
                for (int i = 6+clanName.length(); i < s.length() && '0'<=s.charAt(i) && s.charAt(i)<='9'; i++) {
                    power = power + s.charAt(i);
                }
                units.put(Integer.parseInt(power), Integer.parseInt(unitProperties.getProperty(s)));
            }
        }
        return units;
    }

    public static int getBattleHierarchyRank(String unitType) {
        for (int i = 1; i <= 7; i++) {
            if (unitType.equals(gameProperties.getProperty("battle.hierarchy." + i)))
                return i;
        }
        return -1;
    }

    public static String[] getDeclaredIdentitites() {
        return gameProperties.getProperty("shapeshifter.allowed.identities", "").split(",");
    }

    public static int getBonus(String key) {
        return Integer.parseInt(scoreProperties.getProperty("bonus." + key));
    }

    public static int getScore(String key) {
        return Integer.parseInt(scoreProperties.getProperty("score." + key));
    }

    public static int getCorrectProphecyMultiplier() {
        return Integer.parseInt(scoreProperties.getProperty("score.correct.prophecy.multiplier"));
    }

    public static int getIncorrectProphecyPenaltyMultiplier() {
        return Integer.parseInt(scoreProperties.getProperty("score.incorrect.prophecy.penalty.multiplier"));
    }

    public static int getZeroProphecyCorrectMultiplier() {
        return Integer.parseInt(scoreProperties.getProperty("score.zero.prophecy.correct.multiplier"));
    }

    public static int getZeroProphecyIncorrectMultiplier() {
        return Integer.parseInt(scoreProperties.getProperty("score.zero.prophecy.incorrect.multiplier"));
    }

    public static boolean isBonusRequiresCorrectProphecy() {
        return Boolean.parseBoolean(scoreProperties.getProperty("bonus.requires.correct.prophecy"));
    }

    public static int getCaptureKingBonus(Clan clan) {
        return Integer.parseInt(scoreProperties.getProperty("bonus.capture.king." + clan.name().toLowerCase()));
    }

    public static int getOverlordDefeatsRaiderBonus() {
        return Integer.parseInt(scoreProperties.getProperty("bonus.overlord.defeats.raider"));
    }

    public static int getOracleDefeatsOverlordBonus() {
        return Integer.parseInt(scoreProperties.getProperty("bonus.oracle.defeats.overlord"));
    }
}
