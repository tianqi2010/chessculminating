public class Board {
    public static final int SIZE = 8;
    private Piece[][] grid;
    private String currentTurn;

    public Board() {
        grid = new Piece[SIZE][SIZE];
        resetBoard();
    }

    public void resetBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                grid[row][col] = null;
            }
        }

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
        return grid[row][col];
    }

    public String getCurrentTurn() {
        return currentTurn;
    }

    public boolean isValidMove(int oldRow, int oldCol, int newRow, int newCol) {

        if (oldRow == newRow && oldCol == newCol) {
            return false;
        }

        Piece movingPiece = grid[oldRow][oldCol];
        Piece targetPiece = grid[newRow][newCol];
        String type = movingPiece.getType();

        if (!movingPiece.getColor().equals(currentTurn)) {
            return false;
        }

        if (targetPiece != null && targetPiece.getColor().equals(movingPiece.getColor())) {
            return false;
        }

        int dRow = newRow - oldRow;
        int dCol = newCol - oldCol;
        int absRow = Math.abs(dRow);
        int absCol = Math.abs(dCol);

        if (type.equals("Pawn")) {
            return isValidPawnMove(movingPiece, oldRow, oldCol, newRow, newCol, dRow, dCol, targetPiece);
        }
        if (type.equals("Rook")) {
            return (dRow == 0 || dCol == 0) && isPathClear(oldRow, oldCol, newRow, newCol);
        }
        if (type.equals("Bishop")) {
            return absRow == absCol && isPathClear(oldRow, oldCol, newRow, newCol);
        }
        if (type.equals("Queen")) {
            return (dRow == 0 || dCol == 0 || absRow == absCol)
                && isPathClear(oldRow, oldCol, newRow, newCol);
        }
        if (type.equals("Knight")) {
            return (absRow == 2 && absCol == 1) || (absRow == 1 && absCol == 2);
        }
        if (type.equals("King")) {
            return absRow <= 1 && absCol <= 1;
        }

        return false;
    }

    private boolean isValidPawnMove(
        Piece pawn, int oldRow, int oldCol, int newRow, int newCol,
        int dRow, int dCol, Piece targetPiece
    ) {
        int direction;
        int startRow;

        if (pawn.getColor().equals("White")) {
            direction = -1;
            startRow = 6;
        } else {
            direction = 1;
            startRow = 1;
        }

        if (dCol == 0 && dRow == direction) {
            return targetPiece == null;
        }

        if (dCol == 0 && oldRow == startRow && dRow == 2 * direction) {
            int middleRow = oldRow + direction;
            return grid[middleRow][oldCol] == null && targetPiece == null;
        }

        if (Math.abs(dCol) == 1 && dRow == direction) {
            return targetPiece != null && !targetPiece.getColor().equals(pawn.getColor());
        }

        return false;
    }

    private boolean isPathClear(int oldRow, int oldCol, int newRow, int newCol) {
        int rowStep = (newRow > oldRow) ? 1 : (newRow < oldRow) ? -1 : 0;
        int colStep = (newCol > oldCol) ? 1 : (newCol < oldCol) ? -1 : 0;

        int currentRow = oldRow + rowStep;
        int currentCol = oldCol + colStep;

        while (currentRow != newRow || currentCol != newCol) {
            if (!inBounds(currentRow, currentCol) || grid[currentRow][currentCol] != null) {
                return false;
            }
            currentRow += rowStep;
            currentCol += colStep;
        }

        return true;
    }

    public boolean movePiece(int oldRow, int oldCol, int newRow, int newCol) {
        if (!isValidMove(oldRow, oldCol, newRow, newCol)) {
            return false;
        }

        Piece movingPiece = grid[oldRow][oldCol];

        grid[newRow][newCol] = movingPiece;
        grid[oldRow][oldCol] = null;
        movingPiece.setHasMoved(true);

        currentTurn = currentTurn.equals("White") ? "Black" : "White";
        return true;
    }

    private boolean inBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }
}