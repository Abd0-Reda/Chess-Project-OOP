
package chess.Pieces;
import chess.Board.Board;

public abstract class Piece {
    protected boolean white;

    public Piece(boolean white) {
        this.white = white;
    }

    public boolean isWhite() {
        return white;
    }

    public abstract boolean isValidMove(int sr, int sc, int dr, int dc, Board board);
    public abstract char getSymbol();
}
