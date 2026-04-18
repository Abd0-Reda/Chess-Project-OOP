package chess.Pieces;
import chess.Board.Board;


public class Pawn extends Piece {

    public Pawn(boolean white) {
        super(white);
    }

    @Override
    public boolean isValidMove(int sr, int sc, int dr, int dc, Board board) {
        int dir = white ? -1 : 1;
        Piece[][] grid = board.board;

        if (sc == dc && grid[dr][dc] == null) {
            if (dr - sr == dir) return true;

            if (!"Horde".equals(board.mode) &&  ((white && sr == 6 || !white && sr == 1)  )
                    && dr - sr == 2 * dir
                    && grid[sr + dir][sc] == null)
                return true;
        }

        if (Math.abs(dc - sc) == 1 && dr - sr == dir
                && grid[dr][dc] != null
                && grid[dr][dc].isWhite() != white)
            return true;

        return false;
    }

    @Override
    public char getSymbol() {
        return white ? 'P' : 'p';
    }

}
