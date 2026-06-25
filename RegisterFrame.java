package view;

import controller.LoginController;
import model.User;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class RegisterFrame extends JFrame {
    private final JTextField nameField = UIUtils.textField();
    private final JTextField emailField = UIUtils.textField();
    private final JTextField phoneField = UIUtils.textField();
    private final JTextField usernameField = UIUtils.textField();
    private final JPasswordField passwordField = UIUtils.passwordField();
    private final JPasswordField confirmField = UIUtils.passwordField();
    private final LoginController controller = new LoginController();

    public RegisterFrame() {
        setTitle("Customer Registration");
        setSize(480, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout());
        JPanel card = UIUtils.card();
        card.setLayout(new GridBagLayout());

        card.add(UIUtils.title("Create Customer Account"), UIUtils.gbc(0, 0));
        addField(card, "Full Name", nameField, 1);
        addField(card, "Email", emailField, 3);
        addField(card, "Phone Number", phoneField, 5);
        addField(card, "Username", usernameField, 7);
        addField(card, "Password", passwordField, 9);
        addField(card, "Confirm Password", confirmField, 11);

        var register = UIUtils.button("Register");
        var back = UIUtils.secondaryButton("Back to Login");
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(register);
        buttons.add(back);
        card.add(buttons, UIUtils.gbc(0, 13));

        register.addActionListener(e -> register());
        back.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        page.add(card, BorderLayout.CENTER);
        setContentPane(page);
    }

    private void addField(JPanel panel, String label, java.awt.Component field, int row) {
        panel.add(UIUtils.label(label), UIUtils.gbc(0, row));
        panel.add(field, UIUtils.gbc(0, row + 1));
    }

    private void register() {
        User user = new User();
        user.setFullName(nameField.getText().trim());
        user.setEmail(emailField.getText().trim());
        user.setPhone(phoneField.getText().trim());
        user.setUsername(usernameField.getText().trim());
        user.setPassword(new String(passwordField.getPassword()));
        try {
            String result = controller.register(user, new String(confirmField.getPassword()));
            if ("SUCCESS".equals(result)) {
                JOptionPane.showMessageDialog(this, "Registration successful. Please login.");
                new LoginFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, result);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage());
        }
    }
}
