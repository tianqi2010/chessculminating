import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

        if (selectedRow == -1) {
            Piece clicked = board.getPiece(row, col);
            if (clicked != null && clicked.getColor().equals(board.getCurrentTurn())) {
                selectedRow = row;
                selectedCol = col;
                window.setStatus("Selected " + clicked.getColor() + " " + clicked.getType());
            } else {
                window.setStatus(board.getCurrentTurn() + "'s Turn - select a " + board.getCurrentTurn() + " piece");
            }
        } else {
            if (row == selectedRow && col == selectedCol) {
                clearSelection();
                window.setStatus(board.getCurrentTurn() + "'s Turn");
                return;
            }

            boolean moved = board.movePiece(selectedRow, selectedCol, row, col);
            if (moved) {
                clearSelection();
                window.setStatus(board.getCurrentTurn() + "'s Turn");
            } else {
                Piece clicked = board.getPiece(row, col);
                if (clicked != null && clicked.getColor().equals(board.getCurrentTurn())) {
                    selectedRow = row;
                    selectedCol = col;
                    window.setStatus("Selected " + clicked.getColor() + " " + clicked.getType());
                } else {
                    window.setStatus("Invalid move - " + board.getCurrentTurn() + "'s Turn");
                }
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Color lightSquare = new Color(240, 217, 181);
        Color darkSquare = new Color(181, 136, 99);
        Color highlightColor = new Color(246, 246, 105);

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (row == selectedRow && col == selectedCol) {
                    g.setColor(highlightColor);
                } else if ((row + col) % 2 == 0) {
                    g.setColor(lightSquare);
                } else {
                    g.setColor(darkSquare);
                }

                int x = col * TILE_SIZE;
                int y = row * TILE_SIZE;
                g.fillRect(x, y, TILE_SIZE, TILE_SIZE);

                Piece piece = board.getPiece(row, col);
                if (piece != null) {
                    drawPiece(g, piece, x, y);
                }
            }
        }
    }

    private void drawPiece(Graphics g, Piece piece, int x, int y) {
        g.setFont(new Font("SansSerif", Font.PLAIN, 48));
        g.setColor(piece.getColor().equals("White") ? Color.WHITE : Color.BLACK);

        g.drawString(piece.getSymbol(), x + 16, y + 58);
    }   
}