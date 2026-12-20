import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Board gameWindow = new Board();
            gameWindow.setVisible(true);
        });
    }
}