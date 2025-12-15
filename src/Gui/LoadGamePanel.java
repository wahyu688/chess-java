package Gui;

import Util.DataManager;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Random;

public class LoadGamePanel extends JPanel {
    private ChessFrame parentFrame;
    private DefaultListModel<String> listModel;
    private JList<String> gameList;
    private File[] files; 

    // Tema Aesthetic
    private final Color GOLD_COLOR = new Color(212, 175, 55); 
    private final Color DARK_BG = new Color(20, 20, 20);
    
    private ArrayList<FloatingPiece> backgroundPieces;
    private Timer animationTimer;
    private final String[] chessSymbols = {"♚", "♛", "♜", "♝", "♞", "♟"};

    public LoadGamePanel(ChessFrame frame) {
        this.parentFrame = frame;
        setLayout(new GridBagLayout());
        setBackground(DARK_BG);

        initFloatingPieces();
        animationTimer = new Timer(16, e -> {
            updateFloatingPieces();
            repaint();
        });
        animationTimer.start();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0); 
        gbc.fill = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("MANAGE SAVES");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 50));
        titleLabel.setForeground(GOLD_COLOR);
        add(titleLabel, gbc);

        // --- LIST AREA ---
        gbc.gridy++;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 50, 20, 50);

        listModel = new DefaultListModel<>();
        gameList = new JList<>(listModel);
        gameList.setFont(new Font("SansSerif", Font.PLAIN, 18));
        gameList.setBackground(new Color(0, 0, 0, 80)); 
        gameList.setForeground(Color.WHITE);
        gameList.setSelectionBackground(GOLD_COLOR);
        gameList.setSelectionForeground(Color.BLACK);
        gameList.setOpaque(false);
        
        gameList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Seleksi otomatis saat klik, tidak perlu popup mouse di sini
                // Aksi dilakukan lewat tombol di bawah
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(gameList);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createLineBorder(GOLD_COLOR, 1));
        
        add(scrollPane, gbc);

        // --- BUTTON AREA ---
        gbc.gridy++;
        gbc.weightx = 0; gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 50, 30, 50);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setOpaque(false);

        // 1. Tombol Back (WARNA SUDAH DIPERBAIKI JADI EMAS)
        JButton backBtn = createAestheticButton("BACK TO MENU");
        backBtn.addActionListener(e -> parentFrame.showMainMenu());
        
        // 2. Tombol Delete
        JButton deleteBtn = createAestheticButton("DELETE");
        deleteBtn.addActionListener(e -> handleDeleteAction());

        // 3. Tombol Rename
        JButton renameBtn = createAestheticButton("RENAME");
        renameBtn.addActionListener(e -> handleRenameAction());

        // 4. Tombol Load
        JButton loadBtn = createAestheticButton("LOAD");
        loadBtn.addActionListener(e -> handleLoadAction());

        btnPanel.add(backBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(renameBtn);
        btnPanel.add(loadBtn);
        
        add(btnPanel, gbc);
    }

    public void refreshGameList() {
        listModel.clear();
        files = DataManager.getSavedFiles();
        if (files != null) {
            for (File f : files) {
                String name = f.getName().replace(".dat", "");
                String display = String.format(" %-20s  |  %s", name, DataManager.getFormattedDate(f.lastModified()));
                listModel.addElement(display);
            }
        }
    }

    // --- ACTIONS ---

    private void handleLoadAction() {
        int index = gameList.getSelectedIndex();
        if (index == -1) return;
        File selectedFile = files[index];
        parentFrame.loadGameFromPath(selectedFile);
    }

    private void handleDeleteAction() {
        int index = gameList.getSelectedIndex();
        if (index == -1) return;

        String fileName = files[index].getName().replace(".dat", "");
        boolean confirm = ThemeDialog.showConfirm(parentFrame, "DELETE GAME", "Are you sure you want to delete\n'" + fileName + "'?");
        if (confirm) {
            if (DataManager.deleteSaveFile(fileName)) {
                refreshGameList();
            } else {
                ThemeDialog.showMessage(parentFrame, "ERROR", "Failed to delete file.");
            }
        }
    }

    private void handleRenameAction() {
        int index = gameList.getSelectedIndex();
        if (index == -1) return;

        String oldName = files[index].getName().replace(".dat", "");
        
        // PANGGIL DIALOG CUSTOM BARU
        showCustomRenameDialog(oldName);
    }

    // --- FITUR BARU: CUSTOM RENAME DIALOG (AESTHETIC) ---
    private void showCustomRenameDialog(String currentName) {
        JDialog dialog = new JDialog(parentFrame, "Rename Game", true);
        dialog.setUndecorated(true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(new LineBorder(GOLD_COLOR, 2));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0; gbc.gridy = 0;
        
        JLabel lbl = new JLabel("RENAME GAME");
        lbl.setFont(new Font("Serif", Font.BOLD, 24));
        lbl.setForeground(GOLD_COLOR);
        panel.add(lbl, gbc);
        
        gbc.gridy++;
        JTextField nameField = new JTextField(currentName, 15); // Pre-filled
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        nameField.setBackground(new Color(50, 50, 50));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(GOLD_COLOR);
        nameField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(GOLD_COLOR, 1), 
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        // Select all text biar gampang edit
        nameField.selectAll();
        panel.add(nameField, gbc);
        
        // Buttons
        gbc.gridy++;
        gbc.insets = new Insets(20, 0, 0, 0);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setOpaque(false);
        
        JButton btnCancel = createDialogButton("CANCEL");
        btnCancel.addActionListener(e -> dialog.dispose());
        
        JButton btnSave = createDialogButton("SAVE");
        btnSave.addActionListener(e -> {
            String newName = nameField.getText().trim();
            if (!newName.isEmpty() && !newName.equals(currentName)) {
                if (DataManager.renameSaveFile(currentName, newName)) {
                    dialog.dispose();
                    refreshGameList();
                    ThemeDialog.showMessage(parentFrame, "SUCCESS", "File renamed.");
                } else {
                    ThemeDialog.showMessage(parentFrame, "ERROR", "Name invalid or exists.");
                }
            } else {
                dialog.dispose(); // No change
            }
        });
        
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        panel.add(btnPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }

    // --- VISUAL STYLES ---
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        for (FloatingPiece p : backgroundPieces) {
            g2d.setColor(new Color(255, 255, 255, p.alpha));
            g2d.setFont(new Font("Serif", Font.PLAIN, p.size));
            g2d.drawString(p.symbol, (int)p.x, (int)p.y);
        }
        RadialGradientPaint vignette = new RadialGradientPaint(getWidth()/2f, getHeight()/2f, getWidth(), new float[]{0.0f, 1.0f}, new Color[]{new Color(0,0,0,0), new Color(0,0,0,220)});
        g2d.setPaint(vignette);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
    private void initFloatingPieces() { backgroundPieces = new ArrayList<>(); Random rand = new Random(); for (int i = 0; i < 20; i++) backgroundPieces.add(createRandomPiece(rand, true)); }
    private FloatingPiece createRandomPiece(Random rand, boolean randomY) { FloatingPiece p = new FloatingPiece(); p.symbol = chessSymbols[rand.nextInt(chessSymbols.length)]; p.size = 20 + rand.nextInt(80); p.speed = 0.2 + rand.nextDouble() * 1.0; p.alpha = 10 + rand.nextInt(40); p.x = rand.nextInt(800); p.y = randomY ? rand.nextInt(800) : 850 + p.size; return p; }
    private void updateFloatingPieces() { Random rand = new Random(); for (int i = 0; i < backgroundPieces.size(); i++) { FloatingPiece p = backgroundPieces.get(i); p.y -= p.speed; if (p.y < -50) backgroundPieces.set(i, createRandomPiece(rand, false)); } }
    private class FloatingPiece { String symbol; double x, y, speed; int size, alpha; }

    // Helper untuk tombol utama
    private JButton createAestheticButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12)); 
        btn.setPreferredSize(new Dimension(120, 40)); 
        setupButtonStyle(btn);
        return btn;
    }

    // Helper untuk tombol dialog kecil
    private JButton createDialogButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(100, 35));
        setupButtonStyle(btn);
        return btn;
    }

    // Shared style logic
    private void setupButtonStyle(JButton btn) {
        btn.setForeground(GOLD_COLOR);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (btn.getModel().isRollover()) { g2.setColor(GOLD_COLOR); g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20); btn.setForeground(Color.BLACK); } 
                else { g2.setColor(new Color(0, 0, 0, 50)); g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20); g2.setColor(GOLD_COLOR); g2.setStroke(new BasicStroke(1.5f)); g2.drawRoundRect(1, 1, c.getWidth()-3, c.getHeight()-3, 20, 20); btn.setForeground(GOLD_COLOR); }
                super.paint(g, c);
            }
        });
    }
}