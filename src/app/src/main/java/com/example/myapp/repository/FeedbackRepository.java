package com.example.myapp.repository;

import android.content.Context;
import com.example.myapp.data.DataParser;
import com.example.myapp.data.DataSourceFactory;
import com.example.myapp.data.DataSourceFactory.SourceType;
import com.example.myapp.data.FeedbackDataParser;
import com.example.myapp.model.FeedbackData1;
import java.util.List;

/**
 * XML-backed repository for FeedbackData1.
 */
public class FeedbackRepositoryXml {
    private static FeedbackRepositoryXml instance;
    private final List<FeedbackData1> cache;

    private FeedbackRepositoryXml(Context context, String fileName) {
        DataParser<FeedbackData1> parser = new FeedbackDataParser();
        this.cache = DataSourceFactory.create(
                SourceType.FILE,
                context.getApplicationContext(),
                fileName,
                parser,
                0
        ).loadData();
    }

    public static synchronized FeedbackRepositoryXml getInstance(Context context) {
        if (instance == null) {
            instance = new FeedbackRepositoryXml(context, "feedbacks.xml");
        }
        return instance;
    }

    /**
     * Returns all FeedbackData1 items loaded from XML.
     */
    public List<FeedbackData1> getAll() {
        return cache;
    }

    /**
     * Finds a FeedbackData1 by its ID.
     */
    public FeedbackData1 getById(int id) {
        for (FeedbackData1 f : cache) {
            if (f.getId() == id) return f;
        }
        return null;
    }
}