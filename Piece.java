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
        String[] types = {"King", "Queen", "Rook", "Bishop", "Knight", "Pawn"};
        String[] white = {"\u2654", "\u2655", "\u2656", "\u2657", "\u2658", "\u2659"};
        String[] black = {"\u265A", "\u265B", "\u265C", "\u265D", "\u265E", "\u265F"};

        for (int i = 0; i < types.length; i++) {
            if (type.equals(types[i])) {
                if (color.equals("White")) {
                    return white[i];
                }
                return black[i];
            }
        }
        return null;
    }
}