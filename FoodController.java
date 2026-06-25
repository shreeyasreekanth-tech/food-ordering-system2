package controller;

import database.DBConnection;
import model.FoodItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FoodController {
    public List<FoodItem> getAllFoodItems(boolean onlyAvailable) throws SQLException {
        String sql = onlyAvailable
                ? "SELECT * FROM food_items WHERE availability = TRUE ORDER BY category, food_name"
                : "SELECT * FROM food_items ORDER BY category, food_name";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            List<FoodItem> items = new ArrayList<>();
            while (rs.next()) {
                items.add(mapFood(rs));
            }
            return items;
        }
    }

    public List<FoodItem> searchFoodItems(String keyword, boolean onlyAvailable) throws SQLException {
        String sql = "SELECT * FROM food_items WHERE (food_name LIKE ? OR category LIKE ?)"
                + (onlyAvailable ? " AND availability = TRUE" : "")
                + " ORDER BY category, food_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<FoodItem> items = new ArrayList<>();
                while (rs.next()) {
                    items.add(mapFood(rs));
                }
                return items;
            }
        }
    }

    public void addFoodItem(FoodItem item) throws SQLException {
        String sql = "INSERT INTO food_items (food_name, category, price, availability) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getFoodName());
            ps.setString(2, item.getCategory());
            ps.setDouble(3, item.getPrice());
            ps.setBoolean(4, item.isAvailability());
            ps.executeUpdate();
        }
    }

    public void updateFoodItem(FoodItem item) throws SQLException {
        String sql = "UPDATE food_items SET food_name = ?, category = ?, price = ?, availability = ? WHERE food_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getFoodName());
            ps.setString(2, item.getCategory());
            ps.setDouble(3, item.getPrice());
            ps.setBoolean(4, item.isAvailability());
            ps.setInt(5, item.getFoodId());
            ps.executeUpdate();
        }
    }

    public void deleteFoodItem(int foodId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM food_items WHERE food_id = ?")) {
            ps.setInt(1, foodId);
            ps.executeUpdate();
        }
    }

    private FoodItem mapFood(ResultSet rs) throws SQLException {
        return new FoodItem(
                rs.getInt("food_id"),
                rs.getString("food_name"),
                rs.getString("category"),
                rs.getDouble("price"),
                rs.getBoolean("availability"));
    }
}
