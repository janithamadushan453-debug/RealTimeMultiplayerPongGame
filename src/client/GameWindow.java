
package client;

import javax.swing.JFrame;
import game.GamePanel;

public class GameWindow extends JFrame {

    public GameWindow() {

        setTitle("Real-Time Multiplayer 2D Pong Game");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setResizable(false);

        // Add the Pong game panel
        GamePanel gamePanel = new GamePanel();

        add(gamePanel);

        pack();

        setLocationRelativeTo(null);

    }
}
