import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class Board extends JFrame implements ActionListener {
    private Chess board;
    private BoardPanel boardPanel;
    private JLabel statusLabel;
    private JButton resetButton;
    private JButton rulesButton;

    public Board() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        board = new Chess();
        boardPanel = new BoardPanel(board, this);

        statusLabel = new JLabel("White's Turn");

        rulesButton = new JButton("Rules");
        rulesButton.addActionListener(this);

        resetButton = new JButton("Reset Board");
        resetButton.addActionListener(this);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(rulesButton);
        buttonPanel.add(resetButton);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(statusLabel, BorderLayout.CENTER);
        topBar.add(buttonPanel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);

        pack();
        setResizable(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == resetButton) {
            resetGame();
        } else if (e.getSource() == rulesButton) {
            showRules();
        }
    }

    private void showRules() {
        String rules = "Basic Rules of Chess:\n\n"
            + "- White moves first, then players take turns.\n"
            + "- Click a piece to select it, then click a square to move.\n\n"
            + "Pieces:\n"
            + "- Pawn: Moves forward 1 square (or 2 from its starting row).\n"
            + "  Captures diagonally 1 square.\n"
            + "  En passant: Capture a pawn that just moved 2 squares past yours\n"
            + "  by moving diagonally to the empty square behind it.\n"
            + "  Promotion: When a pawn reaches the opposite end of the board,\n"
            + "  you have the option to promote to either a Queen, Rook, Bishop, or Knight.\n"
            + "- Rook: Moves horizontally or vertically any number of squares.\n"
            + "- Bishop: Moves diagonally any number of squares.\n"
            + "- Queen: Moves horizontally, vertically, or diagonally.\n"
            + "- Knight: Moves in an L-shape and can jump over pieces.\n"
            + "- King: Moves 1 square in any direction.\n"
            + "  Castling: Move the king 2 squares toward a rook if neither\n"
            + "  has moved, the path between them is clear, and the king does\n"
            + "  not start in, pass through, or land in check.\n\n"
            + "Ending the Game:\n"
            + "- Check: Your king is under attack (highlighted in red).\n"
            + "  You must move out of check on your turn.\n"
            + "- Checkmate: You are in check with no legal moves. You lose.\n"
            + "- Stalemate: You are not in check with no legal moves. It is a draw.";

        JOptionPane.showMessageDialog(this, rules, "Chess Rules", JOptionPane.INFORMATION_MESSAGE);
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