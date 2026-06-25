package view;

import controller.OrderController;
import model.Order;
import model.OrderItem;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class OrderManagementFrame extends JFrame {
    private final OrderController controller = new OrderController();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Order ID", "Customer", "Items", "Total", "Payment", "Status", "Date"}, 0);
    private final JTable table = new JTable(model);
    private final JTextField searchField = UIUtils.textField();
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending", "Confirmed", "Preparing", "Delivered"});

    public OrderManagementFrame() {
        setTitle("Order Management");
        setSize(980, 560);
        setLocationRelativeTo(null);
        buildUI();
        loadOrders();
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout(12, 12));
        page.add(UIUtils.title("Manage Customer Orders"), BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        var search = UIUtils.secondaryButton("Search Order ID");
        var all = UIUtils.secondaryButton("Show All");
        var update = UIUtils.button("Update Status");
        var bill = UIUtils.button("Show Bill");
        controls.add(searchField);
        controls.add(search);
        controls.add(all);
        controls.add(statusBox);
        controls.add(update);
        controls.add(bill);
        page.add(controls, BorderLayout.SOUTH);

        search.addActionListener(e -> searchOrder());
        all.addActionListener(e -> loadOrders());
        update.addActionListener(e -> updateStatus());
        bill.addActionListener(e -> showBill());
        setContentPane(page);
    }

    private void loadOrders() {
        try {
            fillTable(controller.getAllOrders());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load orders: " + ex.getMessage());
        }
    }

    private void searchOrder() {
        try {
            fillTable(controller.searchOrderById(Integer.parseInt(searchField.getText().trim())));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Search failed: " + ex.getMessage());
        }
    }

    private void fillTable(List<Order> orders) {
        model.setRowCount(0);
        for (Order order : orders) {
            String items = order.getItems().stream().map(this::formatItem).collect(Collectors.joining(", "));
            model.addRow(new Object[]{order.getOrderId(), order.getUser().getFullName(), items,
                    order.getTotalAmount(), order.getPaymentMethod(), order.getStatus(), order.getOrderDate()});
        }
    }

    private String formatItem(OrderItem item) {
        return item.getFoodItem().getFoodName() + " x " + item.getQuantity();
    }

    private Integer selectedOrderId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order first.");
            return null;
        }
        return Integer.parseInt(model.getValueAt(row, 0).toString());
    }

    private void updateStatus() {
        Integer orderId = selectedOrderId();
        if (orderId == null) {
            return;
        }
        try {
            controller.updateOrderStatus(orderId, statusBox.getSelectedItem().toString());
            loadOrders();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Status update failed: " + ex.getMessage());
        }
    }

    private void showBill() {
        Integer orderId = selectedOrderId();
        if (orderId == null) {
            return;
        }
        try {
            JOptionPane.showMessageDialog(this, controller.generateBill(orderId));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Bill generation failed: " + ex.getMessage());
        }
    }
}
