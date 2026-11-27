package client;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/** Opens the lobby and tournament window for the four-player online mode. */
public final class NetworkTournamentMain {
    private NetworkTournamentMain() { }

    public static void startTournament(String serverAddress, String playerName) {
        SwingUtilities.invokeLater(() -> {
            NetworkTournamentPanel panel = new NetworkTournamentPanel();
            TournamentLobbyWindow lobby = new TournamentLobbyWindow();
            JFrame gameFrame = new JFrame("Four-Player Online Pong Tournament");
            gameFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            gameFrame.add(panel);
            gameFrame.pack();
            gameFrame.setResizable(false);
            gameFrame.setLocationRelativeTo(null);

            try {
                NetworkTournamentClient client = new NetworkTournamentClient(serverAddress, playerName, lobby, panel,
                        () -> {
                            lobby.setVisible(false);
                            gameFrame.setVisible(true);
                            panel.requestFocusInWindow();
                        });
                panel.setClient(client);
                lobby.setReadyAction(client::sendReady);
                WindowAdapter close = new WindowAdapter() {
                    @Override public void windowClosing(WindowEvent e) { client.disconnect(); }
                };
                lobby.addWindowListener(close);
                gameFrame.addWindowListener(close);
                lobby.setVisible(true);
            } catch (IOException e) {
                lobby.dispose();
                JOptionPane.showMessageDialog(null,
                        "Could not connect to the four-player tournament server.\n" + e.getMessage()
                                + "\nCheck that the host started TournamentServer and that port 5001 is allowed on the private network.",
                        "Tournament Connection Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
