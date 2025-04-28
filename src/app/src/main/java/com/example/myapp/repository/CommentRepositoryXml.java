package com.example.myapp.repository;

import android.content.Context;
import com.example.myapp.data.DataParser;
import com.example.myapp.factory_observer.DataSourceFactory;
import com.example.myapp.factory_observer.DataSourceFactory.SourceType;
import com.example.myapp.data.CommentDataParser;
import com.example.myapp.model.CommentData;

import java.util.List;

/**
 * XML-backed repository for CommentData instances.
 * Loads data from comments.xml located in assets.
 */
public class CommentRepositoryXml {
    private static CommentRepositoryXml instance;
    private final List<CommentData> cache;

    private CommentRepositoryXml(Context context, String fileName) {
        DataParser<CommentData> parser = new CommentDataParser();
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
     * @return CommentRepositoryXml singleton
     */
    public static synchronized CommentRepositoryXml getInstance(Context context) {
        if (instance == null) {
            instance = new CommentRepositoryXml(context, "comments.xml");
        }
        return instance;
    }

    /**
     * Retrieves a comment by its unique ID.
     *
     * @param id comment ID
     * @return CommentData or null if not found
     */
    public CommentData getById(int id) {
        for (CommentData item : cache) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /**
     * Retrieves all comments loaded from XML.
     *
     * @return list of CommentData
     */
    public List<CommentData> getAll() {
        return cache;
    }

    public void saveOrUpdate(CommentData comment) {
        //TO DO
    }
}