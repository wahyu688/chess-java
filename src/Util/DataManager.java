package Util;

import Logic.BoardLogic;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DataManager {
    private static final String SAVE_FOLDER = "saves";

    static {
        File folder = new File(SAVE_FOLDER);
        if (!folder.exists()) {
            folder.mkdir();
        }
    }

    public static void saveGame(BoardLogic board, String fileName) {
        if (!fileName.endsWith(".dat")) fileName += ".dat";
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FOLDER + "/" + fileName))) {
            oos.writeObject(board);
            System.out.println("Game saved: " + fileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static BoardLogic loadGame(File file) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (BoardLogic) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return null;
        }
    }

    public static File[] getSavedFiles() {
        File folder = new File(SAVE_FOLDER);
        if (folder.exists() && folder.isDirectory()) {
            return folder.listFiles((dir, name) -> name.endsWith(".dat"));
        }
        return new File[0];
    }

    public static String getFormattedDate(long lastModified) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        return sdf.format(new Date(lastModified));
    }

    // --- FITUR BARU: DELETE SAVE FILE ---
    public static boolean deleteSaveFile(String gameName) {
        if (gameName == null || gameName.isEmpty()) return false;
        if (!gameName.endsWith(".dat")) gameName += ".dat";
        
        File file = new File(SAVE_FOLDER + "/" + gameName);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }

    // --- FITUR BARU: RENAME SAVE FILE ---
    public static boolean renameSaveFile(String oldName, String newName) {
        if (!oldName.endsWith(".dat")) oldName += ".dat";
        if (!newName.endsWith(".dat")) newName += ".dat";

        File oldFile = new File(SAVE_FOLDER + "/" + oldName);
        File newFile = new File(SAVE_FOLDER + "/" + newName);

        if (oldFile.exists() && !newFile.exists()) {
            return oldFile.renameTo(newFile);
        }
        return false;
    }
}