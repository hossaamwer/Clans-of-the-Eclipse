package game.engine;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URISyntaxException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import game.exceptions.PathUnwriteableException;
import game.exceptions.existentSaveNameException;
import game.exceptions.invalidFileNameOSException;
import game.exceptions.invalidSaveLengthException;
import game.model.GameStatus;

public class SaveManager {

    /*
     * 
     * guide to using the SaveManager class:
     * - (return type bool) saveGame(GameStatus status, String saveName) saves game.
     * can also overwrite if save already exists. returns false if save fails
     * - (return type bool) deleteSave(String saveName) deletes a saved game.
     * returns false if delete fails or save already doesnt exist
     * - (return type GameStatus) loadGame(String saveName) loads save. retruns game
     * status of saved game, null if save corrupted
     * - (return type bool) checkValidSave(String saveName) returns true if the save
     * files are complete. false otherwise (call before loading)
     * - (return tipe list of strings) getSaveList() returns list of saved games
     * regardless of whether or not they are valid
     * 
     */
    private static final String[] pathToSaves = { "src", "main", "resources", "savedGames" };
    private static final String[] pathToBak = { "src", "main", "resources", "configBackup" };
    private static final String[] pathToConfig = { "src", "main", "resources", "config" };
    private static final String[] pathToSheet = { "src", "main", "resources", "scoresheet.txt" };

    private static final String[] configFiles = { "ClansOfTheEclipseGame.properties",
            "ClansOfTheEclipseRewards.properties",
            "ClansOfTheEclipseUnitsDistribution.properties" };

    public static boolean saveGame(GameStatus status, String saveName) {

        try {
            Path root = getRoot();
            Path savePath = newSave(root, saveName);
            Path configFolder = savePath.resolve("config");
            Path ogConfig = resolveList(root, pathToConfig);
            File ogScoreSheet = resolveList(root, pathToSheet).toFile();
            File copyScoreSheet = savePath.resolve("scoresheet.txt").toFile();

            if (ogScoreSheet.exists()) {
                Files.copy(ogScoreSheet.toPath(), copyScoreSheet.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            } else if (copyScoreSheet.exists()) {
                Files.delete(copyScoreSheet.toPath());
            }

            for (String s : configFiles) {
                File og = new File(ogConfig.resolve(s).toString());
                File copy = new File(configFolder.resolve(s).toString());

                Files.copy(og.toPath(), copy.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }

            FileOutputStream fos = new FileOutputStream(savePath.resolve("SerialData.ser").toString());
            ObjectOutputStream oos = new ObjectOutputStream(fos);

            oos.writeObject(status);

            fos.close();
            oos.close();

            return true;
        } catch (Exception e) {
            System.err.println("Could not save: " + e + e.getMessage());
            return false;
        }
    }

    public static boolean checkValidSave(String saveName) {
        try {
            Path root = getRoot();
            Path savePath = getSave(root, saveName);
            Path configFolder = savePath.resolve("config");
            File serialData = savePath.resolve("SerialData.ser").toFile();

            if (savePath.toFile().exists() && configFolder.toFile().exists() && configFolder.toFile().isDirectory()
                    && serialData.exists() && isValidSerFile(serialData.toPath())) {

                for (String s : configFiles)
                    if (!configFolder.resolve(s).toFile().exists())
                        return false;

                return true;
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
        return false;
    }

    public static boolean deleteSave(String saveName) {
        try {

            Path root = getRoot();
            Path savePath = getSave(root, saveName);

            return deleteAllContent(savePath) && Files.deleteIfExists(savePath);

        } catch (Exception e) {
            System.err.println("Delete Failed: " + e + e.getMessage());
            return false;
        }
    }

    public static boolean renameSave(String oldName, String newName) {
        try {

            Path root = getRoot();
            Path oldPath = getSave(root, oldName);
            Path newPath = getSave(root, newName);

            newPath.toFile().mkdir();

            if (copy(oldPath, newPath)) {
                return deleteSave(oldName);
            } else {
                deleteSave(newName);
                return false;
            }

        } catch (Exception e) {
            System.err.println("Rename Failed: " + e + e.getMessage());
            return false;
        }
    }

    private static boolean copy(Path oldPath, Path newPath) {
        try {
            boolean success = true;
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(oldPath)) {
                for (Path file : stream) {
                    if (Files.isDirectory(file)) {
                        Path equivalent = newPath.resolve(file.getFileName().toString());
                        equivalent.toFile().mkdir();
                        success &= copy(file, equivalent);
                    } else {
                        Files.copy(file, newPath.resolve(file.getFileName().toString()),
                                StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
            return success;
        } catch (Exception e) {
            return false;
        }
    }

    public static GameStatus loadGame(String saveName) {
        try {
            Path root = getRoot();
            Path savePath = getSave(root, saveName);
            Path configFolder = savePath.resolve("config");
            Path ogConfig = resolveList(root, pathToConfig);
            File ogScoreSheet = resolveList(root, pathToSheet).toFile();
            File copyScoreSheet = savePath.resolve("scoresheet.txt").toFile();

            if (copyScoreSheet.exists()) {
                Files.copy(copyScoreSheet.toPath(), ogScoreSheet.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            } else if (ogScoreSheet.exists()) {
                Files.delete(ogScoreSheet.toPath());
            }

            for (String s : configFiles) {
                File og = new File(ogConfig.resolve(s).toString());
                File copy = new File(configFolder.resolve(s).toString());

                Files.copy(copy.toPath(), og.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }

            GameStatus status;

            FileInputStream fis = new FileInputStream(savePath.resolve("SerialData.ser").toString());
            ObjectInputStream ois = new ObjectInputStream(fis);

            status = (GameStatus) ois.readObject();

            fis.close();
            ois.close();

            return status;

        } catch (Exception e) {
            System.err.println("Error: Save Unreadable: " + e + e.getMessage());
            return null;
        }

    }

    public static List<String> getSaveList() {
        try {
            List<String> saveList = new ArrayList<>();
            Path savePath = resolveList(getRoot(), pathToSaves);

            try (DirectoryStream<Path> stream = Files.newDirectoryStream(savePath)) {
                for (Path file : stream) {
                    if (Files.isDirectory(file)) {
                        saveList.add(file.getFileName().toString());
                    }
                }
            }
            return saveList;

        } catch (Exception e) {
            System.err.println("Failed to read save list: " + e + e.getMessage());
        }

        return null;
    }

    public static boolean restoreConfigBackup() {
        try {
            Path root = getRoot();
            Path ogConfig = resolveList(root, pathToConfig);
            Path backup = resolveList(root, pathToBak);

            return copy(backup, ogConfig);

        } catch (Exception e) {
            System.err.println("Restoration Failed:" + e + e.getMessage());
            return false;
        }
    }

    public static boolean deleteScoresheet() {
        try {
            File scoresheet = resolveList(getRoot(), pathToSheet).toFile();
            if (scoresheet.exists()) {
                return Files.deleteIfExists(scoresheet.toPath().toAbsolutePath());
            } else
                return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static Path getRoot() throws URISyntaxException {
        return Path.of(SaveManager.class.getProtectionDomain()
                .getCodeSource()
                .getLocation()
                .toURI())
                .getParent().getParent();
    }

    private static Path getSave(Path root, String saveName) {
        return resolveList(root, pathToSaves).resolve(saveName);
    }

    private static Path newSave(Path root, String saveName) {
        try {
            Path savePath = getSave(root, saveName);

            File folder = savePath.toFile();

            File configFolder = new File(savePath.resolve("config").toString());

            folder.mkdir();
            configFolder.mkdir();

            if (!folder.exists() || !configFolder.exists()) {
                throw new PathUnwriteableException("Could not write to " + savePath);
            }

            return savePath;

        } catch (Exception e) {
            throw e;
        }

    }

    private static boolean deleteAllContent(Path p) {
        try {
            boolean success = true;
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(p)) {
                for (Path file : stream) {
                    if (Files.isDirectory(file)) {
                        success &= deleteAllContent(file);
                        success &= Files.deleteIfExists(file.toAbsolutePath());
                    } else {
                        success &= Files.deleteIfExists(file.toAbsolutePath());
                    }
                }
            }
            return success;
        } catch (Exception e) {
            return false;
        }
    }

    private static Path resolveList(Path root, String[] folders) {
        Path ret = Paths.get(root.toString());
        for (String s : folders) {
            ret = ret.resolve(s);
        }
        return ret;
    }

    private static boolean isValidSerFile(Path serPath) {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(serPath.toString()))) {
            short magic = dis.readShort();
            short version = dis.readShort();
            return magic == (short) 0xACED && version == (short) 0x0005;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isValidFileNameOS(String in) {

        char[] forbiddenChars = { '<', '>', ':', '\"', '/', '\\', '|', '?', '*' };
        String[] forbiddenNames = { "con", "prn", "aux", "nul",
                "com1", "com2", "com3", "com4", "com5", "com6", "com7", "com8", "com9",
                "lpt1", "lpt2", "lpt3", "lpt4", "lpt5", "lpt6", "lpt7", "lpt8", "lpt9" };

        if (Arrays.asList(forbiddenNames).contains(in)) {
            return false;
        }
        for (char c : forbiddenChars) {
            if (in.contains(Character.toString(c)))
                return false;
        }
        for (char c : in.toCharArray()) {
            if (0 <= c && c <= 31)
                return false;
        }

        return true;

    }

    public static boolean validateSaveName(String in)
            throws invalidFileNameOSException, invalidSaveLengthException, existentSaveNameException {

        in = in.toLowerCase();

        List<String> prev = getSaveList();
        for (int i = 0; i < prev.size(); i++)
            prev.set(i, prev.get(i).toLowerCase());

        if (prev.contains(in)) {
            throw new existentSaveNameException(in);
        }

        if (in.length() < 1 || in.length() > 25) {
            throw new invalidSaveLengthException(in.length() + "");
        }

        if (!isValidFileNameOS(in)) {
            throw new invalidFileNameOSException("not allowed");
        }

        return true;
    }
}
