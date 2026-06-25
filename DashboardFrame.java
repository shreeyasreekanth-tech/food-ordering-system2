package view;

import model.User;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class DashboardFrame extends JFrame {
    private final User user;
    private final JTextField searchField = UIUtils.textField();

    public DashboardFrame(User user) {
        this.user = user;
        setTitle("Customer Dashboard");
        setSize(760, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout(12, 12));
        page.add(UIUtils.title("Welcome, " + user.getFullName()), BorderLayout.NORTH);

        JPanel center = UIUtils.card();
        center.setLayout(new BorderLayout(10, 10));
        center.add(new JLabel("Food Categories: Pizza | Burgers | Snacks | Drinks | Desserts | South Indian | North Indian"), BorderLayout.NORTH);

        JPanel actions = new JPanel(new GridLayout(2, 3, 12, 12));
        actions.setOpaque(false);
        var menu = UIUtils.button("Menu");
        var cart = UIUtils.button("Cart");
        var status = UIUtils.button("Order Status");
        var logout = UIUtils.dangerButton("Logout");
        actions.add(searchField);
        actions.add(menu);
        actions.add(cart);
        actions.add(status);
        actions.add(logout);
        center.add(actions, BorderLayout.CENTER);

        menu.addActionListener(e -> new MenuFrame(user, searchField.getText().trim()).setVisible(true));
        cart.addActionListener(e -> new CartFrame(user).setVisible(true));
        status.addActionListener(e -> new OrderStatusFrame(user).setVisible(true));
        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        page.add(center, BorderLayout.CENTER);
        setContentPane(page);
    }
}
