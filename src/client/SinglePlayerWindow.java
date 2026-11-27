package client;

import javax.swing.*;

public class SinglePlayerWindow extends JFrame {
    public SinglePlayerWindow() {
        setTitle("Pong - Single Player vs Computer");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        String[] levels = {"Easy", "Normal", "Hard"};
        String level = (String) JOptionPane.showInputDialog(null, "Choose computer difficulty:", "Difficulty", JOptionPane.QUESTION_MESSAGE, null, levels, "Normal");
        if (level == null) level = "Normal";
        add(new SinglePlayerPanel(level));
        pack();
        setLocationRelativeTo(null);
    }
}
