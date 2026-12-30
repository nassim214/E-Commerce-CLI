package org.example;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class ProductDao {
    private final Connection connection;

    public ProductDao(Connection connection) {
        this.connection = connection;
    }

    public Product createProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products(quantity,price,name,category_id) VALUES(?,?,?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setInt(1, product.getQuantity());
            preparedStatement.setDouble(2, product.getPrice());
            preparedStatement.setString(3, product.getName());
            preparedStatement.setInt(4, product.getCategory().getId());
            preparedStatement.executeUpdate();
            try (ResultSet keys = preparedStatement.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setId(keys.getInt(1));
                }
            }
        }
        return product;
    }

    public ArrayList<Product> findAllProducts() throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name " +
                "FROM products p LEFT JOIN categories c ON p.category_id = c.id";
        ArrayList<Product> products = new ArrayList<>();
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                    Category category = new Category(
                            resultSet.getInt("category_id"),
                            resultSet.getString("category_name")
                    );
                    Product product = new Product(
                            resultSet.getInt("quantity"),
                            resultSet.getDouble("price"),
                            resultSet.getString("name"),
                            category,
                            resultSet.getInt("id")

                    );
                    products.add(product);
            }
        }
        return products;
    }

    public ArrayList<Product> searchProducts(String search) throws SQLException {
        String query = "SELECT p.*, c.name AS category_name FROM products p " +
                "LEFT JOIN categories c ON p.category_id = c.id WHERE p.name LIKE ?";
        ArrayList<Product> products = new ArrayList<>();
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, "%" + search + "%");
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Category category = new Category(resultSet.getInt("category_id"),
                            resultSet.getString("category_name"));
                    Product product = new Product(resultSet.getInt("quantity"),
                            resultSet.getDouble("price"), resultSet.getString("name"),
                            category, resultSet.getInt("id"));
                    products.add(product);
                }
            }
        }
        return products;
    }

    public boolean updateProduct(Product product) throws SQLException {
        String query = "UPDATE products SET name=?, price=?, quantity=?, category_id=? WHERE id=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, product.getName());
            preparedStatement.setDouble(2, product.getPrice());
            preparedStatement.setInt(3, product.getQuantity());
            preparedStatement.setInt(4, product.getCategory().getId());
            preparedStatement.setInt(5, product.getId());
            return preparedStatement.executeUpdate() > 0;
        }
    }

    public boolean deleteProduct(int id) throws SQLException {
        String query = "DELETE FROM products WHERE id=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            return preparedStatement.executeUpdate() > 0;
        }
    }

    public Product getProduct(int id) throws SQLException {
        String query = "SELECT p.*, c.name AS category_name FROM products p " +
                "LEFT JOIN categories c ON p.category_id = c.id WHERE p.id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    Category category = new Category(resultSet.getInt("category_id"),
                            resultSet.getString("category_name"));
                    return new Product(resultSet.getInt("quantity"), resultSet.getDouble("price"),
                            resultSet.getString("name"), category, resultSet.getInt("id"));
                }
            }
        }
        return null;
    }

}
