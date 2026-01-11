package Util;

import Logic.BoardLogic;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DataManager {
    // Menggunakan .ser sebagai standar Java Object Serialization
    private static final String SAVE_FOLDER = "Saves";

    // --- SAVE GAME ---
    public static void saveGame(BoardLogic logic, String fileName) {
        try {
            // 1. Pastikan Folder Ada
            File folder = new File(SAVE_FOLDER);
            if (!folder.exists()) {
                folder.mkdirs(); // Buat folder jika belum ada
            }

            // 2. Pastikan Ekstensi .ser
            if (!fileName.endsWith(".ser")) {
                fileName += ".ser";
            }

            // 3. Simpan Objek
            FileOutputStream fileOut = new FileOutputStream(new File(folder, fileName));
            ObjectOutputStream objectOut = new ObjectOutputStream(fileOut);
            
            objectOut.writeObject(logic);
            
            objectOut.close();
            fileOut.close();
            System.out.println("Game saved successfully: " + fileName);

        } catch (Exception ex) {
            ex.printStackTrace();
            System.err.println("Error saving game: " + ex.getMessage());
        }
    }

    // --- LOAD GAME ---
    public static BoardLogic loadGame(File file) {
        try {
            FileInputStream fileIn = new FileInputStream(file);
            ObjectInputStream objectIn = new ObjectInputStream(fileIn);
            
            BoardLogic logic = (BoardLogic) objectIn.readObject();
            
            objectIn.close();
            fileIn.close();
            
            return logic;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // --- GET LIST FILES ---
    public static File[] getSavedFiles() {
        File folder = new File(SAVE_FOLDER);
        if (folder.exists() && folder.isDirectory()) {
            // Ambil file berakhiran .ser
            return folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".ser"));
        }
        return new File[0];
    }

    // --- FORMAT TANGGAL ---
    public static String getFormattedDate(long lastModified) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        return sdf.format(new Date(lastModified));
    }

    // --- DELETE FILE ---
    public static boolean deleteSaveFile(String gameName) {
        if (gameName == null || gameName.isEmpty()) return false;
        if (!gameName.endsWith(".ser")) gameName += ".ser";
        
        File file = new File(SAVE_FOLDER + "/" + gameName);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }

    // --- RENAME FILE ---
    public static boolean renameSaveFile(String oldName, String newName) {
        if (!oldName.endsWith(".ser")) oldName += ".ser";
        if (!newName.endsWith(".ser")) newName += ".ser";

        File oldFile = new File(SAVE_FOLDER + "/" + oldName);
        File newFile = new File(SAVE_FOLDER + "/" + newName);

        if (oldFile.exists() && !newFile.exists()) {
            return oldFile.renameTo(newFile);
        }
        return false;
    }
}