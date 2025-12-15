package Gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class BoardSelectionPanel extends JPanel {
    private ChessFrame parentFrame;
    
    // --- TEMA ---
    private final Color GOLD_COLOR = new Color(212, 175, 55); 
    private ArrayList<FloatingPiece> backgroundPieces;
    private Timer animationTimer;
    private final String[] chessSymbols = {"♚", "♛", "♜", "♝", "♞", "♟"};

    public BoardSelectionPanel(ChessFrame frame) {
        this.parentFrame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(20, 20, 20));

        // Animasi BG
        initFloatingPieces();
        animationTimer = new Timer(16, e -> {
            updateFloatingPieces();
            repaint();
        });
        animationTimer.start();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 40, 0); 
        gbc.fill = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("SELECT BOARD");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 60));
        titleLabel.setForeground(GOLD_COLOR);
        add(titleLabel, gbc);

        gbc.insets = new Insets(15, 0, 15, 0); 

        // --- TOMBOL DEFAULT (COKLAT) ---
        gbc.gridy++;
        // Parameter: Text, ThemeID (0=Default), WarnaPreview1, WarnaPreview2
        JButton defaultBtn = createPreviewButton("DEFAULT (CLASSIC)", 0, new Color(240, 217, 181), new Color(181, 136, 99));
        defaultBtn.addActionListener(e -> parentFrame.finalizeGameStart(0)); // 0 = Default
        add(defaultBtn, gbc);

        // --- TOMBOL BINUS (PUTIH BIRU) ---
        gbc.gridy++;
        // Parameter: Text, ThemeID (1=Binus), WarnaPreview1, WarnaPreview2
        JButton binusBtn = createPreviewButton("BINUS (LATEST)", 1, Color.WHITE, new Color(0, 102, 204));
        binusBtn.addActionListener(e -> parentFrame.finalizeGameStart(1)); // 1 = Binus
        add(binusBtn, gbc);

        // Back
        gbc.gridy++;
        gbc.insets = new Insets(50, 0, 0, 0); 
        JButton backBtn = createSimpleButton("BACK");
        backBtn.addActionListener(e -> parentFrame.showDifficultyScreen()); // Balik ke Difficulty
        add(backBtn, gbc);
    }

    // --- TOMBOL DENGAN PREVIEW BOARD ---
    private JButton createPreviewButton(String text, int themeId, Color c1, Color c2) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 18));
        btn.setPreferredSize(new Dimension(350, 80)); // Lebih besar untuk preview
        btn.setForeground(GOLD_COLOR);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Background Tombol
                if (btn.getModel().isRollover()) {
                    g2.setColor(new Color(212, 175, 55, 50)); // Gold Transparan
                } else {
                    g2.setColor(new Color(0, 0, 0, 80)); // Hitam Transparan
                }
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);

                // Border Emas
                g2.setColor(GOLD_COLOR);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, c.getWidth()-3, c.getHeight()-3, 20, 20);

                // --- PREVIEW KOTAK CATUR (KIRI TOMBOL) ---
                int startX = 20;
                int startY = 15;
                int size = 25; // Ukuran kotak kecil
                
                // Gambar 2x2 kotak catur sebagai preview
                g2.setColor(c1); g2.fillRect(startX, startY, size, size);       // Atas Kiri
                g2.setColor(c2); g2.fillRect(startX+size, startY, size, size);  // Atas Kanan
                g2.setColor(c2); g2.fillRect(startX, startY+size, size, size);  // Bawah Kiri
                g2.setColor(c1); g2.fillRect(startX+size, startY+size, size, size); // Bawah Kanan
                
                // Border untuk preview
                g2.setColor(GOLD_COLOR);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRect(startX, startY, size*2, size*2);

                // Teks Tombol (Digeser ke kanan)
                g2.setColor(GOLD_COLOR);
                if(btn.getModel().isRollover()) g2.setColor(Color.WHITE);
                
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2.drawString(text, startX + (size*2) + 20, (c.getHeight()/2) + 5);
            }
        });
        return btn;
    }

    private JButton createSimpleButton(String text) {
        // Tombol Back biasa (copy style dari panel lain)
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(150, 40));
        btn.setForeground(GOLD_COLOR);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(btn.getModel().isRollover() ? GOLD_COLOR : new Color(0,0,0,50));
                g2.fillRoundRect(0,0,c.getWidth(),c.getHeight(),20,20);
                g2.setColor(GOLD_COLOR);
                g2.drawRoundRect(0,0,c.getWidth()-1,c.getHeight()-1,20,20);
                btn.setForeground(btn.getModel().isRollover() ? Color.BLACK : GOLD_COLOR);
                super.paint(g, c);
            }
        });
        return btn;
    }

    // --- BG ANIMATION (SAMA) ---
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
    private FloatingPiece createRandomPiece(Random rand, boolean randomY) { FloatingPiece p = new FloatingPiece(); p.symbol = chessSymbols[rand.nextInt(chessSymbols.length)]; p.size = 20 + rand.nextInt(80); p.speed = 0.2 + rand.nextDouble(); p.alpha = 10 + rand.nextInt(40); p.x = rand.nextInt(800); p.y = randomY ? rand.nextInt(800) : 850 + p.size; return p; }
    private void updateFloatingPieces() { Random rand = new Random(); for (int i = 0; i < backgroundPieces.size(); i++) { FloatingPiece p = backgroundPieces.get(i); p.y -= p.speed; if (p.y < -50) backgroundPieces.set(i, createRandomPiece(rand, false)); } }
    private class FloatingPiece { String symbol; double x, y, speed; int size, alpha; }
}