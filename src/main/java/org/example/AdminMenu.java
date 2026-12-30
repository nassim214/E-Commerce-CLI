package org.example;

public class AdminMenu implements Menu {
    private final ProductService productService;
    private final CategoryService categoryService;

    public AdminMenu(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @Override
    public void run() {
        int choice;
        do {
            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. Add category");
            System.out.println("2. View categories");
            System.out.println("3. Update category");
            System.out.println("4. Delete category");
            System.out.println("5. Add product");
            System.out.println("6. View products");
            System.out.println("7. Update product");
            System.out.println("8. Delete product");
            System.out.println("0. Logout");
            choice = ConsoleInput.readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1:
                        categoryService.addCategory();
                        break;
                    case 2:
                        categoryService.viewAllCategories();
                        break;
                    case 3:
                        categoryService.updateCategory();
                        break;
                    case 4:
                        categoryService.deleteCategory();
                        break;
                    case 5:
                        productService.addProduct();
                        break;
                    case 6:
                        productService.getProducts();
                        break;
                    case 7:
                        productService.updateProduct();
                        break;
                    case 8:
                        productService.deleteProduct();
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
