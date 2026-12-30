package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class OrderDao {
    private final Connection connection;

    public OrderDao(Connection connection) {
        this.connection = connection;
    }

    public Order addToCart(Order order) throws SQLException {
        String sql = "INSERT INTO orders(user_id,product_id,quantity,total) VALUES(?,?,?,?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, order.getUser().getId());
            statement.setInt(2, order.getProduct().getId());
            statement.setInt(3, order.getQuantity());
            statement.setDouble(4, order.getTotal());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setId(keys.getInt(1));
                }
            }
        }
        return order;
    }

    public ArrayList<Order> getCart(int id) throws SQLException {
        ArrayList<Order> orders = new ArrayList<>();
        String sql = "SELECT o.id, u.username, p.name AS product_name, o.quantity, o.total, " +
                "p.price AS product_price, p.quantity AS stock_quantity " +
                "FROM orders o INNER JOIN users u ON o.user_id=u.id " +
                "INNER JOIN products p ON o.product_id=p.id WHERE o.user_id=? ORDER BY o.id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Users user = new Users(result.getString("username"));
                    Product product = new Product(result.getInt("stock_quantity"),
                            result.getDouble("product_price"), result.getString("product_name"), 0);
                    orders.add(new Order(result.getInt("id"), user, product, result.getInt("quantity"),
                            result.getDouble("total")));
                }
            }
        }
        return orders;
    }

    public boolean removeFromCart(int orderId, int userId) throws SQLException {
        String sql = "DELETE FROM orders WHERE id=? AND user_id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateCartQuantity(int orderId, int userId, int quantity, double total) throws SQLException {
        String sql = "UPDATE orders SET quantity=?, total=? WHERE id=? AND user_id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setDouble(2, total);
            statement.setInt(3, orderId);
            statement.setInt(4, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public int clearCart(int userId) throws SQLException {
        String sql = "DELETE FROM orders WHERE user_id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            return statement.executeUpdate();
        }
    }
}
