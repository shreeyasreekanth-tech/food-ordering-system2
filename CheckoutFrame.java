package view;

import controller.OrderController;
import model.Cart;
import model.User;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class CheckoutFrame extends JFrame {
    private final User user;
    private final OrderController controller = new OrderController();
    private final JTextField addressField = UIUtils.textField();
    private final JComboBox<String> paymentBox = new JComboBox<>(new String[]{"Cash on Delivery", "Card", "UPI"});
    private final JTextArea summaryArea = new JTextArea();

    public CheckoutFrame(User user) {
        this.user = user;
        setTitle("Checkout");
        setSize(650, 520);
        setLocationRelativeTo(null);
        buildUI();
        loadSummary();
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout(12, 12));
        page.add(UIUtils.title("Checkout"), BorderLayout.NORTH);
        JPanel form = UIUtils.card();
        form.setLayout(new GridBagLayout());
        form.add(UIUtils.label("Delivery Address"), UIUtils.gbc(0, 0));
        form.add(addressField, UIUtils.gbc(0, 1));
        form.add(UIUtils.label("Payment Method"), UIUtils.gbc(0, 2));
        form.add(paymentBox, UIUtils.gbc(0, 3));

        summaryArea.setEditable(false);
        form.add(new JScrollPane(summaryArea), UIUtils.gbc(0, 4));
        page.add(form, BorderLayout.CENTER);

        var confirm = UIUtils.button("Confirm Order");
        var cancel = UIUtils.dangerButton("Cancel");
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(confirm);
        buttons.add(cancel);
        page.add(buttons, BorderLayout.SOUTH);

        confirm.addActionListener(e -> confirmOrder());
        cancel.addActionListener(e -> dispose());
        setContentPane(page);
    }

    private void loadSummary() {
        try {
            List<Cart> items = controller.getCartItems(user.getUserId());
            StringBuilder summary = new StringBuilder("Order Summary\n\n");
            for (Cart item : items) {
                summary.append(item.getFoodItem().getFoodName())
                        .append(" x ").append(item.getQuantity())
                        .append(" = Rs. ").append(String.format("%.2f", item.getSubtotal()))
                        .append('\n');
            }
            summary.append("\nTotal Bill: Rs. ").append(String.format("%.2f", controller.calculateTotal(items)));
            summaryArea.setText(summary.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load checkout summary: " + ex.getMessage());
        }
    }

    private void confirmOrder() {
        try {
            int orderId = controller.placeOrder(user, addressField.getText().trim(), paymentBox.getSelectedItem().toString());
            JOptionPane.showMessageDialog(this, controller.generateBill(orderId));
            new OrderStatusFrame(user).setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Order failed: " + ex.getMessage());
        }
    }
}
