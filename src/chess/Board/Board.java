package chess.Board;
import chess.Pieces.*;
import java.util.Random;


public class Board {
    public String mode = "PVP";
    public int rows = 8;
    public int columns = 8;

    public Piece[][] board = new Piece[rows][columns];

    // 🕳️ Black Hole
    private boolean[][] blackHole = new boolean[rows][columns];
    private boolean blackHoleMode = false;

    // ===== Constructor =====
    public Board(String mode) {
        this.mode = mode;

        if ("Zebra Mode".equals(mode)) {
            this.rows = 8;
            this.columns = 10;
        }

        board = new Piece[rows][columns];
        blackHole = new boolean[rows][columns];

        setup();

        if ("BLACK_HOLE".equals(mode)) {
            blackHoleMode = true;
            generateBlackHoles();
        }
    }

    public Board() {
        setup();
    }
    // ===== Setup =====
    private void setup() {
        int lastRow = rows - 1;
        int pawnBlackRow = 1;
        int pawnWhiteRow = lastRow - 1;

        for (int c = 0; c < columns; c++) {
            board[pawnBlackRow][c] = new Pawn(false);
            board[pawnWhiteRow][c] = new Pawn(true);
        }

        if ("Zebra Mode".equals(mode)) {

            board[0][0] = new Zebra(false);
            board[0][columns - 1] = new Zebra(false);
            board[lastRow][0] = new Zebra(true);
            board[lastRow][columns - 1] = new Zebra(true);

            board[0][1] = new Rook(false);
            board[0][columns - 2] = new Rook(false);
            board[lastRow][1] = new Rook(true);
            board[lastRow][columns - 2] = new Rook(true);

            board[0][2] = new Knight(false);
            board[0][columns - 3] = new Knight(false);
            board[lastRow][2] = new Knight(true);
            board[lastRow][columns - 3] = new Knight(true);

            board[0][3] = new Bishop(false);
            board[0][columns - 4] = new Bishop(false);
            board[lastRow][3] = new Bishop(true);
            board[lastRow][columns - 4] = new Bishop(true);

            board[0][4] = new Queen(false);
            board[lastRow][4] = new Queen(true);

            board[0][5] = new King(false);
            board[lastRow][5] = new King(true);
        }
        else if("Chess960".equals(mode))
        {
            char pieces[] = {'R','N','B','Q','K','B','N','R'};
            int index =0;
            Random rand = new Random();
            while(index != columns)
            {
                int randomindex = rand.nextInt(columns);
                if(pieces[randomindex] != ' ')
                {
                    if(pieces[randomindex] == 'R'){
                        board[0][index] = new Rook(false);
                        board[lastRow][index] = new Rook(true);
                    }
                    else if(pieces[randomindex] == 'N'){
                        board[0][index] = new Knight(false);
                        board[lastRow][index] = new Knight(true);
                    }
                    else if(pieces[randomindex] == 'B'){
                        board[0][index] = new Bishop(false);
                        board[lastRow][index] = new Bishop(true);
                    }
                    else if(pieces[randomindex] == 'Q'){
                        board[0][index] = new Queen(false);
                        board[lastRow][index] = new Queen(true);
                    }
                    else if(pieces[randomindex] == 'K'){
                        board[0][index] = new King(false);
                        board[lastRow][index] = new King(true);
                    }
                    pieces[randomindex] = ' ';
                    index++;
                }
            }


        }
        else if("Horde".equals(mode))
        {


            board[0][0] = new Rook(false);
            board[0][7] = new Rook(false);
            board[0][1] = new Knight(false);
            board[0][6] = new Knight(false);
            board[0][2] = new Bishop(false);
            board[0][5] = new Bishop(false);
            board[0][3] = new Queen(false);
            board[0][4] = new King(false);

            for(int i =0;i <4;i++)
            {
                if(i ==1) continue;
                for(int j=0;j<8;j++)
                {
                    board[lastRow-i][j] = new Pawn(true);
                }
                board[lastRow-4][1] = new Pawn(true);
                board[lastRow-4][2] = new Pawn(true);
                board[lastRow-4][5] = new Pawn(true);
                board[lastRow-4][6] = new Pawn(true);

            }
        }
        else {

            board[0][0] = new Rook(false);
            board[0][7] = new Rook(false);
            board[lastRow][0] = new Rook(true);
            board[lastRow][7] = new Rook(true);

            board[0][1] = new Knight(false);
            board[0][6] = new Knight(false);
            board[lastRow][1] = new Knight(true);
            board[lastRow][6] = new Knight(true);

            board[0][2] = new Bishop(false);
            board[0][5] = new Bishop(false);
            board[lastRow][2] = new Bishop(true);
            board[lastRow][5] = new Bishop(true);

            board[0][3] = new Queen(false);
            board[lastRow][3] = new Queen(true);

            board[0][4] = new King(false);
            board[lastRow][4] = new King(true);
        }
    }

    // ===== Black Holes =====
    private void generateBlackHoles() {
        int count = 0;

        while (count < 4) {
            int r = (int) (Math.random() * rows);
            int c = (int) (Math.random() * columns);

            if(r != 3 && r != 4)continue;
            if (blackHole[r+1][c] ||blackHole[r-1][c]) continue;
            if (blackHole[r][c]) continue;


            blackHole[r][c] = true;
            count++;
        }
    }

    public boolean isBlackHole(int r, int c) {
        return blackHoleMode && blackHole[r][c];
    }

    // =================================================
    // Prevent illegal moves
    // =================================================
    public boolean wouldKingBeInCheck(int sr, int sc, int dr, int dc) {

        if (isBlackHole(dr, dc)) return true;

        Piece moving = board[sr][sc];
        if (moving == null) return true;

        Piece captured = board[dr][dc];

        board[dr][dc] = moving;
        board[sr][sc] = null;

        boolean check = isKingInCheck(moving.isWhite());

        // rollback
        board[sr][sc] = moving;
        board[dr][dc] = captured;

        return check;
    }

    // ===== King position =====
    private int[] getKingPosition(boolean white) {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < columns; c++)
                if (board[r][c] instanceof King &&
                        board[r][c].isWhite() == white)
                    return new int[]{r, c};
        return null;
    }

    // ===== Check =====
    public boolean isKingInCheck(boolean white) {

        int[] king = getKingPosition(white);
        if (king == null) return false;

        int kr = king[0], kc = king[1];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {

                Piece p = board[r][c];
                if (p == null || p.isWhite() == white) continue;

                if (p instanceof Pawn) {
                    int dir = p.isWhite() ? -1 : 1;
                    int tr = r + dir;
                    if (tr >= 0 && tr < rows &&
                            (c - 1 == kc || c + 1 == kc) &&
                            tr == kr)
                        return true;
                } else if (p.isValidMove(r, c, kr, kc, this)) {
                    return true;
                }
            }
        }
        return false;
    }

    // ===== Checkmate =====
    public boolean isCheckmate(boolean white) {

        if (!isKingInCheck(color)) return false;
        if(color && mode.equals("Horde")) return false;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {

                Piece p = board[r][c];
                if (p == null || p.iscolor() != color) continue;

                for (int dr = 0; dr < rows; dr++) {
                    for (int dc = 0; dc < columns; dc++) {

                        if (isBlackHole(dr, dc)) continue;

                        if (board[dr][dc] != null &&
                                board[dr][dc].isWhite() == color)
                            continue;

                        if (p.isValidMove(r, c, dr, dc, this) &&
                                !wouldKingBeInCheck(r, c, dr, dc)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    // ===== Stalemate =====
    public boolean isStalemate(boolean white) {

        if (isKingInCheck(white)) return false;
        if(white && mode.equals("Horde")) return false;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {

                Piece p = board[r][c];
                if (p == null || p.isWhite() != white) continue;

                for (int dr = 0; dr < rows; dr++) {
                    for (int dc = 0; dc < columns; dc++) {

                        if (isBlackHole(dr, dc)) continue;

                        if (board[dr][dc] != null &&
                                board[dr][dc].isWhite() == white)
                            continue;

                        if (p.isValidMove(r, c, dr, dc, this) &&
                                !wouldKingBeInCheck(r, c, dr, dc)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    //Horde Mode
    public boolean isHordeVictory() {

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (board[r][c] != null && board[r][c].isWhite()) {
                    return false;
                }
            }
        }
        return true;
    }

    //atomic Mode
    public void handleAtomicExplosion(int r , int c) {

        for(int i = -1 ; i <=1 ; i++)
        {
            for(int j = -1 ; j <=1 ; j++)
            {
                int newr = r + i ;
                int newc = c + j ;
                if(newr <0 || newr >= rows || newc <0 || newc >= columns) continue;
                if(board[newr][newc] instanceof Pawn) continue;
                board[newr][newc] = null ;
            }
        }
        board[r][c] = null ;

    }
    public int checkAtomicStatus() {
        int KingColor = -1;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (board[r][c] instanceof King) {
                    if(board[r][c].isWhite())
                    {
                        if(KingColor == -1){KingColor =0;}
                        else{ return 2; }
                    }
                    else
                    {
                        if(KingColor == -1){KingColor =1;}
                        else{ return 2; }
                    }
                }
            }
        }
        return KingColor ;
    }

}
