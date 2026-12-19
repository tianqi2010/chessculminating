public class Board {
    public static final int SIZE = 8;
    private Piece[][] grid;
    private String currentTurn;

    public Board() {
        resetBoard();
    }

    public void resetBoard() {
        grid = new Piece[SIZE][SIZE];

        String[] backRank = {
            "Rook", "Knight", "Bishop", "Queen",
            "King", "Bishop", "Knight", "Rook"
        };

        for (int col = 0; col < SIZE; col++) {
            grid[0][col] = new Piece(backRank[col], "Black");
            grid[1][col] = new Piece("Pawn", "Black");
            grid[6][col] = new Piece("Pawn", "White");
            grid[7][col] = new Piece(backRank[col], "White");
        }

        currentTurn = "White";
    }

    public Piece getPiece(int row, int col) {
        if (!inBounds(row, col)) {
            return null;
        }
        return grid[row][col];
    }

    public String getCurrentTurn() {
        return currentTurn;
    }

    private boolean inBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    private String oppositeColor(String color) {
        if (color.equals("White")) {
            return "Black";
        }
        return "White";
    }

    public boolean isValidMove(int oldRow, int oldCol, int newRow, int newCol) {
        return isValidMove(oldRow, oldCol, newRow, newCol, true);
    }

    private boolean isValidMove(
        int oldRow, int oldCol, int newRow, int newCol, boolean checkTurn
    ) {
        if (!inBounds(oldRow, oldCol) || !inBounds(newRow, newCol)) {
            return false;
        }
        if (oldRow == newRow && oldCol == newCol) {
            return false;
        }

        Piece piece = grid[oldRow][oldCol];
        Piece target = grid[newRow][newCol];

        if (piece == null) {
            return false;
        }
        if (checkTurn && !piece.getColor().equals(currentTurn)) {
            return false;
        }
        if (target != null && target.getColor().equals(piece.getColor())) {
            return false;
        }

        String type = piece.getType();
        int dRow = newRow - oldRow;
        int dCol = newCol - oldCol;
        int absRow = Math.abs(dRow);
        int absCol = Math.abs(dCol);
        boolean straight = (dRow == 0 || dCol == 0);
        boolean diagonal = (absRow == absCol);

        if (type.equals("Pawn")) {
            return isValidPawnMove(piece.getColor(), oldRow, oldCol, dRow, dCol, target);
        } else if (type.equals("Rook")) {
            return straight && isPathClear(oldRow, oldCol, newRow, newCol);
        } else if (type.equals("Bishop")) {
            return diagonal && isPathClear(oldRow, oldCol, newRow, newCol);
        } else if (type.equals("Queen")) {
            return (straight || diagonal) && isPathClear(oldRow, oldCol, newRow, newCol);
        } else if (type.equals("Knight")) {
            return (absRow == 2 && absCol == 1) || (absRow == 1 && absCol == 2);
        } else if (type.equals("King")) {
            return absRow <= 1 && absCol <= 1;
        }
        return false;
    }

    private boolean isValidPawnMove(
        String color, int oldRow, int oldCol, int dRow, int dCol, Piece target
    ) {
        int dir = 1;
        int startRow = 1;
        if (color.equals("White")) {
            dir = -1;
            startRow = 6;
        }

        if (dCol == 0 && target == null) {
            if (dRow == dir) {
                return true;
            }
            return oldRow == startRow && dRow == 2 * dir
                && grid[oldRow + dir][oldCol] == null;
        }

        return Math.abs(dCol) == 1 && dRow == dir && target != null;
    }

    private boolean isPathClear(int oldRow, int oldCol, int newRow, int newCol) {
        int rowStep = getStep(oldRow, newRow);
        int colStep = getStep(oldCol, newCol);

        int row = oldRow + rowStep;
        int col = oldCol + colStep;

        while (row != newRow || col != newCol) {
            if (grid[row][col] != null) {
                return false;
            }
            row += rowStep;
            col += colStep;
        }
        return true;
    }

    private int getStep(int start, int end) {
        if (end > start) return 1;
        if (end < start) return -1;
        return 0;
    }

    public boolean isInCheck(String color) {
        int kingRow = -1;
        int kingCol = -1;

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor().equals(color) && p.getType().equals("King")) {
                    kingRow = r;
                    kingCol = c;
                }
            }
        }

        if (kingRow == -1) {
            return false;
        }

        String opponent = oppositeColor(color);
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor().equals(opponent)
                        && isValidMove(r, c, kingRow, kingCol, false)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean hasLegalMove(String color) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor().equals(color) && canPieceMoveSafely(r, c, color)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean canPieceMoveSafely(int oldRow, int oldCol, String color) {
        for (int newRow = 0; newRow < SIZE; newRow++) {
            for (int newCol = 0; newCol < SIZE; newCol++) {
                if (isValidMove(oldRow, oldCol, newRow, newCol, false)
                        && !leavesKingInCheck(oldRow, oldCol, newRow, newCol, color)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean leavesKingInCheck(int oldRow, int oldCol, int newRow, int newCol, String color) {
        Piece moving = grid[oldRow][oldCol];
        Piece captured = grid[newRow][newCol];

        grid[newRow][newCol] = moving;
        grid[oldRow][oldCol] = null;

        boolean inCheck = isInCheck(color);

        grid[oldRow][oldCol] = moving;
        grid[newRow][newCol] = captured;
        return inCheck;
    }

    public boolean isCheckmate(String color) {
        return isInCheck(color) && !hasLegalMove(color);
    }

    public boolean movePiece(int oldRow, int oldCol, int newRow, int newCol) {
        if (!isValidMove(oldRow, oldCol, newRow, newCol)) {
            return false;
        }
        if (leavesKingInCheck(oldRow, oldCol, newRow, newCol, currentTurn)) {
            return false;
        }

        Piece movingPiece = grid[oldRow][oldCol];
        grid[newRow][newCol] = movingPiece;
        grid[oldRow][oldCol] = null;
        movingPiece.setHasMoved(true);

        currentTurn = oppositeColor(currentTurn);
        return true;
    }
}