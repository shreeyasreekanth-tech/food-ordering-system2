package view;

import controller.FoodController;
import model.FoodItem;
import utils.UIUtils;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FoodManagementFrame extends JFrame {
    private final FoodController controller = new FoodController();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Food Name", "Category", "Price", "Available"}, 0);
    private final JTable table = new JTable(model);
    private final JTextField nameField = UIUtils.textField();
    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{
            "Pizza", "Burgers", "Snacks", "Drinks", "Desserts", "South Indian", "North Indian"});
    private final JTextField priceField = UIUtils.textField();
    private final JCheckBox availableBox = new JCheckBox("Available", true);
    private final JTextField searchField = UIUtils.textField();

    public FoodManagementFrame() {
        setTitle("Food Management");
        setSize(920, 620);
        setLocationRelativeTo(null);
        buildUI();
        loadFood("");
    }

    private void buildUI() {
        JPanel page = UIUtils.page();
        page.setLayout(new BorderLayout(12, 12));
        page.add(UIUtils.title("Manage Food Items"), BorderLayout.NORTH);

        JPanel form = UIUtils.card();
        form.setLayout(new GridBagLayout());
        form.add(UIUtils.label("Food Name"), UIUtils.gbc(0, 0));
        form.add(nameField, UIUtils.gbc(1, 0));
        form.add(UIUtils.label("Category"), UIUtils.gbc(0, 1));
        form.add(categoryBox, UIUtils.gbc(1, 1));
        form.add(UIUtils.label("Price"), UIUtils.gbc(0, 2));
        form.add(priceField, UIUtils.gbc(1, 2));
        form.add(availableBox, UIUtils.gbc(1, 3));

        var add = UIUtils.button("Add");
        var update = UIUtils.button("Update");
        var delete = UIUtils.dangerButton("Delete");
        var search = UIUtils.secondaryButton("Search");
        form.add(add, UIUtils.gbc(0, 4));
        form.add(update, UIUtils.gbc(1, 4));
        form.add(delete, UIUtils.gbc(0, 5));
        form.add(searchField, UIUtils.gbc(1, 5));
        form.add(search, UIUtils.gbc(2, 5));

        page.add(form, BorderLayout.WEST);
        page.add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> fillSelected());
        add.addActionListener(e -> save(false));
        update.addActionListener(e -> save(true));
        delete.addActionListener(e -> deleteFood());
        search.addActionListener(e -> loadFood(searchField.getText().trim()));
        setContentPane(page);
    }

    private void loadFood(String keyword) {
        try {
            List<FoodItem> items = keyword.isEmpty()
                    ? controller.getAllFoodItems(false)
                    : controller.searchFoodItems(keyword, false);
            model.setRowCount(0);
            for (FoodItem item : items) {
                model.addRow(new Object[]{item.getFoodId(), item.getFoodName(), item.getCategory(),
                        item.getPrice(), item.isAvailability()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load food: " + ex.getMessage());
        }
    }

    private void save(boolean update) {
        try {
            FoodItem item = new FoodItem();
            item.setFoodName(nameField.getText().trim());
            item.setCategory(categoryBox.getSelectedItem().toString());
            item.setPrice(Double.parseDouble(priceField.getText().trim()));
            item.setAvailability(availableBox.isSelected());
            if (item.getFoodName().isEmpty() || item.getPrice() < 0) {
                JOptionPane.showMessageDialog(this, "Enter valid food name and price.");
                return;
            }
            if (update) {
                Integer id = selectedFoodId();
                if (id == null) {
                    return;
                }
                item.setFoodId(id);
                controller.updateFoodItem(item);
            } else {
                controller.addFoodItem(item);
            }
            clearForm();
            loadFood("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage());
        }
    }

    private void deleteFood() {
        Integer id = selectedFoodId();
        if (id == null) {
            return;
        }
        try {
            controller.deleteFoodItem(id);
            clearForm();
            loadFood("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage());
        }
    }

    private Integer selectedFoodId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a food item first.");
            return null;
        }
        return Integer.parseInt(model.getValueAt(row, 0).toString());
    }

    private void fillSelected() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            nameField.setText(model.getValueAt(row, 1).toString());
            categoryBox.setSelectedItem(model.getValueAt(row, 2).toString());
            priceField.setText(model.getValueAt(row, 3).toString());
            availableBox.setSelected(Boolean.parseBoolean(model.getValueAt(row, 4).toString()));
        }
    }

    private void clearForm() {
        nameField.setText("");
        priceField.setText("");
        availableBox.setSelected(true);
    }
}
