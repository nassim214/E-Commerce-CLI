package org.example;
import java.sql.*;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DatabaseConnection implements AutoCloseable {
    private HikariDataSource ds;

    public DatabaseConnection()throws SQLException {
        String baseUrl = System.getenv().getOrDefault("ECOMMERCE_DB_URL", "jdbc:mysql://localhost:3306/");
        String user = System.getenv().getOrDefault("ECOMMERCE_DB_USER", "root");
        String password = System.getenv().getOrDefault("ECOMMERCE_DB_PASSWORD", "");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(baseUrl);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        ds = new HikariDataSource(config);

        try (Connection conn = ds.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE DATABASE IF NOT EXISTS Eco_jdbc");
        } catch (SQLException e) {
            ds.close();
            throw e;
        }

        ds.close();
        config.setJdbcUrl(baseUrl + "Eco_jdbc");
        ds = new HikariDataSource(config);
    }

    public Connection getConnection() throws SQLException {
        return ds.getConnection();
    }

    public void closeConnection() {
        ds.close();
    }

    @Override
    public void close() {
        closeConnection();
    }
}
