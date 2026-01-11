package Gui;

import Logic.BoardLogic;
import Models.Piece;
import Models.Pawn;
import Util.DataManager; 
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.List;

public class BoardPanel extends JPanel {
    private ChessFrame parentFrame; 
    private BoardLogic boardLogic;
    
    private ChessButton[][] squares = new ChessButton[8][8];
    private Piece selectedPiece = null;
    private List<Point> suggestedMoves = new ArrayList<>();
    
    private int currentTheme = 0; 
    private ImageIcon binusIcon;  
    
    private final Color selectedColor = new Color(255, 255, 100); 
    private final Color checkColor = new Color(255, 100, 100);    

    private final Color pieceColor1 = new Color(204, 0, 0); 
    private final Color pieceColor2 = Color.BLACK;          

    public BoardPanel(ChessFrame parent) {
        this.parentFrame = parent;
        this.boardLogic = new BoardLogic();
        setLayout(new GridLayout(8, 8));
        
        loadResources(); 
        initializeBoardUI();
        refreshBoard();
    }

    private void loadResources() {
        try {
            File f = new File("binus_tile.png");
            if (f.exists()) {
                Image img = ImageIO.read(f);
                Image scaledImg = img.getScaledInstance(85, 85, Image.SCALE_SMOOTH);
                binusIcon = new ImageIcon(scaledImg);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setTheme(int themeId) {
        this.currentTheme = themeId;
        refreshBoard();
    }

    public BoardLogic getBoardLogic() { return this.boardLogic; }

    private void initializeBoardUI() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                ChessButton button = new ChessButton();
                button.setFont(new Font("SansSerif", Font.BOLD, 55));
                button.setFocusPainted(false);
                button.setHorizontalTextPosition(JButton.CENTER);
                button.setVerticalTextPosition(JButton.CENTER);
                button.setBorderPainted(true);
                button.setBorder(new LineBorder(Color.BLACK, 1));

                final int r = row;
                final int c = col;
                button.addActionListener(e -> handleSquareClick(r, c));

                squares[row][col] = button;
                add(button);
            }
        }
    }

    public void refreshBoard() {
        Color light, dark;
        if (currentTheme == 1) { 
            light = Color.WHITE;
            dark = Color.WHITE; 
        } else { 
            light = new Color(240, 217, 181); 
            dark = new Color(181, 136, 99);   
        }

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                ChessButton btn = squares[row][col];
                
                btn.setIcon(null); 
                btn.setBorder(new LineBorder(Color.BLACK, 1));
                
                if ((row + col) % 2 == 0) {
                    btn.setBackground(light);
                } else {
                    btn.setBackground(dark);
                    if (currentTheme == 1) btn.setIcon(binusIcon); 
                }

                boolean isHint = false;
                boolean isCapture = false;
                if (isSuggestedMove(row, col)) {
                    isHint = true;
                    if (boardLogic.getPieceAt(row, col) != null) {
                        isCapture = true;
                    }
                }
                btn.setHintStatus(isHint, isCapture);

                if (selectedPiece != null && selectedPiece.getX() == row && selectedPiece.getY() == col) {
                    btn.setBackground(selectedColor);
                }

                Piece p = boardLogic.getPieceAt(row, col);
                if (p != null) {
                    btn.setText(getUnicodeSymbol(p));
                    
                    if (currentTheme == 1) {
                        btn.setForeground(p.getColor().equals("Putih") ? pieceColor1 : pieceColor2);
                    } else {
                        btn.setForeground(p.getColor().equals("Putih") ? Color.WHITE : Color.BLACK);
                    }

                    if (p instanceof Models.King && boardLogic.isKingInCheck(p.getColor())) {
                        btn.setBackground(checkColor);
                    }
                } else {
                    btn.setText("");
                }
            }
        }
        repaint(); 
    }
    
    private boolean isSuggestedMove(int r, int c) {
        for (Point p : suggestedMoves) {
            if (p.x == r && p.y == c) return true;
        }
        return false;
    }

    private void handleSquareClick(int row, int col) {
        if (boardLogic.isSinglePlayer() && boardLogic.getCurrentTurn().equals(boardLogic.getBotColor())) {
            return; 
        }

        if (selectedPiece == null) {
            Piece p = boardLogic.getPieceAt(row, col);
            if (p != null) {
                if (!p.getColor().equals(boardLogic.getCurrentTurn())) return;
                selectedPiece = p;
                suggestedMoves = boardLogic.getLegalMovesForPiece(p);
                refreshBoard(); 
            }
        } else {
            Piece movingPiece = selectedPiece;
            boolean success = boardLogic.movePiece(selectedPiece, row, col);
            
            if (success) {
                if (movingPiece instanceof Pawn) {
                    if ((movingPiece.getColor().equals("Putih") && row == 0) || 
                        (movingPiece.getColor().equals("Hitam") && row == 7)) {
                        
                        String[] options = {"Queen", "Rook", "Bishop", "Knight"};
                        int choice = JOptionPane.showOptionDialog(parentFrame,
                            "Promote Pawn to:", "Pawn Promotion",
                            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                            null, options, options[0]);
                        
                        String newType = (choice != -1) ? options[choice] : "Queen";
                        boardLogic.promotePawn(movingPiece, newType);
                    }
                }

                selectedPiece = null;
                suggestedMoves.clear(); 
                refreshBoard();
                
                if (checkGameState()) return;

                if (boardLogic.isSinglePlayer() && boardLogic.getCurrentTurn().equals(boardLogic.getBotColor())) {
                    triggerBotTurn();
                }

            } else {
                Piece clicked = boardLogic.getPieceAt(row, col);
                if (clicked != null && clicked.getColor().equals(selectedPiece.getColor())) {
                    selectedPiece = clicked;
                    suggestedMoves = boardLogic.getLegalMovesForPiece(clicked); 
                    refreshBoard();
                } else {
                    selectedPiece = null;
                    suggestedMoves.clear();
                    refreshBoard();
                }
            }
        }
    }

    private void triggerBotTurn() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                Thread.sleep(500); 
                boardLogic.executeBotMove();
                return null;
            }
            @Override
            protected void done() {
                refreshBoard();
                checkGameState();
            }
        };
        worker.execute();
    }

    private boolean checkGameState() {
        String currentTurn = boardLogic.getCurrentTurn();
        if (boardLogic.isCheckmate(currentTurn)) {
            String winner = currentTurn.equals("Putih") ? "Hitam" : "Putih";
            String title = "CHECKMATE";
            String msg = "Winner: <font color='yellow'>" + winner + "</font>";
            
            if (boardLogic.isSinglePlayer()) {
                if (winner.equals("Putih")) msg = "CONGRATULATIONS!<br>You beat the Bot!";
                else msg = "GAME OVER<br>The Bot won!";
            }
            
            String gameName = boardLogic.getGameName();
            if (gameName != null && !gameName.equals("Untitled")) {
                DataManager.deleteSaveFile(gameName);
            }

            int choice = ThemeDialog.showGameOver(parentFrame, title, msg);
            
            if (choice == 1) { 
                boardLogic.resetBoard();
                refreshBoard();
            } else { 
                parentFrame.showMainMenu();
            }
            return true;
        } 
        else if (boardLogic.isStalemate(currentTurn)) {
            String gameName = boardLogic.getGameName();
            if (gameName != null && !gameName.equals("Untitled")) {
                DataManager.deleteSaveFile(gameName);
            }
            
            ThemeDialog.showMessage(parentFrame, "STALEMATE", "Draw! No legal moves.");
            parentFrame.showMainMenu();
            return true;
        }
        return false;
    }

    private String getUnicodeSymbol(Piece p) {
        String type = p.getClass().getSimpleName();
        switch (type) {
            case "King": return "♚";
            case "Queen": return "♛";
            case "Rook": return "♜";
            case "Bishop": return "♝";
            case "Knight": return "♞";
            case "Pawn": return "♟";
            default: return "?";
        }
    }

    private class ChessButton extends JButton {
        private boolean isHint = false;
        private boolean isCapture = false;

        public void setHintStatus(boolean isHint, boolean isCapture) {
            this.isHint = isHint;
            this.isCapture = isCapture;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (isHint) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 80)); 

                if (isCapture) {
                    int stroke = 5;
                    g2.setStroke(new BasicStroke(stroke));
                    int margin = 8;
                    g2.drawOval(margin, margin, getWidth() - (margin*2), getHeight() - (margin*2));
                } else {
                    int dotSize = getWidth() / 4;
                    int x = (getWidth() - dotSize) / 2;
                    int y = (getHeight() - dotSize) / 2;
                    g2.fillOval(x, y, dotSize, dotSize);
                }
                g2.dispose();
            }
        }
    }
}