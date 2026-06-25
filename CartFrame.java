package view;

import controller.OrderController;
import model.Cart;
import model.User;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class CartFrame extends JFrame {
    private final User user;
    private final OrderController controller = new OrderController();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Cart ID", "Food", "Price", "Qty", "Subtotal"}, 0);
    private final JTable table = new JTable(model);

    public CartFrame(User user) {
        this.user = user;
        setTitle("Cart");
        setSize(760, 460);
        setLocationRelativeTo(null);
        buildUI();
        loadCart();
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout(12, 12));
        page.add(UIUtils.title("Your Cart"), BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);

        var update = UIUtils.button("Update Quantity");
        var remove = UIUtils.dangerButton("Remove Item");
        var checkout = UIUtils.button("Checkout");
        var continueShopping = UIUtils.secondaryButton("Continue Shopping");
        var clear = UIUtils.dangerButton("Clear Cart");
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(update);
        buttons.add(remove);
        buttons.add(checkout);
        buttons.add(continueShopping);
        buttons.add(clear);
        page.add(buttons, BorderLayout.SOUTH);

        update.addActionListener(e -> updateQuantity());
        remove.addActionListener(e -> removeSelected());
        clear.addActionListener(e -> clearCart());
        checkout.addActionListener(e -> new CheckoutFrame(user).setVisible(true));
        continueShopping.addActionListener(e -> {
            new MenuFrame(user, "").setVisible(true);
            dispose();
        });
        setContentPane(page);
    }

    private void loadCart() {
        try {
            model.setRowCount(0);
            List<Cart> items = controller.getCartItems(user.getUserId());
            for (Cart item : items) {
                model.addRow(new Object[]{item.getCartId(), item.getFoodItem().getFoodName(),
                        item.getFoodItem().getPrice(), item.getQuantity(), item.getSubtotal()});
            }
            setTitle("Cart - Total Rs. " + String.format("%.2f", controller.calculateTotal(items)));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load cart: " + ex.getMessage());
        }
    }

    private Integer selectedCartId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item first.");
            return null;
        }
        return Integer.parseInt(model.getValueAt(row, 0).toString());
    }

    private void updateQuantity() {
        Integer cartId = selectedCartId();
        if (cartId == null) {
            return;
        }
        String value = JOptionPane.showInputDialog(this, "Enter new quantity:");
        if (value == null) {
            return;
        }
        try {
            controller.updateCartQuantity(cartId, Integer.parseInt(value));
            loadCart();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Quantity update failed: " + ex.getMessage());
        }
    }

    private void removeSelected() {
        Integer cartId = selectedCartId();
        if (cartId == null) {
            return;
        }
        try {
            controller.removeCartItem(cartId);
            loadCart();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Remove failed: " + ex.getMessage());
        }
    }

    private void clearCart() {
        try {
            controller.clearCart(user.getUserId());
            loadCart();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Clear cart failed: " + ex.getMessage());
        }
    }
}
