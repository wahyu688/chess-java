package Models;
import Logic.BoardLogic;

public class Bishop extends Piece {
    public Bishop(String color, int x, int y) {
        super(color, x, y);
        this.symbol = color.equals("Putih") ? "B" : "b";
    }

    @Override
    public boolean isValidMove(int newX, int newY, BoardLogic board) {
        // Gerak Diagonal
        if (Math.abs(newX - x) == Math.abs(newY - y)) {
            return board.isPathClear(x, y, newX, newY);
        }
        return false;
    }
}