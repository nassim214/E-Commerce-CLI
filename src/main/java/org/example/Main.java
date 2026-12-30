package org.example;

import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try(DatabaseConnection databaseConnection = new DatabaseConnection();
         Connection conn = databaseConnection.getConnection()) {

            DatabaseSchema schema = new DatabaseSchema(conn);
            schema.createTables();
            UsersDao usersDao = new UsersDao(conn);
            CategoryDao categoryDao = new CategoryDao(conn);
            ProductDao productDao = new ProductDao(conn);
            OrderDao orderDao = new OrderDao(conn);

            AuthenticationService authenticationService = new AuthenticationService(usersDao);
            AuthenticationMenu authenticationMenu = new AuthenticationMenu(authenticationService);
            UserService userService = new UserService(usersDao);
            ProductService productService = new ProductService(productDao, categoryDao);
            CategoryService categoryService = new CategoryService(categoryDao);
            OrderService orderService = new OrderService(orderDao, productService);

            while (!authenticationMenu.isExitRequested()) {
                Users currentUser = authenticationMenu.showMenu();
                if (currentUser == null) {
                    continue;
                }
                if (currentUser.getRole() == Role.ADMIN) {
                    new AdminMenu(categoryService, productService).run();
                } else {
                    new MenuUser(userService, currentUser, productService, orderService).run();
                }
            }
        } catch (Exception e) {
            System.err.println("Application could not start: " + e.getMessage());
            e.printStackTrace();
        }
    }
}