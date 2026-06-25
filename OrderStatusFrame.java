package view;

import controller.OrderController;
import model.Order;
import model.OrderItem;
import model.User;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.util.stream.Collectors;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class OrderStatusFrame extends JFrame {
    private final User user;
    private final OrderController controller = new OrderController();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Order ID", "Order Date", "Ordered Items", "Total Bill", "Order Status"}, 0);

    public OrderStatusFrame(User user) {
        this.user = user;
        setTitle("Order Status");
        setSize(900, 460);
        setLocationRelativeTo(null);
        buildUI();
        loadOrders();
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout(12, 12));
        page.add(UIUtils.title("Order Status"), BorderLayout.NORTH);
        page.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        setContentPane(page);
    }

    private void loadOrders() {
        try {
            model.setRowCount(0);
            for (Order order : controller.getOrdersForUser(user.getUserId())) {
                String items = order.getItems().stream()
                        .map(this::formatItem)
                        .collect(Collectors.joining(", "));
                model.addRow(new Object[]{order.getOrderId(), order.getOrderDate(),
                        items, order.getTotalAmount(), order.getStatus()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load orders: " + ex.getMessage());
        }
    }

    private String formatItem(OrderItem item) {
        return item.getFoodItem().getFoodName() + " x " + item.getQuantity();
    }
}
