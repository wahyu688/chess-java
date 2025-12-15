package Models;
import Logic.BoardLogic;

public class Rook extends Piece {
    public Rook(String color, int x, int y) {
        super(color, x, y);
        this.symbol = color.equals("Putih") ? "R" : "r";
    }

    @Override
    public boolean isValidMove(int newX, int newY, BoardLogic board) {
        // Gerak Lurus
        if (x == newX || y == newY) {
            // Cek apakah ada penghalang di jalan
            return board.isPathClear(x, y, newX, newY);
        }
        return false;
    }
}