public class Piece {
    private String type;
    private String color;
    private boolean hasMoved;

    public Piece(String type, String color) {
        this.type = type;
        this.color = color;
        this.hasMoved = false;
    }

    public String getType() {
        return type;
    }

    public String getColor() {
        return color;
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    public String getSymbol() {
        if (color.equals("White")) {
            if (type.equals("King")) return "\u2654";
            if (type.equals("Queen")) return "\u2655";
            if (type.equals("Rook")) return "\u2656";
            if (type.equals("Bishop")) return "\u2657";
            if (type.equals("Knight")) return "\u2658";
            if (type.equals("Pawn")) return "\u2659";
        } else {
            if (type.equals("King")) return "\u265A";
            if (type.equals("Queen")) return "\u265B";
            if (type.equals("Rook")) return "\u265C";
            if (type.equals("Bishop")) return "\u265D";
            if (type.equals("Knight")) return "\u265E";
            if (type.equals("Pawn")) return "\u265F";
        }
        return null;
    }
}