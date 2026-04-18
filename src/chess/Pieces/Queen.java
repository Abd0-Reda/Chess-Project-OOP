
package chess.Pieces;
import chess.Board.Board;


public class Queen extends Piece {

    public Queen(boolean white) {
        super(white);
    }

    @Override
    public boolean isValidMove(int sr, int sc, int dr, int dc, Board board) {
        return new Rook(white).isValidMove(sr, sc, dr, dc, board)
            || new Bishop(white).isValidMove(sr, sc, dr, dc, board);
    }

    @Override
    public char getSymbol() {
        return white ? 'Q' : 'q';
    }
}
