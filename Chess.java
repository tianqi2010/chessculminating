import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Chess extends JFrame implements ActionListener {
    private Board board;
    private BoardPanel boardPanel;
    private JLabel statusLabel;

    public Chess() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        board = new Board();
        boardPanel = new BoardPanel(board, this);

        statusLabel = new JLabel("White's Turn");

        JButton resetButton = new JButton("Reset Board");
        resetButton.addActionListener(this);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(statusLabel, BorderLayout.CENTER);
        topBar.add(resetButton, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);

        pack();
        setResizable(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        resetGame();
    }

    public void resetGame() {
        board.resetBoard();
        boardPanel.clearSelection();
        setStatus("White's Turn");
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }
}