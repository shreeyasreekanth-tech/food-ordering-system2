package view;

import controller.FoodController;
import controller.OrderController;
import model.FoodItem;
import model.User;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

public class MenuFrame extends JFrame {
    private final User user;
    private final FoodController foodController = new FoodController();
    private final OrderController orderController = new OrderController();
    private final JPanel grid = new JPanel(new GridLayout(0, 3, 12, 12));
    private final JTextField searchField = UIUtils.textField();

    public MenuFrame(User user, String initialSearch) {
        this.user = user;
        searchField.setText(initialSearch);
        setTitle("Food Menu");
        setSize(900, 620);
        setLocationRelativeTo(null);
        buildUI();
        loadMenu();
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout(12, 12));
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        top.add(UIUtils.title("Food Menu"), BorderLayout.WEST);
        var search = UIUtils.button("Search");
        top.add(searchField, BorderLayout.CENTER);
        top.add(search, BorderLayout.EAST);
        page.add(top, BorderLayout.NORTH);

        grid.setOpaque(false);
        page.add(new JScrollPane(grid), BorderLayout.CENTER);
        var cart = UIUtils.secondaryButton("Open Cart");
        page.add(cart, BorderLayout.SOUTH);

        search.addActionListener(e -> loadMenu());
        cart.addActionListener(e -> new CartFrame(user).setVisible(true));
        setContentPane(page);
    }

    private void loadMenu() {
        try {
            List<FoodItem> items = searchField.getText().trim().isEmpty()
                    ? foodController.getAllFoodItems(true)
                    : foodController.searchFoodItems(searchField.getText().trim(), true);
            grid.removeAll();
            for (FoodItem item : items) {
                grid.add(foodCard(item));
            }
            grid.revalidate();
            grid.repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load menu: " + ex.getMessage());
        }
    }

    private JPanel foodCard(FoodItem item) {
        JPanel card = UIUtils.card();
        card.setLayout(new GridLayout(0, 1, 6, 6));
        card.add(new JLabel(item.getFoodName()));
        card.add(new JLabel("Category: " + item.getCategory()));
        card.add(new JLabel("Price: Rs. " + String.format("%.2f", item.getPrice())));
        var add = UIUtils.button("Add to Cart");
        card.add(add);
        add.addActionListener(e -> {
            try {
                orderController.addToCart(user.getUserId(), item.getFoodId(), 1);
                JOptionPane.showMessageDialog(this, item.getFoodName() + " added to cart.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not add item: " + ex.getMessage());
            }
        });
        return card;
    }
}
