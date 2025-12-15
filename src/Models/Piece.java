package Models;

import Logic.BoardLogic;
import java.io.Serializable;

public abstract class Piece implements Serializable {
    private static final long serialVersionUID = 1L;
    
    protected String color;
    protected int x, y;
    protected String symbol;

    public Piece(String color, int x, int y) {
        this.color = color;
        this.x = x;
        this.y = y;
    }

    // UPDATE PENTING: Tambahkan parameter BoardLogic board
    public abstract boolean isValidMove(int newX, int newY, BoardLogic board);

    public String getColor() { return color; }
    public String getSymbol() { return symbol; }
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
}