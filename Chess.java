public class Chess {

    public static final int SIZE = 8; // 8x8 grid
    private Piece[][] grid; // null or piece
    private String currentTurn;
    //remember which square is valid for enPassant; if not, -1
    private int enPassantRow;
    private int enPassantCol; 

    /* 
    00 is black rook, 77 is white rook
    */

    public Chess() {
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
        enPassantRow = -1;
        enPassantCol = -1;
    }

    //moving pieces

    public boolean movePiece(int oldRow, int oldCol, int newRow, int newCol) {
        if (!isValidMove(oldRow, oldCol, newRow, newCol)
                || leavesKingInCheck(oldRow, oldCol, newRow, newCol, currentTurn)) {
            return false;
        }

        Piece movingPiece = grid[oldRow][oldCol];
        Piece target = grid[newRow][newCol];

        grid[newRow][newCol] = movingPiece;
        grid[oldRow][oldCol] = null;
        //enpassent
        if (isEnPassantCapture(movingPiece, oldCol, newCol, target)) {
            grid[oldRow][newCol] = null;
        }
        //castling
        if (movingPiece.getType().equals("King") && Math.abs(newCol - oldCol) == 2) {
            int step = direction(oldCol, newCol);
            int rookCol = step == 1 ? SIZE - 1 : 0;
            Piece rook = grid[oldRow][rookCol];
            grid[oldRow][oldCol + step] = rook;
            grid[oldRow][rookCol] = null;
            rook.setHasMoved(true);
        }
        
        movingPiece.setHasMoved(true);

        enPassantRow = -1;
        enPassantCol = -1;
        if (movingPiece.getType().equals("Pawn") && Math.abs(newRow - oldRow) == 2) {
            enPassantRow = (oldRow + newRow) / 2;
            enPassantCol = oldCol;
        }

        currentTurn = oppositeColor(currentTurn);
        return true;
    }

    // validity of moves
    public boolean isValidMove(int oldRow, int oldCol, int newRow, int newCol) {
        return isValidMove(oldRow, oldCol, newRow, newCol, true);
    }
    
    // isRealMove = true  -> real player move
    // isRealMove = false -> ignores turn order and skips castling
    // allows things like isInCheck to borrow isValidMove to test other player's pieces
    public boolean isValidMove(int oldRow, int oldCol, int newRow, int newCol, boolean isRealMove) {
        if (!inBounds(oldRow, oldCol) || !inBounds(newRow, newCol)
                || (oldRow == newRow && oldCol == newCol)) {
            return false;
        }

        Piece piece = grid[oldRow][oldCol];
        Piece target = grid[newRow][newCol];

        if (piece == null || (isRealMove && !piece.getColor().equals(currentTurn))
                || (target != null && target.getColor().equals(piece.getColor()))) {
            return false;
        }

        int dRow = newRow - oldRow;
        int dCol = newCol - oldCol;
        int absRow = Math.abs(dRow);
        int absCol = Math.abs(dCol);
        boolean straight = dRow == 0 || dCol == 0;
        boolean diagonal = absRow == absCol;

        switch (piece.getType()) {
            case "Pawn":
                return isValidPawnMove(piece.getColor(), oldRow, oldCol, dRow, dCol, target);
            case "Rook":
                return straight && isPathClear(oldRow, oldCol, newRow, newCol);
            case "Bishop":
                return diagonal && isPathClear(oldRow, oldCol, newRow, newCol);
            case "Queen":
                return (straight || diagonal) && isPathClear(oldRow, oldCol, newRow, newCol);
            case "Knight":
                return (absRow == 2 && absCol == 1) || (absRow == 1 && absCol == 2);
            case "King":
                return (absRow <= 1 && absCol <= 1)
                    || (isRealMove && dRow == 0 && absCol == 2
                        && canCastle(piece, oldRow, oldCol, newCol));
            default:
                return false;
        }
    }

    private boolean isPathClear(int oldRow, int oldCol, int newRow, int newCol) {
        //find direction to pave and start 1 in that direction
        int rowStep = direction(oldRow, newRow);
        int colStep = direction(oldCol, newCol);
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

    //drow and dcol need signs because pawns cannot move backwards
    private boolean isValidPawnMove(String color, int oldRow, int oldCol, int dRow, int dCol, Piece target) {
        int directionOfPawn = color.equals("White") ? -1 : 1;
        int startRow = color.equals("White") ? 6 : 1;

        // straight moves that don't capture, either move 1 or move 2    
        if (dCol == 0 && target == null) {
            return dRow == directionOfPawn 
                || (oldRow == startRow && dRow == 2 * directionOfPawn && grid[oldRow + directionOfPawn][oldCol] == null);   
        }
        
        //diagonal capture, regular and en passant
        boolean isEnPassant = oldRow + dRow == enPassantRow && oldCol + dCol == enPassantCol;
        return Math.abs(dCol) == 1 && dRow == directionOfPawn && (target != null || isEnPassant);
    }

    private boolean isEnPassantCapture(Piece piece, int oldCol, int newCol, Piece target) {
        return piece.getType().equals("Pawn") && oldCol != newCol && target == null;
    }

    // king validity checks (ha get it)
    public boolean isInCheck(String color) {

        //find king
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

        //checks if opponent is attacking king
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

    //checks for pins
    private boolean leavesKingInCheck(int oldRow, int oldCol, int newRow, int newCol, String color) {
        Piece moving = grid[oldRow][oldCol];
        Piece captured = grid[newRow][newCol];
        boolean enPassant = isEnPassantCapture(moving, oldCol, newCol, captured);
        Piece epPawn = null;

        //temporarily simulates what would happen
        grid[newRow][newCol] = moving;
        grid[oldRow][oldCol] = null;
        if (enPassant) {
            epPawn = grid[oldRow][newCol];
            grid[oldRow][newCol] = null;
        }

        boolean inCheck = isInCheck(color);

        //restore
        grid[oldRow][oldCol] = moving;
        grid[newRow][newCol] = captured;
        if (enPassant) {
            grid[oldRow][newCol] = epPawn;
        }
        return inCheck;
    }

    private boolean canCastle(Piece king, int oldRow, int oldCol, int newCol) {
        if (king.hasMoved() || isInCheck(king.getColor())) {
            return false;
        }

        int step = direction(oldCol, newCol); // +1 when kingside, -1 when queenside
        int rookCol = step == 1 ? SIZE-1 : 0; // 0 if queenside, 7 if kingside

        Piece rookGuess = grid[oldRow][rookCol];
        if (rookGuess == null || !rookGuess.getType().equals("Rook")
                || !rookGuess.getColor().equals(king.getColor()) || rookGuess.hasMoved()) {
            return false;
        }   

        //checks if if the spaces between are free, and if any places between leave the king in check
        //cannot castle through or into a check
        return isPathClear(oldRow, oldCol, oldRow, rookCol)
            && !leavesKingInCheck(oldRow, oldCol, oldRow, oldCol + step, king.getColor())
            && !leavesKingInCheck(oldRow, oldCol, oldRow, newCol, king.getColor());
    }

    // endgame
    public boolean isCheckmate(String color) {
        return isInCheck(color) && !hasLegalMove(color);
    }

    public boolean isStalemate(String color) {
        return !isInCheck(color) && !hasLegalMove(color);
    }

    //checks every square for a piece and checks that piece if it can move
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

    //checks every square again for a valid move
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

    public boolean needsPromotion(int row, int col) {
        Piece piece = grid[row][col];
        return piece != null && piece.getType().equals("Pawn")
            && (row == 0 || row == SIZE - 1); 
    }

    public void promotePawn(int row, int col, String newType) {
        Piece promoted = new Piece(newType, grid[row][col].getColor());
        promoted.setHasMoved(true);
        grid[row][col] = promoted;
    }

    // helper methods
    public boolean inBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public String oppositeColor(String color) {
        return color.equals("White") ? "Black" : "White";
    }

    private int direction(int start, int end) {
        return end > start ? 1 : (end < start ? -1 : 0);
    }

    //getters
    public Piece getPiece(int row, int col) {
        return grid[row][col];
    }

    public String getCurrentTurn() {
        return currentTurn;
    }
}