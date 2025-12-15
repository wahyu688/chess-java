package Models;
import Logic.BoardLogic;

public class Queen extends Piece {
    public Queen(String color, int x, int y) {
        super(color, x, y);
        this.symbol = color.equals("Putih") ? "Q" : "q";
    }

    @Override
    public boolean isValidMove(int newX, int newY, BoardLogic board) {
        int dx = Math.abs(newX - x);
        int dy = Math.abs(newY - y);
        
        // Kombinasi Lurus (Rook) atau Diagonal (Bishop)
        if ((dx == 0 || dy == 0) || (dx == dy)) {
            return board.isPathClear(x, y, newX, newY);
        }
        return false;
    }
}