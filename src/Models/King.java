package Models;
import Logic.BoardLogic;

public class King extends Piece {
    public King(String color, int x, int y) {
        super(color, x, y);
        this.symbol = color.equals("Putih") ? "K" : "k";
    }

    @Override
    public boolean isValidMove(int newX, int newY, BoardLogic board) {
        // Raja jalan 1 langkah ke segala arah
        int dx = Math.abs(newX - x);
        int dy = Math.abs(newY - y);
        return dx <= 1 && dy <= 1;
    }
}