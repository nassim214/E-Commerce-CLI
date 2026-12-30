package org.example;

import java.util.ArrayList;

public class CategoryService {
    private final CategoryDao dao;

    public CategoryService(CategoryDao dao) {
        this.dao = dao;
    }

    public void addCategory() throws Exception {
        String name = ConsoleInput.readLine("Category name: ");
        String description = ConsoleInput.readLine("Category description: ");
        if (name.isEmpty()) {
            System.out.println("Category name cannot be empty.");
            return;
        }
        Category created = dao.addCategory(new Category(name, description));
        System.out.println("Category added with id " + created.getId() + ".");
    }

    public ArrayList<Category> viewAllCategories() throws Exception {
        ArrayList<Category> categories = dao.findAll();
        if (categories.isEmpty()) {
            System.out.println("No categories found.");
        }
        for (Category value : categories) {
            System.out.printf("ID: %d | %s | %s%n", value.getId(), value.getName(),
                    value.getDescription() == null ? "" : value.getDescription());
        }
        return categories;
    }

    public boolean updateCategory() throws Exception {
        int id = ConsoleInput.readInt("Category id to update: ");
        Category value = dao.getCategory(id);
        if (value == null) {
            System.out.println("Category not found.");
            return false;
        }
        String name = ConsoleInput.readLine("New name: ");
        String description = ConsoleInput.readLine("New description: ");
        if (name.isEmpty()) {
            System.out.println("Category name cannot be empty.");
            return false;
        }
        value.setName(name);
        value.setDescription(description);
        boolean updated = dao.updateCategory(value);
        System.out.println(updated ? "Category updated." : "Category not found.");
        return updated;
    }

    public boolean deleteCategory() throws Exception {
        int id = ConsoleInput.readInt("Category id to delete: ");
        boolean deleted = dao.deleteCategory(id);
        System.out.println(deleted ? "Category deleted." : "Category not found.");
        return deleted;
    }
}
