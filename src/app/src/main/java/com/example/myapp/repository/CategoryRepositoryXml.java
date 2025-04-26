package com.example.myapp.repository;

import android.content.Context;
import com.example.myapp.data.DataParser;
import com.example.myapp.factory_observer.DataSourceFactory;
import com.example.myapp.factory_observer.DataSourceFactory.SourceType;
import com.example.myapp.data.CategoryDataParser;
import com.example.myapp.model.CategoryData;
import java.util.List;

/**
 * XML-backed repository for CategoryData.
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

    public static synchronized CategoryRepositoryXml getInstance(Context context) {
        if (instance == null) {
            instance = new CategoryRepositoryXml(context, "categories.xml");
        }
        return instance;
    }

    /**
     * Returns all CategoryData items loaded from XML.
     */
    public List<CategoryData> getAll() {
        return cache;
    }

    /**
     * Finds a CategoryData by its ID.
     */
    public CategoryData getById(int id) {
        for (CategoryData c : cache) {
            if (c.getId() == id) return c;
        }
        return null;
    }
}
