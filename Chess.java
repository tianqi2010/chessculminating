import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Chess extends JFrame {
    private Board board;
    private BoardPanel boardPanel;
    private JLabel statusLabel;
    private JButton resetButton;

    public Chess() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        board = new Board();
        boardPanel = new BoardPanel(board, this);

        statusLabel = new JLabel("White's Turn");

        resetButton = new JButton("Reset Board");
        resetButton.addActionListener(e -> {
            board.resetBoard();
            boardPanel.clearSelection();
            setStatus("White's Turn");
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(statusLabel, BorderLayout.CENTER);
        topBar.add(resetButton, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);

        pack();
        setResizable(false);
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }
}