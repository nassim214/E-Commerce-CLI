package org.example;

public class MenuUser implements Menu {
    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;
    private Users currentuser;

    public MenuUser(UserService userService, Users currentuser, ProductService productService,
                    OrderService orderService) {
        this.userService = userService;
        this.currentuser = currentuser;
        this.productService = productService;
        this.orderService = orderService;
    }

    @Override
    public void run() {
        int choice;
        do {
            System.out.println("\n========== USER MENU ==========");
            System.out.println("1. View profile");
            System.out.println("2. Update profile");
            System.out.println("3. Browse products");
            System.out.println("4. Search products");
            System.out.println("5. Add product to cart");
            System.out.println("6. View cart");
            System.out.println("7. Update cart quantity");
            System.out.println("8. Remove cart item");
            System.out.println("9. Clear cart");
            System.out.println("0. Logout");
            choice = ConsoleInput.readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1:
                        Users profile = userService.getProfile(currentuser);
                        if (profile == null) {
                            System.out.println("Profile not found.");
                            break;
                        }
                        currentuser = profile;
                        System.out.printf("ID: %d | username: %s | age: %d%n",
                                profile.getId(), profile.getUsername(), profile.getAge());
                        break;
                    case 2:
                        userService.updateProfile(currentuser);
                        break;
                    case 3:
                        productService.getProducts();
                        break;
                    case 4:
                        String search = ConsoleInput.readLine("Product name to search: ");
                        productService.searchProducts(search);
                        break;
                    case 5:
                        orderService.addOrder(currentuser);
                        break;
                    case 6:
                        orderService.getAllOrders(currentuser.getId());
                        break;
                    case 7:
                        orderService.updateQuantity(currentuser);
                        break;
                    case 8:
                        orderService.removeFromCart(currentuser);
                        break;
                    case 9:
                        orderService.clearCart(currentuser);
                        break;
                    case 0:
                        System.out.println("Logging out...");
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        } while (choice != 0);
    }
}
