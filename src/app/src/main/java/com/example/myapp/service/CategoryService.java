package com.example.myapp.service;

import android.content.Context;

import com.example.myapp.LocalData;
import com.example.myapp.model.CategoryData;
import com.example.myapp.repository.DaoRepository;

import java.util.List;

public class CategoryService {
    // Internal DaoRepository for managing the "categories" collection
    private final DaoRepository<CategoryData> repo;

    /**
     * Constructs a CategoryService by initializing the DaoRepository.
     * The collection name is fixed as "categories" and the item type as CategoryData.
     */
    public CategoryService(Context context) {
        LocalData app = (LocalData) context.getApplicationContext();
        this.repo = app.getRepo("categories");
    }

    /**
     * Retrieves all categories in sorted order by ID (in-order traversal of the AVL tree).
     *
     * @return A List of CategoryData sorted by ID.
     */
    public List<CategoryData> getAllCategories() {
        return repo.getAllInOrder();
    }

    /**
     * Finds a single CategoryData by its ID.
     *
     * @param categoryId The ID of the category to look up.
     * @return The matching CategoryData if found; otherwise, null.
     */
    public CategoryData getCategoryById(int categoryId) {
        // Iterate over the in-order list to locate the item
        for (CategoryData c : repo.getAllInOrder()) {
            if (c.getId() == categoryId) {
                return c;
            }
        }
        return null;
    }

    /**
     * Adds a new category to both the in-memory AVL tree and Firestore.
     *
     * @param category The CategoryData to add.
     */
    public void addCategory(CategoryData category) {
        repo.add(category);
    }

    /**
     * Updates an existing category in both the in-memory AVL tree and Firestore.
     *
     * @param category The CategoryData to update.
     */
    public void updateCategory(CategoryData category) {
        repo.update(category);
    }

    /**
     * Deletes a category from both the in-memory AVL tree and Firestore.
     *
     * @param category The CategoryData to delete.
     */
    public void deleteCategory(CategoryData category) {
        repo.delete(category);
    }
}
