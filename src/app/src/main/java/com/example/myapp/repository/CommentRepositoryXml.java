package com.example.myapp.repository;

import android.content.Context;
import com.example.myapp.data.DataParser;
import com.example.myapp.factory_observer.DataSourceFactory;
import com.example.myapp.factory_observer.DataSourceFactory.SourceType;
import com.example.myapp.data.CommentDataParser;
import com.example.myapp.model.CommentData;
import java.util.List;

/**
 * XML-backed repository for CommentData.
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

    public static synchronized CommentRepositoryXml getInstance(Context context) {
        if (instance == null) {
            instance = new CommentRepositoryXml(context, "comments.xml");
        }
        return instance;
    }

    /**
     * Returns all CommentData items loaded from XML.
     */
    public List<CommentData> getAll() {
        return cache;
    }

    /**
     * Finds a CommentData by its ID.
     */
    public CommentData getById(int id) {
        for (CommentData c : cache) {
            if (c.getId() == id) return c;
        }
        return null;
    }
}