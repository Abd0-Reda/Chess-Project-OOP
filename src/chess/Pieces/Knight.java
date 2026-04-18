
package chess.Pieces;
import chess.Board.Board;


public class Knight extends Piece {

    public Knight(boolean white) {
        super(white);
    }

    @Override
    public boolean isValidMove(int sr, int sc, int dr, int dc, Board board) {
        Piece[][] grid = board.board;
        int r = Math.abs(dr - sr);
        int c = Math.abs(dc - sc);

        if (!((r == 2 && c == 1) || (r == 1 && c == 2))) return false;

        return grid[dr][dc] == null || grid[dr][dc].isWhite() != white;
    }

    @Override
    public char getSymbol() {
        return white ? 'N' : 'n';
    }
}
