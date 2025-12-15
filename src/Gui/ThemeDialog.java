package Gui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class ThemeDialog extends JDialog {
    private static final Color GOLD = new Color(212, 175, 55);
    private static final Color DARK = new Color(20, 20, 20);
    private static final Color DARK_LIGH = new Color(40, 40, 40);

    // Konstruktor Private (Kita pakai Static Method biar mudah dipanggil)
    private ThemeDialog(JFrame parent, String title, JComponent content) {
        super(parent, title, true); // Modal = true (blokir window belakang)
        setUndecorated(true); // Hapus border windows bawaan
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DARK);
        mainPanel.setBorder(new LineBorder(GOLD, 2)); // Border Emas
        
        // --- HEADER ---
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 28));
        lblTitle.setForeground(GOLD);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        mainPanel.add(lblTitle, BorderLayout.NORTH);
        
        // --- CONTENT ---
        content.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        mainPanel.add(content, BorderLayout.CENTER);
        
        add(mainPanel);
        pack();
        setLocationRelativeTo(parent);
    }

    // --- 1. NOTIFIKASI BIASA (Game Saved, Invalid Move) ---
    public static void showMessage(JFrame parent, String title, String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        // Pesan Text
        JLabel lblMsg = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
        lblMsg.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblMsg.setForeground(Color.WHITE);
        panel.add(lblMsg, BorderLayout.CENTER);
        
        // Tombol OK
        JButton btnOk = createButton("OK");
        JPanel btnPanel = new JPanel(); 
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(20,0,0,0));
        btnPanel.add(btnOk);
        
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        ThemeDialog dialog = new ThemeDialog(parent, title, panel);
        btnOk.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    // --- 2. KONFIRMASI (Exit, Back to Menu) ---
    public static boolean showConfirm(JFrame parent, String title, String message) {
        final boolean[] result = {false}; // Wrapper untuk return value
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel lblMsg = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
        lblMsg.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblMsg.setForeground(Color.WHITE);
        panel.add(lblMsg, BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0)); 
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(20,0,0,0));
        
        JButton btnNo = createButton("CANCEL");
        JButton btnYes = createButton("CONFIRM");
        
        ThemeDialog dialog = new ThemeDialog(parent, title, panel);
        
        btnNo.addActionListener(e -> { result[0] = false; dialog.dispose(); });
        btnYes.addActionListener(e -> { result[0] = true; dialog.dispose(); });
        
        btnPanel.add(btnNo);
        btnPanel.add(btnYes);
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
        return result[0];
    }

    // --- 3. GAME OVER DIALOG (Play Again / Menu) ---
    public static int showGameOver(JFrame parent, String title, String message) {
        final int[] result = {0}; // 0 = Menu, 1 = Rematch
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel lblMsg = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
        lblMsg.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblMsg.setForeground(Color.WHITE);
        panel.add(lblMsg, BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0)); 
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(25,0,0,0));
        
        JButton btnMenu = createButton("MAIN MENU");
        JButton btnRematch = createButton("PLAY AGAIN");
        
        ThemeDialog dialog = new ThemeDialog(parent, title, panel);
        
        btnMenu.addActionListener(e -> { result[0] = 0; dialog.dispose(); });
        btnRematch.addActionListener(e -> { result[0] = 1; dialog.dispose(); });
        
        btnPanel.add(btnMenu);
        btnPanel.add(btnRematch);
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
        return result[0];
    }

    // --- HELPER STYLE TOMBOL (Sama dengan Menu) ---
    private static JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(120, 40));
        btn.setForeground(GOLD);
        btn.setBackground(DARK_LIGH);
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(GOLD, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(GOLD);
                btn.setForeground(Color.BLACK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(DARK_LIGH);
                btn.setForeground(GOLD);
            }
        });
        return btn;
    }
}