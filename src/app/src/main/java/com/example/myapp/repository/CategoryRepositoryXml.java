package com.example.myapp.repository;

import android.content.Context;
import com.example.myapp.data.DataParser;
import com.example.myapp.factory_observer.DataSourceFactory;
import com.example.myapp.factory_observer.DataSourceFactory.SourceType;
import com.example.myapp.data.CategoryDataParser;
import com.example.myapp.model.CategoryData;

import java.util.List;

/**
 * XML-backed repository for CategoryData instances.
 * Loads data from categories.xml located in assets.
 */
public class CategoryRepositoryXml {
    private static CategoryRepositoryXml instance;
    private final List<CategoryData> cache;

    private CategoryRepositoryXml(Context context, String fileName) {
        DataParser<CategoryData> parser = new CategoryDataParser();
        this.cache = DataSourceFactory.create(
                SourceType.FILE,
                context.getApplicationContext(),
                fileName,
                parser,
                0
        ).loadData();
    }

    /**
     * Returns the singleton instance, initializing on first access.
     *
     * @param context Android context for asset access
     * @return CategoryRepositoryXml singleton
     */
    public static synchronized CategoryRepositoryXml getInstance(Context context) {
        if (instance == null) {
            instance = new CategoryRepositoryXml(context, "categories.xml");
        }
        return instance;
    }

    /**
     * Retrieves a category by its unique ID.
     *
     * @param id category ID
     * @return CategoryData or null if not found
     */
    public CategoryData getById(int id) {
        for (CategoryData item : cache) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /**
     * Retrieves all categories loaded from XML.
     *
     * @return list of CategoryData
     */
    public List<CategoryData> getAll() {
        return cache;
    }
}