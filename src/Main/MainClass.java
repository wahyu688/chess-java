package Main;

import Gui.ChessFrame;
import javax.swing.SwingUtilities;

public class MainClass {
    public static void main(String[] args) {
        // Menjalankan GUI di Thread yang aman (EDT)
        SwingUtilities.invokeLater(() -> {
            new ChessFrame();
        });
    }
}