package com.example.myapp.repository;

import android.content.Context;
import com.example.myapp.data.DataParser;
import com.example.myapp.data.UserDataParser;
import com.example.myapp.factory_observer.DataSourceFactory;
import com.example.myapp.factory_observer.DataSourceFactory.SourceType;
import com.example.myapp.data.FeedbackData1Parser;
import com.example.myapp.model.FeedbackData1;

import java.util.List;

/**
 * XML-backed repository for FeedbackData1 instances.
 * Loads data from feedbacks.xml located in assets.
 */
public class FeedbackRepositoryXml {
    private static FeedbackRepositoryXml instance;
    private final List<FeedbackData1> cache;

    private FeedbackRepositoryXml(Context context, String fileName) {
        // after — pass in the UserDataParser that it needs
        DataParser<FeedbackData1> parser =
                new FeedbackData1Parser(new UserDataParser());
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
     * @return FeedbackRepositoryXml singleton
     */
    public static synchronized FeedbackRepositoryXml getInstance(Context context) {
        if (instance == null) {
            instance = new FeedbackRepositoryXml(context, "feedbacks.xml");
        }
        return instance;
    }

    /**
     * Retrieves a feedback entry by its unique ID.
     *
     * @param id feedback ID
     * @return FeedbackData1 or null if not found
     */
    public FeedbackData1 getById(int id) {
        for (FeedbackData1 item : cache) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /**
     * Retrieves all feedback entries loaded from XML.
     *
     * @return list of FeedbackData1
     */
    public List<FeedbackData1> getAll() {
        return cache;
    }

    public void saveOrUpdate(FeedbackData1 feedback) {
        //TO DO
    }
}