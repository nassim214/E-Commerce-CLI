package org.example;

public class Product {
    private int id;
    private String name;
    private double price;
    private int quantity;
    private Category category;

    public Product(int quantity, double price, String name, int id) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public Product(int quantity, double price, String name, Category category, int id) {
        this.quantity = quantity;
        this.price = price;
        this.name = name;
        this.id = id;
        this.category=category;
    }

    public Product(int quantity, double price, String name, Category category) {
        this.quantity = quantity;
        this.price = price;
        this.name = name;
        this.category=category;


    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getName() {
        return name;
    }


    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
