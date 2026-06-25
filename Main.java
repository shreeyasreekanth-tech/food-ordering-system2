package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.LoginFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The default Swing look and feel is acceptable if system LAF is unavailable.
            }
            new LoginFrame().setVisible(true);
        });
    }
}
