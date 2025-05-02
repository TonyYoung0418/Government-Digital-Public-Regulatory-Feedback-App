package com.example.myapp;

import android.app.Application;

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

public class LocalData extends Application {
    // Map from Firestore collection name to its DaoRepository instance
    private final Map<String, DaoRepository<? extends DataItem>> repos = new HashMap<>();

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize each repository with its collection name and POJO class
        repos.put("accounts",   new DaoRepository<>("accounts",   AccountData.class));
        repos.put("categories", new DaoRepository<>("categories", CategoryData.class));
        repos.put("regulations", new DaoRepository<>("regulations", RegulationData.class));
        repos.put("feedbacks",  new DaoRepository<>("feedbackT",  FeedbackData1.class));
        repos.put("comments",   new DaoRepository<>("comments",   CommentData.class));
        // … add more as needed …
    }

    /**
     * Retrieves the DaoRepository for the given Firestore collection.
     *
     * @param collectionName the Firestore collection key (e.g. "accounts")
     * @param <T>            the DataItem subtype managed by the repository
     * @return the matching DaoRepository<T>, or null if not registered
     */
    @SuppressWarnings("unchecked")
    public <T extends DataItem> DaoRepository<T> getRepo(String collectionName) {
        return (DaoRepository<T>) repos.get(collectionName);
    }
}


