import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Chess gameWindow = new Chess();
            gameWindow.setVisible(true);
        });
    }
}