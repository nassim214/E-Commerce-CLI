package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSchema {
    private final Connection connection;

    public DatabaseSchema(Connection connection) {
        this.connection = connection;
    }

    public void createTables() throws SQLException {
        String[] statements = {
                "CREATE TABLE IF NOT EXISTS users (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "username VARCHAR(30) NOT NULL UNIQUE," +
                        "password_hash VARCHAR(255) NOT NULL," +
                        "age INT NOT NULL," +
                        "role VARCHAR(20) NOT NULL DEFAULT 'USER'" +
                        ") ENGINE=InnoDB",
                "CREATE TABLE IF NOT EXISTS categories (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "name VARCHAR(100) NOT NULL UNIQUE," +
                        "description TEXT," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                        ") ENGINE=InnoDB",
                "CREATE TABLE IF NOT EXISTS products (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "name VARCHAR(100) NOT NULL," +
                        "price DECIMAL(10,2) NOT NULL," +
                        "quantity INT NOT NULL DEFAULT 0," +
                        "category_id INT NOT NULL," +
                        "FOREIGN KEY (category_id) REFERENCES categories(id)" +
                        ") ENGINE=InnoDB",
                "CREATE TABLE IF NOT EXISTS orders (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "user_id INT NOT NULL," +
                        "product_id INT NOT NULL," +
                        "quantity INT NOT NULL," +
                        "total DECIMAL(10,2) NOT NULL," +
                        "FOREIGN KEY (user_id) REFERENCES users(id)," +
                        "FOREIGN KEY (product_id) REFERENCES products(id)" +
                                ") ENGINE=InnoDB"
        };

        try (Statement statement = connection.createStatement()) {
            for (String query : statements) {
                statement.execute(query);
            }
        }

        migrateLegacySchema();
    }

    private void migrateLegacySchema() throws SQLException {
        if (!hasColumn("users", "role")) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER'");
            }
        }
        if (!hasColumn("products", "category_id")) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("ALTER TABLE products ADD COLUMN category_id INT NULL");
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("INSERT INTO categories(name, description) " +
                    "VALUES('Uncategorized', 'Products migrated from the original schema') " +
                    "ON DUPLICATE KEY UPDATE id=LAST_INSERT_ID(id)");
            statement.execute("UPDATE products SET category_id=LAST_INSERT_ID() WHERE category_id IS NULL");
            statement.execute("ALTER TABLE products MODIFY category_id INT NOT NULL");
        }

        if (!hasCategoryForeignKey()) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("ALTER TABLE products ADD CONSTRAINT fk_products_category " +
                        "FOREIGN KEY (category_id) REFERENCES categories(id)");
            }
        }
    }

    private boolean hasColumn(String table, String column) throws SQLException {
        try (ResultSet columns = connection.getMetaData().getColumns(connection.getCatalog(), null, table, column)) {
            return columns.next();
        }
    }

    private boolean hasCategoryForeignKey() throws SQLException {
        try (ResultSet keys = connection.getMetaData().getImportedKeys(connection.getCatalog(), null, "products")) {
            while (keys.next()) {
                if ("categories".equalsIgnoreCase(keys.getString("PKTABLE_NAME"))
                        && "category_id".equalsIgnoreCase(keys.getString("FKCOLUMN_NAME"))) {
                    return true;
                }
            }
        }
        return false;
    }
}










