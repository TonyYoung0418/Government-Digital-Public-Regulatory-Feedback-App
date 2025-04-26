package com.example.myapp.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.myapp.data.DataParser;
import com.example.myapp.data.DataSource;
import com.example.myapp.factory_observer.DataSourceFactory;
import com.example.myapp.data.FeedbackDataParser;
import com.example.myapp.model.DataItem;
import com.example.myapp.factory_observer.DataObserver;
import com.example.myapp.model.FeedbackData;
import com.example.myapp.util.AVLTree;
import java.util.ArrayList;
import java.util.List;

import com.example.myapp.search.FeedbackDataSearcher;

public class DataRepository {
    private static DataRepository instance;
    private List<FeedbackData> feedbackList;       // Currently loaded (displayed) data items
    private AVLTree indexTree;                      // AVL tree index for fast ID-based lookup
    private DataSource<FeedbackData> dataSource;    // Current data source (file or stream)
    private List<DataObserver> observers;           // Registered observers for data changes
    private Handler handler;
    private Runnable dataStreamTask;

    private Context appContext;

    private DataRepository() {
        feedbackList = new ArrayList<>();
        indexTree = new AVLTree();
        observers = new ArrayList<>();
    }

    public static DataRepository getInstance() {
        if (instance == null) {
            instance = new DataRepository();
        }
        return instance;
    }

    /**
     * Load initial data from local XML file and initialize the streaming data source
     * @param context Application context used to access assets
     */
    public void initData(Context context) {
        // Create a streaming data source via factory (loads data internally)
        DataParser<FeedbackData> parser = new FeedbackDataParser();
        this.appContext = context.getApplicationContext();
        DataSource<FeedbackData> dataSource = DataSourceFactory.create(
                DataSourceFactory.SourceType.STREAM,
                appContext,               // ← 'this' is the Activity, which is a Context
                "data.xml",
                parser,
                Integer.MAX_VALUE
        );
        // Load initial batch of data (first 50 records)
        assert dataSource != null;
        List<FeedbackData> initialData = dataSource.loadData();
        feedbackList.clear();
        feedbackList.addAll(initialData);
        if (feedbackList.isEmpty()) {
            Log.d("DataRepository", "FeedbackList is empty");
        }
        // Build AVL index based on the current data
        for (DataItem item : feedbackList) {
            indexTree.insert(item);
        }
    }

    /**
     * Start simulating a data stream by adding new items every intervalMillis milliseconds
     * @param intervalMillis Delay in milliseconds between new data fetches
     */
    public void startStreaming(int intervalMillis) {
        if (dataSource == null) return;
        if (handler == null) {
            handler = new Handler(Looper.getMainLooper());
        }
        dataStreamTask = new Runnable() {
            @Override
            public void run() {
                FeedbackData newItem = dataSource.getNextData();
                if (newItem != null) {
                    // Add the new item to the list and index
                    feedbackList.add(newItem);
                    indexTree.insert(newItem);
                    // Notify all observers about the new data
                    for (DataObserver obs : observers) {
                        obs.onDataAdded(newItem);
                    }
                    // Schedule the next fetch
                    handler.postDelayed(this, intervalMillis);
                } else {
                    // No more data, stop scheduling
                    handler.removeCallbacks(this);
                }
            }
        };
        // Schedule first fetch after intervalMillis
        handler.postDelayed(dataStreamTask, intervalMillis);
    }

    /**
     * Stop the data streaming (e.g., when Activity is destroyed)
     */
    public void stopStreaming() {
        if (handler != null && dataStreamTask != null) {
            handler.removeCallbacks(dataStreamTask);
        }
    }

    /**
     * Register an observer to receive data change notifications
     * @param observer The observer to register
     */
    public void registerObserver(DataObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Unregister a previously registered observer
     * @param observer The observer to remove
     */
    public void unregisterObserver(DataObserver observer) {
        observers.remove(observer);
    }

    /**
     * Get the current list of data items
     * @return List of FeedbackData currently loaded
     */
    public List<FeedbackData> getDataList() {
        return feedbackList;
    }

    public List<FeedbackData> search(String query) {
        List<FeedbackData> allData = DataRepository.getInstance().getDataList();
        List<FeedbackData> results = FeedbackDataSearcher.searchFeedback(allData, query);
        return results;
    }
}


