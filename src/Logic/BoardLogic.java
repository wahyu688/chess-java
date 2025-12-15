package Logic;

import Models.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.awt.Point;

public class BoardLogic implements Serializable {
    private static final long serialVersionUID = 7L; // Update version
    
    private ArrayList<Piece> pieces;
    private String currentTurn;
    private String gameName;
    
    private boolean isSinglePlayer = false;
    private int botDifficulty = 2; 
    private final String botColor = "Hitam";

    public BoardLogic() {
        pieces = new ArrayList<>();
        this.gameName = "Untitled";
        resetBoard();
    }

    public void resetBoard() {
        pieces.clear();
        this.currentTurn = "Putih"; 

        // Setup Putih (Bawah)
        pieces.add(new Rook("Putih", 7, 0)); pieces.add(new Knight("Putih", 7, 1));
        pieces.add(new Bishop("Putih", 7, 2)); pieces.add(new Queen("Putih", 7, 3));
        pieces.add(new King("Putih", 7, 4)); pieces.add(new Bishop("Putih", 7, 5));
        pieces.add(new Knight("Putih", 7, 6)); pieces.add(new Rook("Putih", 7, 7));
        for(int i=0; i<8; i++) pieces.add(new Pawn("Putih", 6, i));

        // Setup Hitam (Atas)
        pieces.add(new Rook("Hitam", 0, 0)); pieces.add(new Knight("Hitam", 0, 1));
        pieces.add(new Bishop("Hitam", 0, 2)); pieces.add(new Queen("Hitam", 0, 3));
        pieces.add(new King("Hitam", 0, 4)); pieces.add(new Bishop("Hitam", 0, 5));
        pieces.add(new Knight("Hitam", 0, 6)); pieces.add(new Rook("Hitam", 0, 7));
        for(int i=0; i<8; i++) pieces.add(new Pawn("Hitam", 1, i));
    }

    // --- FITUR BARU: PROMOSI PION ---
    public void promotePawn(Piece p, String newType) {
        // Hapus pion lama
        pieces.remove(p);
        
        // Buat bidak baru di posisi yang sama
        Piece newPiece;
        switch(newType) {
            case "Rook": newPiece = new Rook(p.getColor(), p.getX(), p.getY()); break;
            case "Bishop": newPiece = new Bishop(p.getColor(), p.getX(), p.getY()); break;
            case "Knight": newPiece = new Knight(p.getColor(), p.getX(), p.getY()); break;
            case "Queen": 
            default: newPiece = new Queen(p.getColor(), p.getX(), p.getY()); break;
        }
        
        // Masukkan ke papan
        pieces.add(newPiece);
    }

    // --- UPDATE MOVE PIECE (AUTO PROMOTE UNTUK BOT) ---
    public boolean movePiece(Piece p, int newX, int newY) {
        if (!p.getColor().equals(currentTurn)) return false;
        if (p.isValidMove(newX, newY, this)) {
            Piece target = getPieceAt(newX, newY);
            if (target != null && target.getColor().equals(p.getColor())) return false;
            
            // Simpan state untuk Undo (Cek Bunuh Diri)
            int oldX = p.getX(); int oldY = p.getY();
            if (target != null) pieces.remove(target);
            p.setPosition(newX, newY);
            
            if (isKingInCheck(p.getColor())) {
                p.setPosition(oldX, oldY);
                if (target != null) pieces.add(target);
                return false;
            }
            
            // --- DETEKSI PROMOSI PION ---
            // Putih sampai baris 0 ATAU Hitam sampai baris 7
            if (p instanceof Pawn) {
                if ((p.getColor().equals("Putih") && newX == 0) || 
                    (p.getColor().equals("Hitam") && newX == 7)) {
                    
                    // Jika ini Bot, LANGSUNG ubah jadi Queen (biar dia tau langkah ini bagus)
                    // Jika Manusia, biarkan UI yang handle (nanti UI panggil promotePawn)
                    if (isSinglePlayer && p.getColor().equals(botColor)) {
                        promotePawn(p, "Queen");
                    }
                }
            }

            switchTurn();
            return true;
        }
        return false;
    }

    // --- SISANYA SAMA SEPERTI SEBELUMNYA ---
    public BoardLogic createCopy() {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(this); oos.flush(); oos.close();
            ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
            ObjectInputStream ois = new ObjectInputStream(bis);
            return (BoardLogic) ois.readObject();
        } catch (Exception e) { return null; }
    }

    public List<Point> getLegalMovesForPiece(Piece p) {
        List<Point> validMoves = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (p.isValidMove(r, c, this)) {
                    Piece target = getPieceAt(r, c);
                    if (target != null && target.getColor().equals(p.getColor())) continue;
                    int oldX = p.getX(); int oldY = p.getY();
                    if (target != null) pieces.remove(target);
                    p.setPosition(r, c);
                    boolean safe = !isKingInCheck(p.getColor());
                    p.setPosition(oldX, oldY);
                    if (target != null) pieces.add(target);
                    if (safe) validMoves.add(new Point(r, c));
                }
            }
        }
        return validMoves;
    }

    private static class Move implements Serializable {
        int startX, startY, endX, endY;
        public Move(int sx, int sy, int ex, int ey) { this.startX=sx; this.startY=sy; this.endX=ex; this.endY=ey; }
    }

    public void executeBotMove() {
        BoardLogic sim = createCopy();
        Move best = sim.getBestMove(botDifficulty);
        if(best!=null) {
            Piece p = getPieceAt(best.startX, best.startY);
            if(p!=null) movePiece(p, best.endX, best.endY);
        }
    }

    private Move getBestMove(int depth) {
        int bestValue = Integer.MIN_VALUE; Move bestMove = null;
        List<Move> allMoves = generateMoveList(botColor);
        int alpha = Integer.MIN_VALUE; int beta = Integer.MAX_VALUE;
        for (Move move : allMoves) {
            BoardLogic nextState = this.createCopy();
            nextState.applyMoveInternal(move);
            int boardValue = nextState.minimax(depth - 1, alpha, beta, false);
            if (boardValue > bestValue) { bestValue = boardValue; bestMove = move; }
            alpha = Math.max(alpha, bestValue);
        }
        return bestMove;
    }

    private int minimax(int depth, int alpha, int beta, boolean isMaximizing) {
        if (depth == 0) return evaluateBoard();
        String turnColor = isMaximizing ? botColor : "Putih";
        List<Move> allMoves = generateMoveList(turnColor);
        if (allMoves.isEmpty()) return isMaximizing ? -9999 : 9999; 
        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (Move move : allMoves) {
                BoardLogic nextState = this.createCopy();
                nextState.applyMoveInternal(move);
                int eval = nextState.minimax(depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            } return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Move move : allMoves) {
                BoardLogic nextState = this.createCopy();
                nextState.applyMoveInternal(move);
                int eval = nextState.minimax(depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            } return minEval;
        }
    }

    private void applyMoveInternal(Move m) {
        Piece p = getPieceAt(m.startX, m.startY);
        Piece target = getPieceAt(m.endX, m.endY);
        if (target != null) pieces.remove(target);
        if (p != null) p.setPosition(m.endX, m.endY);
        // Cek promo internal untuk simulasi
        if (p instanceof Pawn) {
            if ((p.getColor().equals("Putih") && m.endX == 0) || (p.getColor().equals("Hitam") && m.endX == 7)) {
                promotePawn(p, "Queen");
            }
        }
        switchTurn();
    }

    private List<Move> generateMoveList(String color) {
        List<Move> moves = new ArrayList<>();
        List<Piece> currentPieces = new ArrayList<>();
        for (Piece p : pieces) if (p.getColor().equals(color)) currentPieces.add(p);
        for (Piece p : currentPieces) {
            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    if (p.isValidMove(r, c, this)) {
                         Piece target = getPieceAt(r, c);
                         if (target != null && target.getColor().equals(color)) continue;
                         int oldX = p.getX(); int oldY = p.getY();
                         if (target != null) pieces.remove(target);
                         p.setPosition(r, c);
                         if (!isKingInCheck(color)) moves.add(new Move(oldX, oldY, r, c));
                         p.setPosition(oldX, oldY);
                         if (target != null) pieces.add(target);
                    }
                }
            }
        }
        return moves;
    }

    private int evaluateBoard() {
        int score = 0;
        for (Piece p : pieces) {
            int val = getPieceValue(p);
            if (p.getColor().equals(botColor)) score += val; else score -= val;
        }
        return score;
    }

    private int getPieceValue(Piece p) {
        if (p instanceof Pawn) return 10;
        if (p instanceof Knight) return 30;
        if (p instanceof Bishop) return 30;
        if (p instanceof Rook) return 50;
        if (p instanceof Queen) return 90;
        if (p instanceof King) return 900;
        return 0;
    }

    public boolean isKingInCheck(String color) {
        Piece king = null;
        for(Piece p : pieces) if(p instanceof King && p.getColor().equals(color)) king = p;
        if(king == null) return true;
        String opp = color.equals("Putih") ? "Hitam" : "Putih";
        for(Piece p : pieces) {
            if(p.getColor().equals(opp) && p.isValidMove(king.getX(), king.getY(), this)) return true;
        }
        return false;
    }

    public boolean isCheckmate(String color) {
        if(!isKingInCheck(color)) return false;
        return getLegalMovesForPiece(pieces.get(0)).isEmpty() && generateMoveList(color).isEmpty(); 
    }
    public boolean isStalemate(String color) {
        if(isKingInCheck(color)) return false;
        return generateMoveList(color).isEmpty();
    }

    public void switchTurn() { currentTurn = currentTurn.equals("Putih") ? "Hitam" : "Putih"; }
    public String getCurrentTurn() { return currentTurn; }
    public void setCurrentTurn(String turn) { this.currentTurn = turn; }
    public Piece getPieceAt(int x, int y) { for(Piece p : pieces) if(p.getX()==x && p.getY()==y) return p; return null; }
    public boolean isPathClear(int x1, int y1, int x2, int y2) {
        int dx = Integer.compare(x2, x1); int dy = Integer.compare(y2, y1);
        int cx = x1+dx; int cy = y1+dy;
        while(cx!=x2 || cy!=y2) { if(getPieceAt(cx, cy)!=null) return false; cx+=dx; cy+=dy; }
        return true;
    }
    public ArrayList<Piece> getPieces() { return pieces; }
    public void setPieces(ArrayList<Piece> p) { this.pieces = p; }
    public String getGameName() { return gameName; }
    public void setGameName(String n) { this.gameName = n; }
    public boolean isSinglePlayer() { return isSinglePlayer; }
    public void setSinglePlayer(boolean s) { this.isSinglePlayer = s; }
    public void setBotDifficulty(int d) { this.botDifficulty = d; }
    public int getBotDifficulty() { return botDifficulty; }
    public String getBotColor() { return botColor; }
}