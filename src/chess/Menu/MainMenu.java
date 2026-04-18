package chess.Menu;
import chess.Gameplay.GameWindow;
import javax.swing.*;
import java.awt.*;

public class MainMenu extends JFrame {

    public MainMenu() {
        setTitle("Chess Game - Menu");
        setSize(400, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(10, 1, 10, 10));

        JLabel title = new JLabel("Chess Game", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 32));
        add(title);

        JButton pvpBtn = new JButton("Player vs Player");
        JButton blackHoleBtn = new JButton("Black Hole Mode");
        JButton captureKingBtn = new JButton("Capture King Mode");
        JButton zebraModeBtn = new JButton("Zebra Mode");
        JButton chess960Btn = new JButton("Chess960 Mode");
        JButton hordeBtn = new JButton("Horde Mode");
        JButton atomicBtn = new JButton("Atomic Mode");
        JButton exitBtn = new JButton("Exit");

        add(pvpBtn);
        add(blackHoleBtn);
        add(captureKingBtn);
        add(zebraModeBtn);
        add(chess960Btn);
        add(hordeBtn);
        add(atomicBtn);
        add(exitBtn);


        // ===== Button Actions =====
        pvpBtn.addActionListener(e -> startGame("PVP"));
        blackHoleBtn.addActionListener(e -> startGame("BLACK_HOLE"));
        captureKingBtn.addActionListener(e -> startGame("CAPTURE_KING"));
        zebraModeBtn.addActionListener(e -> startGame("Zebra Mode"));
        chess960Btn.addActionListener(e -> startGame("Chess960"));
        hordeBtn.addActionListener(e -> startGame("Horde"));
        atomicBtn.addActionListener(e -> startGame("Atomic"));
        exitBtn.addActionListener(e -> System.exit(0));

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void startGame(String mode) {
        new GameWindow(mode); // 👈 المود بيتبعت هنا
        this.dispose();
    }

    public static void main(String[] args) {
        new MainMenu();
    }
}
