package org.example;

import java.util.ArrayList;

public class ProductService {
    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    public ProductService(ProductDao productDao, CategoryDao categoryDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
    }

    public Product getProduct(int productId) throws Exception {
        Product product = productDao.getProduct(productId);
        if (product == null) {
            System.out.println("Product not found.");
            return null;
        }
        printProduct(product);
        return product;
    }

    public Product addProduct() throws Exception {
        String name = ConsoleInput.readLine("Product name: ");
        double price = ConsoleInput.readDouble("Product price: ");
        int quantity = ConsoleInput.readInt("Product quantity: ");
        if (name.isEmpty() || !Double.isFinite(price) || price < 0 || quantity < 0) {
            System.out.println("Name is required; price and quantity cannot be negative.");
            return null;
        }

        ArrayList<Category> categories = categoryDao.findAll();
        if (categories.isEmpty()) {
            System.out.println("Create a category before adding a product.");
            return null;
        }
        printCategories(categories);
        int categoryId = ConsoleInput.readInt("Category id: ");
        Category selectedCategory = categoryDao.getCategory(categoryId);
        if (selectedCategory == null) {
            System.out.println("Category not found.");
            return null;
        }

        Product product = new Product(quantity, price, name, selectedCategory);
        productDao.createProduct(product);
        System.out.println("Product added with id " + product.getId() + ".");
        return product;
    }

    public ArrayList<Product> getProducts() throws Exception {
        ArrayList<Product> products = productDao.findAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products found.");
        }
        for (Product product : products) {
            printProduct(product);
        }
        return products;
    }

    public ArrayList<Product> searchProducts(String search) throws Exception {
        ArrayList<Product> products = productDao.searchProducts(search);
        if (products.isEmpty()) {
            System.out.println("No matching products found.");
        }
        for (Product product : products) {
            printProduct(product);
        }
        return products;
    }

    public boolean updateProduct() throws Exception {
        int id = ConsoleInput.readInt("Product id to update: ");
        Product product = productDao.getProduct(id);
        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }
        String name = ConsoleInput.readLine("New name: ");
        double price = ConsoleInput.readDouble("New price: ");
        int quantity = ConsoleInput.readInt("New quantity: ");
        if (name.isEmpty() || !Double.isFinite(price) || price < 0 || quantity < 0) {
            System.out.println("Name is required; price and quantity cannot be negative.");
            return false;
        }
        ArrayList<Category> categories = categoryDao.findAll();
        printCategories(categories);
        int categoryId = ConsoleInput.readInt("New category id: ");
        Category selectedCategory = categoryDao.getCategory(categoryId);
        if (selectedCategory == null) {
            System.out.println("Category not found.");
            return false;
        }
        product.setName(name);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setCategory(selectedCategory);
        boolean updated = productDao.updateProduct(product);
        System.out.println(updated ? "Product updated." : "Product not found.");
        return updated;
    }

    public boolean deleteProduct() throws Exception {
        int id = ConsoleInput.readInt("Product id to delete: ");
        boolean deleted = productDao.deleteProduct(id);
        System.out.println(deleted ? "Product deleted." : "Product not found.");
        return deleted;
    }

    private void printCategories(ArrayList<Category> categories) {
        for (Category value : categories) {
            System.out.println(value.getId() + ". " + value.getName());
        }
    }

    private void printProduct(Product product) {
        String categoryName = product.getCategory() == null ? "Uncategorized" : product.getCategory().getName();
        System.out.printf("ID: %d | %s | price: %.2f | quantity: %d | category: %s%n",
                product.getId(), product.getName(), product.getPrice(), product.getQuantity(), categoryName);
    }
}
