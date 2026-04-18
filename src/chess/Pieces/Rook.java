package chess.Pieces;
import chess.Board.Board;


public class Rook extends Piece {

    public Rook(boolean white) {
        super(white);
    }

    @Override
    public boolean isValidMove(int sr, int sc, int dr, int dc, Board board) {
        Piece[][] grid = board.board;
        if (sr != dr && sc != dc) return false;

        int rStep = Integer.compare(dr, sr);
        int cStep = Integer.compare(dc, sc);

        int r = sr + rStep;
        int c = sc + cStep;

        while (r != dr || c != dc) {
            if (grid[r][c] != null) return false;
            r += rStep;
            c += cStep;
        }

        return grid[dr][dc] == null || grid[dr][dc].isWhite() != white;
    }

    @Override
    public char getSymbol() {
        return white ? 'R' : 'r';
    }
}
