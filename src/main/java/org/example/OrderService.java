package org.example;

import java.sql.SQLException;
import java.util.ArrayList;

public class OrderService {
    private final OrderDao dao;
    private final ProductService productService;

    public OrderService(OrderDao dao, ProductService productService) {
        this.dao = dao;
        this.productService = productService;
    }

    public void addOrder(Users currentUser) throws Exception {
        int productId = ConsoleInput.readInt("Product id: ");
        Product product = productService.getProduct(productId);
        if (product == null) {
            return;
        }
        int quantity = ConsoleInput.readInt("Quantity: ");
        if (quantity <= 0 || quantity > product.getQuantity()) {
            System.out.println("Quantity must be positive and no greater than available stock.");
            return;
        }
        Order order = new Order(0, currentUser, product, quantity, product.getPrice() * quantity);
        dao.addToCart(order);
        System.out.printf("Added to cart. Order id: %d | total: %.2f%n", order.getId(), order.getTotal());
    }

    public ArrayList<Order> getAllOrders(int userId) throws SQLException {
        ArrayList<Order> orders = dao.getCart(userId);
        if (orders.isEmpty()) {
            System.out.println("Your cart is empty.");
            return orders;
        }
        for (Order order : orders) {
            System.out.printf("Cart item id: %d | %s | quantity: %d | unit price: %.2f | total: %.2f%n",
                    order.getId(), order.getProduct().getName(), order.getQuantity(),
                    order.getProduct().getPrice(), order.getTotal());
        }
        return orders;
    }

    public boolean updateQuantity(Users currentUser) throws Exception {
        int orderId = ConsoleInput.readInt("Cart item id: ");
        int quantity = ConsoleInput.readInt("New quantity: ");
        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return false;
        }
        ArrayList<Order> orders = dao.getCart(currentUser.getId());
        for (Order order : orders) {
            if (order.getId() == orderId) {
                if (quantity > order.getProduct().getQuantity()) {
                    System.out.println("Requested quantity exceeds available stock.");
                    return false;
                }
                boolean updated = dao.updateCartQuantity(orderId, currentUser.getId(), quantity,
                        order.getProduct().getPrice() * quantity);
                System.out.println(updated ? "Cart quantity updated." : "Cart item not found.");
                return updated;
            }
        }
        System.out.println("Cart item not found.");
        return false;
    }

    public boolean removeFromCart(Users currentUser) throws SQLException {
        getAllOrders(currentUser.getId());
        int orderId = ConsoleInput.readInt("Cart item id to remove: ");
        boolean removed = dao.removeFromCart(orderId, currentUser.getId());
        System.out.println(removed ? "Cart item removed." : "Cart item not found.");
        return removed;
    }

    public void clearCart(Users currentUser) throws SQLException {
        int removed = dao.clearCart(currentUser.getId());
        System.out.println(removed == 0 ? "Your cart was already empty." : "Cart cleared.");
    }
}
