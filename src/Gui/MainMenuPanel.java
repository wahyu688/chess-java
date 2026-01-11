package Gui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Random;

public class MainMenuPanel extends JPanel {
    private ChessFrame parentFrame;
    
    // Tema Aesthetic
    private final Color GOLD_COLOR = new Color(212, 175, 55); 
    private final Color DARK_BG = new Color(20, 20, 20);
    
    private ArrayList<FloatingPiece> backgroundPieces;
    private Timer animationTimer;
    private final String[] chessSymbols = {"♚", "♛", "♜", "♝", "♞", "♟"};

    public MainMenuPanel(ChessFrame frame) {
        this.parentFrame = frame;
        setLayout(new GridBagLayout());
        setBackground(DARK_BG);

        initFloatingPieces();
        animationTimer = new Timer(16, e -> {
            updateFloatingPieces();
            repaint();
        });
        animationTimer.start();

        // --- UI UTAMA ---
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 50, 0); 
        gbc.fill = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("CHESS");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 90));
        titleLabel.setForeground(GOLD_COLOR);
        add(titleLabel, gbc);

        gbc.insets = new Insets(15, 0, 15, 0); 
        
        gbc.gridy++;
        JButton newGameBtn = createAestheticButton("NEW GAME");
        // Ganti handler ke method baru
        newGameBtn.addActionListener(e -> showCustomNameDialog());
        add(newGameBtn, gbc);

        gbc.gridy++;
        JButton loadGameBtn = createAestheticButton("LOAD GAME");
        loadGameBtn.addActionListener(e -> parentFrame.showLoadScreen());
        add(loadGameBtn, gbc);

        gbc.gridy++;
        JButton exitBtn = createAestheticButton("EXIT");
        exitBtn.addActionListener(e -> System.exit(0));
        add(exitBtn, gbc);
        
        gbc.gridy++;
        gbc.insets = new Insets(60, 0, 0, 0);
        JLabel creditLabel = new JLabel("Created by Andrew, Adriel, Wahyu", SwingConstants.CENTER);
        creditLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        creditLabel.setForeground(new Color(100, 100, 100));
        add(creditLabel, gbc);
    }

    // --- FITUR BARU: CUSTOM INPUT DIALOG (AESTHETIC) ---
    private void showCustomNameDialog() {
        JDialog dialog = new JDialog(parentFrame, "Enter Name", true);
        dialog.setUndecorated(true); // Hilangkan border window bawaan OS
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(30, 30, 30)); // Sedikit lebih terang dari bg utama
        // Border Emas di sekeliling dialog
        panel.setBorder(new LineBorder(GOLD_COLOR, 2));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0; gbc.gridy = 0;
        
        // Label
        JLabel lbl = new JLabel("ENTER GAME NAME");
        lbl.setFont(new Font("Serif", Font.BOLD, 24));
        lbl.setForeground(GOLD_COLOR);
        panel.add(lbl, gbc);
        
        // Input Field Kustom
        gbc.gridy++;
        JTextField nameField = new JTextField(15);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        nameField.setBackground(new Color(50, 50, 50));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(GOLD_COLOR);
        nameField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(GOLD_COLOR, 1), 
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        panel.add(nameField, gbc);
        
        // Tombol Container (Next & Cancel)
        gbc.gridy++;
        gbc.insets = new Insets(20, 0, 0, 0);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setOpaque(false);
        
        JButton btnCancel = createSmallAestheticButton("CANCEL");
        btnCancel.addActionListener(e -> dialog.dispose());
        
        JButton btnNext = createSmallAestheticButton("NEXT");
        btnNext.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (!name.isEmpty()) {
                dialog.dispose();
                parentFrame.setTempGameName(name);
                parentFrame.showGameModeScreen();
            }
        });
        
        btnPanel.add(btnCancel);
        btnPanel.add(btnNext);
        panel.add(btnPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }

    // Helper untuk tombol kecil di dialog (Reuse logic tombol besar)
    private JButton createSmallAestheticButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(100, 35));
        setupButtonStyle(btn);
        return btn;
    }

    private JButton createAestheticButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(220, 45));
        setupButtonStyle(btn);
        return btn;
    }

    // Logic styling tombol dipisah biar bisa dipakai ulang
    private void setupButtonStyle(JButton btn) {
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
                
                if (btn.getModel().isRollover()) {
                    g2.setColor(GOLD_COLOR);
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20); // Radius
                    btn.setForeground(Color.BLACK); 
                } else {
                    g2.setColor(new Color(0, 0, 0, 50));
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);
                    
                    g2.setColor(GOLD_COLOR);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(1, 1, c.getWidth()-3, c.getHeight()-3, 20, 20);
                    
                    btn.setForeground(GOLD_COLOR);
                }
                super.paint(g, c);
            }
        });
    }

    // --- ANIMASI BACKGROUND ---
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
        
        RadialGradientPaint vignette = new RadialGradientPaint(
                getWidth()/2f, getHeight()/2f, getWidth(),
                new float[]{0.0f, 1.0f},
                new Color[]{new Color(0,0,0,0), new Color(0,0,0,220)}
        );
        g2d.setPaint(vignette);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }

    private void initFloatingPieces() {
        backgroundPieces = new ArrayList<>();
        Random rand = new Random();
        for (int i = 0; i < 25; i++) backgroundPieces.add(createRandomPiece(rand, true));
    }

    private FloatingPiece createRandomPiece(Random rand, boolean randomY) {
        FloatingPiece p = new FloatingPiece();
        p.symbol = chessSymbols[rand.nextInt(chessSymbols.length)];
        p.size = 20 + rand.nextInt(80);
        p.speed = 0.2 + rand.nextDouble() * 1.0;
        p.alpha = 10 + rand.nextInt(40);
        p.x = rand.nextInt(800); 
        p.y = randomY ? rand.nextInt(800) : 850 + p.size; 
        return p;
    }

    private void updateFloatingPieces() {
        Random rand = new Random();
        for (int i = 0; i < backgroundPieces.size(); i++) {
            FloatingPiece p = backgroundPieces.get(i);
            p.y -= p.speed;
            if (p.y < -50) backgroundPieces.set(i, createRandomPiece(rand, false));
        }
    }

    private class FloatingPiece { String symbol; double x, y, speed; int size, alpha; }
}