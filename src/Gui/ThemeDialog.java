package Gui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ThemeDialog extends JDialog {
    private static final Color GOLD = new Color(212, 175, 55);
    private static final Color DARK = new Color(20, 20, 20);
    private static final Color DARK_LIGHT = new Color(40, 40, 40);

    // --- KONSTRUKTOR PRIVATE ---
    private ThemeDialog(JFrame parent, String title, JComponent content) {
        super(parent, title, true); 
        setUndecorated(true); 
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DARK);
        mainPanel.setBorder(new LineBorder(GOLD, 2)); 
        
        // Ukuran minimal agar tombol 3 biji muat
        mainPanel.setPreferredSize(new Dimension(450, 220)); 

        // HEADER
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 28));
        lblTitle.setForeground(GOLD);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 10, 5, 10));
        mainPanel.add(lblTitle, BorderLayout.NORTH);
        
        // CONTENT
        content.setBorder(BorderFactory.createEmptyBorder(5, 20, 20, 20));
        mainPanel.add(content, BorderLayout.CENTER);
        
        add(mainPanel);
        pack();
        setLocationRelativeTo(parent);
    }

    // 1. NOTIFIKASI BIASA
    public static void showMessage(JFrame parent, String title, String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel lblMsg = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
        lblMsg.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblMsg.setForeground(Color.WHITE);
        panel.add(lblMsg, BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(); 
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(15,0,5,0));
        
        JButton btnOk = createButton("OK");
        btnOk.addActionListener(e -> {
            Window win = SwingUtilities.getWindowAncestor(btnPanel);
            if (win != null) win.dispose();
        });
        
        btnPanel.add(btnOk);
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        ThemeDialog dialog = new ThemeDialog(parent, title, panel);
        dialog.setVisible(true);
    }

    // 2. KONFIRMASI 2 TOMBOL
    public static boolean showConfirm(JFrame parent, String title, String message) {
        final boolean[] result = {false};
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel lblMsg = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
        lblMsg.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblMsg.setForeground(Color.WHITE);
        panel.add(lblMsg, BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)); 
        btnPanel.setOpaque(false);
        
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

    // 3. KONFIRMASI SAVE 3 TOMBOL (Cancel, No, Yes)
    // Return: 0 = Cancel, 1 = No, 2 = Yes
    public static int showSaveConfirm(JFrame parent, String title, String message) {
        final int[] result = {0}; 
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel lblMsg = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
        lblMsg.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblMsg.setForeground(Color.WHITE);
        panel.add(lblMsg, BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10)); 
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        JButton btnCancel = createButton("CANCEL");
        JButton btnNo = createButton("NO");
        JButton btnYes = createButton("YES");
        
        // Style Khusus YES
        btnYes.setForeground(Color.BLACK);
        btnYes.setBackground(GOLD); 
        
        ThemeDialog dialog = new ThemeDialog(parent, title, panel);
        
        btnCancel.addActionListener(e -> { result[0] = 0; dialog.dispose(); });
        btnNo.addActionListener(e -> { result[0] = 1; dialog.dispose(); });
        btnYes.addActionListener(e -> { result[0] = 2; dialog.dispose(); });
        
        btnPanel.add(btnCancel);
        btnPanel.add(btnNo);
        btnPanel.add(btnYes);
        
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
        return result[0];
    }

    // 4. GAME OVER DIALOG
    public static int showGameOver(JFrame parent, String title, String message) {
        final int[] result = {0}; 
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel lblMsg = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
        lblMsg.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblMsg.setForeground(Color.WHITE);
        panel.add(lblMsg, BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)); 
        btnPanel.setOpaque(false);
        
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

    // HELPER BUTTON STYLE
    private static JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(100, 35));
        btn.setForeground(GOLD);
        btn.setBackground(DARK_LIGHT);
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(GOLD, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                if (!btn.getText().equals("YES")) {
                    btn.setBackground(GOLD);
                    btn.setForeground(Color.BLACK);
                } else {
                    btn.setBackground(new Color(255, 215, 0)); 
                }
            }
            @Override
            public void mouseExited(MouseEvent evt) {
                if (!btn.getText().equals("YES")) {
                    btn.setBackground(DARK_LIGHT);
                    btn.setForeground(GOLD);
                } else {
                    btn.setBackground(GOLD);
                    btn.setForeground(Color.BLACK);
                }
            }
        });
        return btn;
    }
}