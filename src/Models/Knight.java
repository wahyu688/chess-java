package Models;
import Logic.BoardLogic;

public class Knight extends Piece {
    public Knight(String color, int x, int y) {
        super(color, x, y);
        this.symbol = color.equals("Putih") ? "N" : "n";
    }

    @Override
    public boolean isValidMove(int newX, int newY, BoardLogic board) {
        // Kuda melompat L, tidak peduli path clear atau tidak
        int dx = Math.abs(newX - x);
        int dy = Math.abs(newY - y);
        return dx * dy == 2;
    }
}