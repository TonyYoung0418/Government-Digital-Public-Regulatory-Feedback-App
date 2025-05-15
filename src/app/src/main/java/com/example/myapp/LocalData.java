package com.example.myapp;

import android.app.Application;

import com.example.myapp.factory_observer.RepositoryFactory;
import com.example.myapp.model.AccountData;
import com.example.myapp.model.CategoryData;
import com.example.myapp.model.CommentData;
import com.example.myapp.model.DataItem;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.model.RegulationData;
import com.example.myapp.repository.DaoRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Application-level singleton for storing DAO repositories across the app lifecycle.
 * Initializes the repositories for regulations, feedbacks, and comments.
 *
 * Author: Feiran Wu u7896083
 */
public class LocalData extends Application {

    // Map from FireStore collection name to its DaoRepository instance
    private final Map<String, DaoRepository<? extends DataItem>> repos = new HashMap<>();

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize each repository with its collection name and POJO class
        repos.put("regulations", RepositoryFactory.getDaoRepository("regulations", RegulationData.class));
        repos.put("feedbacks",  RepositoryFactory.getDaoRepository("feedbackT", FeedbackData1.class));
        repos.put("comments",   RepositoryFactory.getDaoRepository("comments", CommentData.class));
    }

    /**
     * Retrieves the repository instance for a given FireStore collection.
     *
     * @param collectionName the name of the FireStore collection
     * @param <T>            the type of the data item
     * @return a typed DaoRepository
     */
    public <T extends DataItem> DaoRepository<T> getRepo(String collectionName) {
        return (DaoRepository<T>) repos.get(collectionName);
    }
}


