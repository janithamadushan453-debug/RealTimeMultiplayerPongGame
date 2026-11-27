package client;

import javax.swing.*;
import java.awt.*;

public class SettingsWindow extends JDialog {
    public SettingsWindow(JFrame owner) {
        super(owner, "Game Settings", true);
        setSize(380, 280); setLocationRelativeTo(owner);
        JPanel p = new JPanel(new GridLayout(6,1,8,8)); p.setBorder(BorderFactory.createEmptyBorder(18,22,18,22));
        JCheckBox sound = new JCheckBox("Enable sound effects", GameSettings.soundEnabled());
        JSlider volume = new JSlider(0,100,GameSettings.volume()); volume.setMajorTickSpacing(25); volume.setPaintTicks(true); volume.setPaintLabels(true);
        JButton save = new JButton("Save Settings");
        JComboBox<String> theme = new JComboBox<>(new String[]{"Neon", "Retro", "Space", "Ocean"}); theme.setSelectedItem(GameSettings.theme());
        p.add(new JLabel("Game theme")); p.add(theme); p.add(sound); p.add(new JLabel("Sound volume")); p.add(volume);
        p.add(save); save.addActionListener(e -> { GameSettings.save(sound.isSelected(), volume.getValue()); GameSettings.setTheme((String) theme.getSelectedItem()); dispose(); }); setContentPane(p);
    }
}
