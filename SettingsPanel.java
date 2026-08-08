import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel {
    public SettingsPanel() {
        setLayout(new GridLayout(3, 1, 10, 10));
        setBorder(BorderFactory.createTitledBorder("Settings (Coming Soon...)"));

        JLabel darkModeLabel = new JLabel("🌓 Dark Mode - Coming Soon...");
        JLabel backupLabel = new JLabel("💾 Backup & Restore - Coming Soon...");
        JLabel changePasswordLabel = new JLabel("🔒 Change Password - Coming Soon...");

        darkModeLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        backupLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        changePasswordLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        add(darkModeLabel);
        add(backupLabel);
        add(changePasswordLabel);
    }
}
