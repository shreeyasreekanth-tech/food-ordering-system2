package view;

import controller.LoginController;
import model.User;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = UIUtils.textField();
    private final JPasswordField passwordField = UIUtils.passwordField();
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"Customer", "Admin"});
    private final LoginController loginController = new LoginController();

    public LoginFrame() {
        setTitle("Online Food Ordering System - Login");
        setSize(460, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout());
        JPanel card = UIUtils.card();
        card.setLayout(new GridBagLayout());

        card.add(UIUtils.title("Online Food Ordering System"), UIUtils.gbc(0, 0));
        card.add(UIUtils.label("Username"), UIUtils.gbc(0, 1));
        card.add(usernameField, UIUtils.gbc(0, 2));
        card.add(UIUtils.label("Password"), UIUtils.gbc(0, 3));
        card.add(passwordField, UIUtils.gbc(0, 4));
        card.add(UIUtils.label("Role"), UIUtils.gbc(0, 5));
        card.add(roleBox, UIUtils.gbc(0, 6));

        var loginButton = UIUtils.button("Login");
        var registerButton = UIUtils.secondaryButton("Register");
        var exitButton = UIUtils.dangerButton("Exit");
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(loginButton);
        buttons.add(registerButton);
        buttons.add(exitButton);
        card.add(buttons, UIUtils.gbc(0, 7));

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
        exitButton.addActionListener(e -> System.exit(0));

        page.add(card, BorderLayout.CENTER);
        setContentPane(page);
    }

    private void login() {
        try {
            User user = loginController.login(usernameField.getText().trim(),
                    new String(passwordField.getPassword()), roleBox.getSelectedItem().toString());
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid username, password, or role.");
                return;
            }
            if ("Admin".equalsIgnoreCase(user.getRole())) {
                new AdminDashboardFrame(user).setVisible(true);
            } else {
                new DashboardFrame(user).setVisible(true);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Login failed: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
