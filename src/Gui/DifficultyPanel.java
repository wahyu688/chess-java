package Gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class DifficultyPanel extends JPanel {
    private ChessFrame parentFrame;
    
    private final Color GOLD_COLOR = new Color(212, 175, 55); 
    private ArrayList<FloatingPiece> backgroundPieces;
    private Timer animationTimer;
    private final String[] chessSymbols = {"♚", "♛", "♜", "♝", "♞", "♟"};

    public DifficultyPanel(ChessFrame frame) {
        this.parentFrame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(20, 20, 20));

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

        JLabel titleLabel = new JLabel("BOT LEVEL");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 60));
        titleLabel.setForeground(GOLD_COLOR);
        add(titleLabel, gbc);

        gbc.insets = new Insets(15, 0, 15, 0); 

        // --- PERBAIKAN DISINI: Ganti finalizeNewGame -> prepareGameConfig ---

        // Easy
        gbc.gridy++;
        JButton easyBtn = createAestheticButton("EASY (Novice)");
        easyBtn.addActionListener(e -> parentFrame.prepareGameConfig(true, 1));
        add(easyBtn, gbc);

        // Medium
        gbc.gridy++;
        JButton medBtn = createAestheticButton("MEDIUM (Intermediate)");
        medBtn.addActionListener(e -> parentFrame.prepareGameConfig(true, 2));
        add(medBtn, gbc);
        
        // Hard
        gbc.gridy++;
        JButton hardBtn = createAestheticButton("HARD (Expert)");
        hardBtn.addActionListener(e -> parentFrame.prepareGameConfig(true, 3));
        add(hardBtn, gbc);

        // Back
        gbc.gridy++;
        gbc.insets = new Insets(50, 0, 0, 0); 
        JButton backBtn = createAestheticButton("BACK");
        backBtn.addActionListener(e -> parentFrame.showGameModeScreen());
        add(backBtn, gbc);
    }

    // --- VISUAL STYLE ---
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
    private void initFloatingPieces() { backgroundPieces = new ArrayList<>(); Random rand = new Random(); for (int i = 0; i < 25; i++) backgroundPieces.add(createRandomPiece(rand, true)); }
    private FloatingPiece createRandomPiece(Random rand, boolean randomY) { FloatingPiece p = new FloatingPiece(); p.symbol = chessSymbols[rand.nextInt(chessSymbols.length)]; p.size = 20 + rand.nextInt(80); p.speed = 0.2 + rand.nextDouble() * 1.0; p.alpha = 10 + rand.nextInt(40); p.x = rand.nextInt(800); p.y = randomY ? rand.nextInt(800) : 850 + p.size; return p; }
    private void updateFloatingPieces() { Random rand = new Random(); for (int i = 0; i < backgroundPieces.size(); i++) { FloatingPiece p = backgroundPieces.get(i); p.y -= p.speed; if (p.y < -50) backgroundPieces.set(i, createRandomPiece(rand, false)); } }
    private class FloatingPiece { String symbol; double x, y, speed; int size, alpha; }

    private JButton createAestheticButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(250, 45)); 
        btn.setForeground(GOLD_COLOR);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (btn.getModel().isRollover()) { g2.setColor(GOLD_COLOR); g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 30, 30); btn.setForeground(Color.BLACK); } 
                else { g2.setColor(new Color(0, 0, 0, 50)); g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 30, 30); g2.setColor(GOLD_COLOR); g2.setStroke(new BasicStroke(1.5f)); g2.drawRoundRect(1, 1, c.getWidth()-3, c.getHeight()-3, 30, 30); btn.setForeground(GOLD_COLOR); }
                super.paint(g, c);
            }
        });
        return btn;
    }
}