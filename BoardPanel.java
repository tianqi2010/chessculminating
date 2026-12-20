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

    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    private static final Color HIGHLIGHT_COLOR = new Color(246, 246, 105);
    private static final Color CHECK_COLOR = new Color(230, 60, 60);
    private static final Font PIECE_FONT = new Font("SansSerif", Font.PLAIN, 48);

    private Chess board;
    private Board window;
    private int selectedRow;
    private int selectedCol;

    public BoardPanel(Chess board, Board window) {
        this.board = board;
        this.window = window;
        this.selectedRow = -1;
        this.selectedCol = -1;

        setPreferredSize(new Dimension(Chess.SIZE * TILE_SIZE, Chess.SIZE * TILE_SIZE));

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

        if (!board.inBounds(row, col)) {
            return;
        }

        String turn = board.getCurrentTurn();

        if (!board.hasLegalMove(turn)) {
            checkGameState();
            return;
        }

        //unselects highlighted square
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
            window.setStatus(turn + "'s Turn");
            return;
        }

        //actually moves the piece
        if (selectedRow != -1 && board.movePiece(selectedRow, selectedCol, row, col)) {
            clearSelection();
            if (board.needsPromotion(row, col)) {
                showPromotionPopup(row, col);
            }
            checkGameState();
            return;
        }

        //sets selection, else gives player an error
        Piece clicked = board.getPiece(row, col);
        if (clicked != null && clicked.getColor().equals(turn)) {
            selectedRow = row;
            selectedCol = col;
            window.setStatus("Selected " + turn + " " + clicked.getType());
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
            showGameOverPopup("CHECKMATE! " + board.oppositeColor(turn) + " wins!");
        } else if (board.isStalemate(turn)) {
            showGameOverPopup("STALEMATE! It's a draw!");
        } else if (board.isInCheck(turn)) {
            window.setStatus("CHECK! " + turn + " is in check!");
        } else {
            window.setStatus(turn + "'s Turn");
        }
    }

    private void showGameOverPopup(String message) {
        window.setStatus(message);
        paintImmediately(0, 0, getWidth(), getHeight()); //if just use repaint(), it would wait until after method is done; this needs to be done immediately
        String[] options = {"New Game", "Quit"};
        int choice = JOptionPane.showOptionDialog(
            this, // over boardpanel
            message + "\nWhat would you like to do?", // msg
            "Game Over", // title
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.INFORMATION_MESSAGE, // info type window
            null, // image icon
            options,
            options[0] // default option
        );

        if (choice == 0) {
            window.resetGame();
        } else if (choice == 1) {
            System.exit(0); 
        }
    }

    private void showPromotionPopup(int row, int col) {
        paintImmediately(0, 0, getWidth(), getHeight());
        String[] options = {"Queen", "Rook", "Bishop", "Knight"};
        int choice = JOptionPane.showOptionDialog(
            this,
            "Choose a piece to promote your pawn:",
            "Pawn Promotion",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        String newType = options[choice];
        board.promotePawn(row, col, newType);
        repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(PIECE_FONT);

        String turn = board.getCurrentTurn();
        boolean inCheck = board.isInCheck(turn);

        for (int row = 0; row < Chess.SIZE; row++) {
            for (int col = 0; col < Chess.SIZE; col++) {
                int x = col * TILE_SIZE;
                int y = row * TILE_SIZE;
                Piece piece = board.getPiece(row, col);

                boolean isCheckedKing = inCheck && piece != null
                    && piece.getColor().equals(turn) && piece.getType().equals("King");

                if (isCheckedKing) {
                    g.setColor(CHECK_COLOR);
                } else if (row == selectedRow && col == selectedCol) {
                    g.setColor(HIGHLIGHT_COLOR);
                } else if ((row + col) % 2 == 0) {
                    g.setColor(LIGHT_SQUARE);
                } else {
                    g.setColor(DARK_SQUARE);
                }

                g.fillRect(x, y, TILE_SIZE, TILE_SIZE);

                if (isCheckedKing) {    
                    g.drawRect(x, y, TILE_SIZE, TILE_SIZE);
                }

                if (piece != null) {
                    drawPiece(g, piece, x, y);
                }
            }
        }
    }

    private void drawPiece(Graphics g, Piece piece, int x, int y) {
        if (piece.getColor().equals("White")) {
            g.setColor(Color.WHITE);
        } else {
            g.setColor(Color.BLACK);
        }
        g.drawString(piece.getSymbol(), x + 16, y + 58);
    }
}