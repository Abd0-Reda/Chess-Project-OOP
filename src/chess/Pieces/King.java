
package chess.Pieces;
import chess.Board.Board;


public class King extends Piece {

    public King(boolean white) {
        super(white);
    }

    @Override
    public boolean isValidMove(int sr, int sc, int dr, int dc, Board board) {
        Piece[][] grid = board.board;
        int r = Math.abs(dr - sr);
        int c = Math.abs(dc - sc);

        if (r <= 1 && c <= 1) {
            return grid[dr][dc] == null || grid[dr][dc].isWhite() != white;
        }
        return false;
    }

    @Override
    public char getSymbol() {
        return white ? 'K' : 'k';
    }
}
