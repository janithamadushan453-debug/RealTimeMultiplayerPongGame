package client;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/** Entry point: first choose Single Player or Multiplayer. */
public class NetworkMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameModeWindow().setVisible(true));
    }

    public static void startMultiplayer(String serverAddress) { startMultiplayer(serverAddress, "PONG123", false); }

    public static void startMultiplayer(String serverAddress, String roomCode, boolean createRoom) {
        SwingUtilities.invokeLater(() -> {
            NetworkGamePanel panel = new NetworkGamePanel();
            GameLobbyWindow lobby = new GameLobbyWindow();
            JFrame gameFrame = new JFrame("Real-Time Multiplayer Pong Game");
            gameFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            gameFrame.add(panel);
            gameFrame.pack();
            gameFrame.setLocationRelativeTo(null);
            gameFrame.setResizable(false);

            try {
                final NetworkClient[] clientHolder = new NetworkClient[1];
                NetworkClient client = new NetworkClient(
                        serverAddress.trim(), roomCode, createRoom, panel, lobby,
                        () -> {
                            lobby.setVisible(false);
                            gameFrame.setVisible(true);
                            panel.requestFocusInWindow();
                        });
                clientHolder[0] = client;
                panel.setNetworkClient(client);
                lobby.setReadyAction(() -> clientHolder[0].sendCommand("READY"));

                WindowAdapter closeHandler = new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        client.disconnect();
                    }
                };
                lobby.addWindowListener(closeHandler);
                gameFrame.addWindowListener(closeHandler);
                lobby.setVisible(true);
            } catch (IOException e) {
                lobby.dispose();
                JOptionPane.showMessageDialog(null,
                        "Could not connect to the server.\n" + e.getMessage(),
                        "Connection Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
