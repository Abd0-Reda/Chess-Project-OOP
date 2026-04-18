package chess.Gameplay;
import chess.Board.*;
import chess.Pieces.*;
import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {

    Board board;
    JButton[][] buttons;
    boolean whiteTurn = true;
    String mode;

    int rows;
    int columns;

    int selectedRow = -1, selectedCol = -1;

    public GameWindow(String mode) {
        this.mode = mode;
        setTitle("Chess Game - " + mode);
        setSize(800, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        board = new Board(mode);
        this.rows = board.rows;
        this.columns = board.columns;
        buttons = new JButton[rows][columns];

        setLayout(new GridLayout(rows, columns));

        initializeBoard();
        updateBoard();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ================= INIT =================
    private void initializeBoard() {

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {

                JButton btn = new JButton();
                btn.setFont(new Font("Arial", Font.BOLD, 32));
                btn.setFocusPainted(false);

                int row = r;
                int col = c;
                btn.addActionListener(e -> handleClick(row, col));

                buttons[r][c] = btn;
                add(btn);
            }
        }
    }

    // ================= PAWN PROMOTION =================
    private void handlePawnPromotion(int r, int c) {
        Piece p = board.board[r][c];

        if (!(p instanceof Pawn)) return;


        if ( r == 0 ||  r == rows - 1) {

            String[] options = {"Queen", "Rook", "Bishop", "Knight"};
            int choice = JOptionPane.showOptionDialog(
                    this,
                    "Choose promotion piece",
                    "Pawn Promotion",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            Piece newPiece;
            boolean white = p.isWhite();

            switch (choice) {
                case 1 -> newPiece = new Rook(white);
                case 2 -> newPiece = new Bishop(white);
                case 3 -> newPiece = new Knight(white);
                default -> newPiece = new Queen(white); // الافتراضي Queen
            }

            board.board[r][c] = newPiece;
        }
    }
    // ================= CLICK =================
    private void handleClick(int r, int c) {

        // 🕳️ ممنوع الضغط على Black Hole
        if (board.isBlackHole(r, c)) return;

        Piece p = board.board[r][c];

        // ===== اختيار قطعة =====
        if (selectedRow == -1) {
            if (p == null || p.isWhite() != whiteTurn) return;

            selectedRow = r;
            selectedCol = c;

            updateBoard();
            highlightValidMoves(r, c);
            buttons[r][c].setBackground(Color.YELLOW);
            return;
        }

        Piece selectedPiece = board.board[selectedRow][selectedCol];

        Piece target = board.board[r][c];

        // ===== حركة غير صالحة =====
        boolean captureMode = "CAPTURE_KING".equals(mode);

        boolean legal = selectedPiece.isValidMove(selectedRow, selectedCol, r, c, board);
        if (legal && !captureMode && board.wouldKingBeInCheck(selectedRow, selectedCol, r, c)) {
            legal = false;
        }

        if (!legal) {
            resetSelection();
            updateBoard();
            return;
        }

        // ===== تنفيذ الحركة =====
        boolean AtomicExplosion = ((mode.equals("Atomic")) && board.board[r][c]!= null );
        board.board[r][c] = selectedPiece;
        board.board[selectedRow][selectedCol] = null;
        if(AtomicExplosion){board.handleAtomicExplosion(r, c);}
        handlePawnPromotion(r, c);
        whiteTurn = !whiteTurn;
        resetSelection();
        updateBoard();

        if(mode.equals("Atomic"))
        {
            int status = board.checkAtomicStatus();
            String Winner = status == 0 ? "White" : "Black";
            if(status ==0 || status ==1){sendVictoryMessage(Winner); restartGame(); return;}
            else if(status ==-1){JOptionPane.showMessageDialog(this, "Draw"); restartGame(); return;}
        }

        // 🔴 Highlight الملك لو في Check (skip in Capture King mode)
        if (!"CAPTURE_KING".equals(mode)) {
            highlightKingInCheck();
        }

        // ===== KING CAPTURE MODE =====
        if ("CAPTURE_KING".equals(mode)) {
            String captured = kingCapturedResult();
            if (captured != null) {
                JOptionPane.showMessageDialog(this, captured);
                restartGame();
                return;
            }
        }

        // ===== CHECK =====
        // if (board.isKingInCheck(whiteTurn)) {
        //     JOptionPane.showMessageDialog(this, "Check!");
        // }

        // ===== CHECKMATE =====
        if(mode.equals("Horde") && board.isHordeVictory())
        {
            JOptionPane.showMessageDialog(this, "Black wins 🏆");
            restartGame();
        }

        if (!"CAPTURE_KING".equals(mode) && board.isCheckmate(whiteTurn)) {
            String winner = whiteTurn ? "Black" : "White";
            sendVictoryMessage(winner);
            restartGame();
            return;
        }

        // ===== STALEMATE =====
        if (!"CAPTURE_KING".equals(mode) && board.isStalemate(whiteTurn)) {
            JOptionPane.showMessageDialog(this, "Stalemate 🤝 Draw");
            restartGame();
        }



    }

    private void restartGame() {
        board = new Board(mode);
        this.rows = board.rows;
        this.columns = board.columns;
        buttons = new JButton[rows][columns];
        getContentPane().removeAll();
        setLayout(new GridLayout(rows, columns));
        initializeBoard();
        whiteTurn = true;
        resetSelection();
        updateBoard();
        revalidate();
        repaint();
    }

    private void sendVictoryMessage( String winner) {
        JOptionPane.showMessageDialog(this,
                "CHECKMATE!\n" + winner + " wins 🏆");
    }

    // Detect whether a king was captured; returns winner text or null if both kings remain.
    private String kingCapturedResult() {
        boolean whiteKing = false;
        boolean blackKing = false;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                Piece p = board.board[r][c];
                if (p instanceof King) {
                    if (p.isWhite()) whiteKing = true; else blackKing = true;
                }
            }
        }

        if (!whiteKing && !blackKing) return "Both kings captured. Draw.";
        if (!whiteKing) return "White king captured. Black wins.";
        if (!blackKing) return "Black king captured. White wins.";
        return null;
    }

    private void resetSelection() {
        selectedRow = -1;
        selectedCol = -1;
    }

    // ================= HIGHLIGHT MOVES =================
    private void highlightValidMoves(int r, int c) {
        Piece p = board.board[r][c];
        if (p == null) return;

        boolean captureMode = "CAPTURE_KING".equals(mode);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {

                if (board.isBlackHole(i, j)) continue;

                boolean valid = p.isValidMove(r, c, i, j, board);
                if (valid && !captureMode && board.wouldKingBeInCheck(r, c, i, j)) {
                    valid = false;
                }

                if (valid) {

                    buttons[i][j].setBackground(new Color(255, 255, 153)); // 🟡
                }
            }
        }
    }

    // ================= HIGHLIGHT KING =================
    private void highlightKingInCheck() {
        if (board.isKingInCheck(true)) {
            int[] k = getKingPos(true);
            if (k != null) {
                buttons[k[0]][k[1]].setBackground(Color.RED);
            }
        }
        if (board.isKingInCheck(false)) {
            int[] k = getKingPos(false);
            if (k != null) {
                buttons[k[0]][k[1]].setBackground(Color.RED);
            }
        }
    }

    private int[] getKingPos(boolean white) {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < columns; c++)
                if (board.board[r][c] instanceof King &&
                        board.board[r][c].isWhite() == white)
                    return new int[]{r, c};
        return null;
    }

    // ================= UPDATE =================
    private void updateBoard() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {

                JButton btn = buttons[r][c];

                if (board.isBlackHole(r, c)) {
                    btn.setBackground(Color.BLACK);
                    // btn.setText("⬤");
                    btn.setIcon(null);
                    btn.setForeground(Color.WHITE);
                    continue;
                }

                btn.setBackground((r + c) % 2 == 0
                        ? new Color(235,236,208)
                        : new Color (115,149,82));

                Piece piece = board.board[r][c];
                if (piece == null) {
                    btn.setIcon(null);
                    btn.setText("");
                } else {
                    btn.setIcon(getPieceIcon(piece));
                    btn.setText("");
                }
            }
        }
    }

    // ================= ICON =================
private ImageIcon getPieceIcon(Piece p) {

    String color = p.isWhite() ? "w" : "b";
    String name = "";

    if (p instanceof Pawn) name = "p";
    else if (p instanceof Rook) name = "r";
    else if (p instanceof Knight) name = "n";
    else if (p instanceof Bishop) name = "b";
    else if (p instanceof Queen) name = "q";
    else if (p instanceof King) name = "k";
    else if (p instanceof Zebra) name = "z";

    String path = "/resources/images/" + color + name + ".png";

    java.net.URL url = getClass().getResource(path);
    if (url == null) {
        System.out.println("Image not found: " + path);
        return null;
    }

    Image img = new ImageIcon(url).getImage();
    Image scaled = img.getScaledInstance(80, 80, Image.SCALE_SMOOTH);
    return new ImageIcon(scaled);
}

}
