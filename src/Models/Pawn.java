package Models;
import Logic.BoardLogic;

public class Pawn extends Piece {
    public Pawn(String color, int x, int y) {
        super(color, x, y);
        this.symbol = color.equals("Putih") ? "P" : "p";
    }

    @Override
    public boolean isValidMove(int newX, int newY, BoardLogic board) {
        int direction = color.equals("Putih") ? -1 : 1;
        int startRow = color.equals("Putih") ? 6 : 1;
        Piece target = board.getPieceAt(newX, newY);

        // 1. Maju 1 langkah (Harus kosong)
        if (newY == y && newX == x + direction) {
            return target == null;
        }

        // 2. Maju 2 langkah dari awal (Harus kosong semua)
        if (newY == y && newX == x + (2 * direction)) {
            if (x == startRow) {
                // Cek titik akhir kosong DAN titik yang dilewati kosong
                return target == null && board.getPieceAt(x + direction, y) == null;
            }
        }

        // 3. Makan Miring (Harus ada musuh)
        if (Math.abs(newY - y) == 1 && newX == x + direction) {
            return target != null && !target.getColor().equals(this.color);
        }

        return false;
    }
}