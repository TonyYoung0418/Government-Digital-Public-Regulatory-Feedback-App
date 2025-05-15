package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.LocalData;
import com.example.myapp.model.CategoryData;
import com.example.myapp.repository.DaoRepository;
import java.util.List;

/**
 * Service for accessing category data from a DaoRepository backed by AVL tree and Firestore.
 *
 * Author: Yixiao Zhao u8022117
 */
public class CategoryService {
    private final DaoRepository<CategoryData> repo;

    /**
     * Constructs a CategoryService using app context and repository lookup.
     */
    public CategoryService(Context context) {
        LocalData app = (LocalData) context.getApplicationContext();
        this.repo = app.getRepo("categories");
    }

    public CategoryService(DaoRepository<CategoryData> repo) {
        this.repo = repo;
    }

    /**
     * Retrieves all categories in sorted order by ID.
     */
    public List<CategoryData> getAllCategories() {
        return repo.getAllInOrder();
    }
}
