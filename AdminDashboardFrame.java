package view;

import controller.LoginController;
import model.User;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class AdminDashboardFrame extends JFrame {
    private final User admin;

    public AdminDashboardFrame(User admin) {
        this.admin = admin;
        setTitle("Admin Dashboard");
        setSize(700, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout(12, 12));
        page.add(UIUtils.title("Admin Dashboard - " + admin.getFullName()), BorderLayout.NORTH);
        JPanel actions = UIUtils.card();
        actions.setLayout(new GridLayout(2, 2, 12, 12));
        var food = UIUtils.button("Manage Food Items");
        var orders = UIUtils.button("View Orders");
        var customers = UIUtils.secondaryButton("Manage Customers");
        var logout = UIUtils.dangerButton("Logout");
        actions.add(food);
        actions.add(orders);
        actions.add(customers);
        actions.add(logout);
        page.add(actions, BorderLayout.CENTER);

        food.addActionListener(e -> new FoodManagementFrame().setVisible(true));
        orders.addActionListener(e -> new OrderManagementFrame().setVisible(true));
        customers.addActionListener(e -> showCustomers());
        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        setContentPane(page);
    }

    private void showCustomers() {
        try {
            DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Email", "Phone", "Username"}, 0);
            for (User customer : new LoginController().getCustomers()) {
                tableModel.addRow(new Object[]{customer.getUserId(), customer.getFullName(),
                        customer.getEmail(), customer.getPhone(), customer.getUsername()});
            }
            JTable table = new JTable(tableModel);
            JOptionPane.showMessageDialog(this, new JScrollPane(table), "Customers", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load customers: " + ex.getMessage());
        }
    }
}
