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

    public CategoryService(DaoRepository<CategoryData> repo) {
        this.repo = repo;
    }

    /**
     * Retrieves all categories in sorted order by ID (in-order traversal of the AVL tree).
     *
     * @return A List of CategoryData sorted by ID.
     */
    public List<CategoryData> getAllCategories() {
        return repo.getAllInOrder();
    }

}
