
import javax.swing.SwingUtilities;
import client.GameWindow;

public class Main {

    public static void main(String[] args) {

        // Start the game interface safely
        SwingUtilities.invokeLater(() -> {

            GameWindow gameWindow = new GameWindow();

            gameWindow.setVisible(true);

        });

    }
}
