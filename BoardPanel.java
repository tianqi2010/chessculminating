import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class BoardPanel extends JPanel {
    public static final int TILE_SIZE = 80;

    private Board board;
    private Chess window;
    private int selectedRow;
    private int selectedCol;

    public BoardPanel(Board board, Chess window) {
        this.board = board;
        this.window = window;
        this.selectedRow = -1;
        this.selectedCol = -1;

        setPreferredSize(new Dimension(Board.SIZE * TILE_SIZE, Board.SIZE * TILE_SIZE));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    public void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        repaint();
    }

    private void handleClick(int x, int y) {
        int col = x / TILE_SIZE;
        int row = y / TILE_SIZE;

        if (row < 0 || row >= Board.SIZE || col < 0 || col >= Board.SIZE) {
            return;
        }

        String turn = board.getCurrentTurn();

        if (board.isCheckmate(turn)) {
            checkGameState();
            return;
        }

        if (row == selectedRow && col == selectedCol) {
            clearSelection();
            window.setStatus(turn + "'s Turn");
            return;
        }

        if (selectedRow != -1 && board.movePiece(selectedRow, selectedCol, row, col)) {
            clearSelection();
            checkGameState();
            return;
        }

        Piece clicked = board.getPiece(row, col);
        if (clicked != null && clicked.getColor().equals(turn)) {
            selectedRow = row;
            selectedCol = col;
            window.setStatus("Selected " + clicked.getColor() + " " + clicked.getType());
        } else if (selectedRow == -1) {
            window.setStatus(turn + "'s Turn - select a " + turn + " piece");
        } else {
            window.setStatus("Invalid move - " + turn + "'s Turn");
        }

        repaint();
    }

    private void checkGameState() {
        String turn = board.getCurrentTurn();

        if (board.isCheckmate(turn)) {
            String winner = "White";
            if (turn.equals("White")) {
                winner = "Black";
            }
            window.setStatus("CHECKMATE! " + winner + " wins!");
            paintImmediately(0, 0, getWidth(), getHeight());
            showCheckmatePopup(winner);
        } else if (board.isInCheck(turn)) {
            window.setStatus("CHECK! " + turn + " is in check!");
        } else {
            window.setStatus(turn + "'s Turn");
        }
    }

    private void showCheckmatePopup(String winner) {
        String[] options = {"New Game", "Quit"};
        int choice = JOptionPane.showOptionDialog(
            this,
            "Checkmate! " + winner + " wins!\nWhat would you like to do?",
            "Game Over",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == 0) {
            window.resetGame();
        } else if (choice == 1) {
            System.exit(0);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Color lightSquare = new Color(240, 217, 181);
        Color darkSquare = new Color(181, 136, 99);
        Color highlightColor = new Color(246, 246, 105);
        Color checkColor = new Color(230, 60, 60);
        Color checkBorder = new Color(140, 0, 0);

        String turn = board.getCurrentTurn();
        boolean inCheck = board.isInCheck(turn);

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                int x = col * TILE_SIZE;
                int y = row * TILE_SIZE;
                Piece piece = board.getPiece(row, col);

                boolean isCheckedKing = inCheck && piece != null
                    && piece.getColor().equals(turn) && piece.getType().equals("King");

                if (isCheckedKing) {
                    g.setColor(checkColor);
                } else if (row == selectedRow && col == selectedCol) {
                    g.setColor(highlightColor);
                } else if ((row + col) % 2 == 0) {
                    g.setColor(lightSquare);
                } else {
                    g.setColor(darkSquare);
                }

                g.fillRect(x, y, TILE_SIZE, TILE_SIZE);

                if (isCheckedKing) {
                    g.setColor(checkBorder);
                    for (int i = 0; i < 4; i++) {
                        g.drawRect(x + i, y + i, TILE_SIZE - 1 - 2 * i, TILE_SIZE - 1 - 2 * i);
                    }
                }

                if (piece != null) {
                    drawPiece(g, piece, x, y);
                }
            }
        }
    }

    private void drawPiece(Graphics g, Piece piece, int x, int y) {
        g.setFont(new Font("SansSerif", Font.PLAIN, 48));
        if (piece.getColor().equals("White")) {
            g.setColor(Color.WHITE);
        } else {
            g.setColor(Color.BLACK);
        }

        g.drawString(piece.getSymbol(), x + 16, y + 58);
    }
}