package controller;

import database.DBConnection;
import model.Cart;
import model.FoodItem;
import model.Order;
import model.OrderItem;
import model.User;
import utils.ValidationUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class OrderController {
    public void addToCart(int userId, int foodId, int quantity) throws SQLException {
        String existing = "SELECT cart_id, quantity FROM cart WHERE user_id = ? AND food_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement check = con.prepareStatement(existing)) {
            check.setInt(1, userId);
            check.setInt(2, foodId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    updateCartQuantity(rs.getInt("cart_id"), rs.getInt("quantity") + quantity);
                    return;
                }
            }
        }

        String sql = "INSERT INTO cart (user_id, food_id, quantity) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, foodId);
            ps.setInt(3, quantity);
            ps.executeUpdate();
        }
    }

    public List<Cart> getCartItems(int userId) throws SQLException {
        String sql = """
                SELECT c.cart_id, c.user_id, c.quantity, f.*
                FROM cart c
                JOIN food_items f ON c.food_id = f.food_id
                WHERE c.user_id = ?
                ORDER BY c.cart_id
                """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Cart> cartItems = new ArrayList<>();
                while (rs.next()) {
                    FoodItem food = new FoodItem(
                            rs.getInt("food_id"),
                            rs.getString("food_name"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getBoolean("availability"));
                    cartItems.add(new Cart(rs.getInt("cart_id"), rs.getInt("user_id"), food, rs.getInt("quantity")));
                }
                return cartItems;
            }
        }
    }

    public void updateCartQuantity(int cartId, int quantity) throws SQLException {
        if (quantity <= 0) {
            removeCartItem(cartId);
            return;
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE cart SET quantity = ? WHERE cart_id = ?")) {
            ps.setInt(1, quantity);
            ps.setInt(2, cartId);
            ps.executeUpdate();
        }
    }

    public void removeCartItem(int cartId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM cart WHERE cart_id = ?")) {
            ps.setInt(1, cartId);
            ps.executeUpdate();
        }
    }

    public void clearCart(int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM cart WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public double calculateTotal(List<Cart> cartItems) {
        return cartItems.stream().mapToDouble(Cart::getSubtotal).sum();
    }

    public int placeOrder(User user, String address, String paymentMethod) throws SQLException {
        if (ValidationUtils.isBlank(address)) {
            throw new IllegalArgumentException("Delivery address is required.");
        }
        List<Cart> cartItems = getCartItems(user.getUserId());
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty. Add items before checkout.");
        }

        String orderSql = "INSERT INTO orders (user_id, total_amount, address, payment_method, status) VALUES (?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items (order_id, food_id, quantity, subtotal) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement orderPs = con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement itemPs = con.prepareStatement(itemSql)) {
                orderPs.setInt(1, user.getUserId());
                orderPs.setDouble(2, calculateTotal(cartItems));
                orderPs.setString(3, address);
                orderPs.setString(4, paymentMethod);
                orderPs.setString(5, "Pending");
                orderPs.executeUpdate();

                int orderId;
                try (ResultSet keys = orderPs.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Order ID could not be generated.");
                    }
                    orderId = keys.getInt(1);
                }

                for (Cart cart : cartItems) {
                    itemPs.setInt(1, orderId);
                    itemPs.setInt(2, cart.getFoodItem().getFoodId());
                    itemPs.setInt(3, cart.getQuantity());
                    itemPs.setDouble(4, cart.getSubtotal());
                    itemPs.addBatch();
                }
                itemPs.executeBatch();
                try (PreparedStatement clear = con.prepareStatement("DELETE FROM cart WHERE user_id = ?")) {
                    clear.setInt(1, user.getUserId());
                    clear.executeUpdate();
                }
                con.commit();
                return orderId;
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<Order> getOrdersForUser(int userId) throws SQLException {
        return loadOrders("WHERE o.user_id = ? ORDER BY o.order_date DESC", userId);
    }

    public List<Order> getAllOrders() throws SQLException {
        return loadOrders("ORDER BY o.order_date DESC");
    }

    public List<Order> searchOrderById(int orderId) throws SQLException {
        return loadOrders("WHERE o.order_id = ?", orderId);
    }

    public void updateOrderStatus(int orderId, String status) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE orders SET status = ? WHERE order_id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    public String generateBill(int orderId) throws SQLException {
        List<Order> orders = searchOrderById(orderId);
        if (orders.isEmpty()) {
            return "Order not found.";
        }
        Order order = orders.get(0);
        StringBuilder bill = new StringBuilder();
        bill.append("ONLINE FOOD ORDERING SYSTEM\n");
        bill.append("--------------------------------\n");
        bill.append("Order ID: ").append(order.getOrderId()).append('\n');
        bill.append("Customer: ").append(order.getUser().getFullName()).append('\n');
        bill.append("Payment: ").append(order.getPaymentMethod()).append('\n');
        bill.append("Status: ").append(order.getStatus()).append("\n\n");
        bill.append("Items:\n");
        for (OrderItem item : order.getItems()) {
            bill.append(item.getFoodItem().getFoodName())
                    .append(" x ").append(item.getQuantity())
                    .append(" = Rs. ").append(String.format("%.2f", item.getSubtotal()))
                    .append('\n');
        }
        bill.append("--------------------------------\n");
        bill.append("Total Bill: Rs. ").append(String.format("%.2f", order.getTotalAmount())).append('\n');
        return bill.toString();
    }

    private List<Order> loadOrders(String clause, Object... params) throws SQLException {
        String sql = """
                SELECT o.*, u.full_name, u.email, u.phone, u.username, u.password, u.role
                FROM orders o
                JOIN users u ON o.user_id = u.user_id
                """ + clause;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> orders = new ArrayList<>();
                while (rs.next()) {
                    Order order = new Order();
                    order.setOrderId(rs.getInt("order_id"));
                    order.setUser(new User(rs.getInt("user_id"), rs.getString("full_name"),
                            rs.getString("email"), rs.getString("phone"), rs.getString("username"),
                            rs.getString("password"), rs.getString("role")));
                    order.setTotalAmount(rs.getDouble("total_amount"));
                    order.setAddress(rs.getString("address"));
                    order.setPaymentMethod(rs.getString("payment_method"));
                    order.setStatus(rs.getString("status"));
                    Timestamp timestamp = rs.getTimestamp("order_date");
                    if (timestamp != null) {
                        order.setOrderDate(timestamp.toLocalDateTime());
                    }
                    order.setItems(loadOrderItems(con, order.getOrderId()));
                    orders.add(order);
                }
                return orders;
            }
        }
    }

    private List<OrderItem> loadOrderItems(Connection con, int orderId) throws SQLException {
        String sql = """
                SELECT oi.*, f.*
                FROM order_items oi
                JOIN food_items f ON oi.food_id = f.food_id
                WHERE oi.order_id = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                List<OrderItem> items = new ArrayList<>();
                while (rs.next()) {
                    FoodItem food = new FoodItem(rs.getInt("food_id"), rs.getString("food_name"),
                            rs.getString("category"), rs.getDouble("price"), rs.getBoolean("availability"));
                    items.add(new OrderItem(rs.getInt("order_item_id"), orderId, food,
                            rs.getInt("quantity"), rs.getDouble("subtotal")));
                }
                return items;
            }
        }
    }
}
