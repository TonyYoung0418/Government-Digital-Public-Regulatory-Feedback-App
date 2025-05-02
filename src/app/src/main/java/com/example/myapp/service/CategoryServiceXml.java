package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.model.CategoryData;
import com.example.myapp.repository.CategoryRepositoryXml;

import java.util.List;

/**
 * Service layer for business operations on categories.
 * Delegates to XML-backed repository.
 */
public class CategoryServiceXml {
    private final CategoryRepositoryXml repo;

    /**
     * Constructs the service with application context for repository.
     *
     * @param context Android context used by repository
     */
    public CategoryServiceXml(Context context) {
        this.repo = CategoryRepositoryXml.getInstance(context);
    }

    /**
     * Retrieves all categories.
     *
     * @return list of CategoryData
     */
    public List<CategoryData> getAllCategories() {
        return repo.getAll();
    }

    /**
     * Retrieves a category by its ID.
     *
     * @param categoryId unique identifier
     * @return CategoryData or null if not found
     */
    public CategoryData getCategoryById(int categoryId) {
        return repo.getById(categoryId);
    }
}