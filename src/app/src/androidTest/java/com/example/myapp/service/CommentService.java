// src/androidTest/java/com/example/myapp/service/CommentService.java
package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.myapp.model.CommentData;

import java.util.ArrayList;
import java.util.List;

/**
 * Test-only stub for CommentService.
 * All methods operate on in-memory store and never hit Firebase.
 *
 * Author: Zhihao Li (u7985777)
 */
public class CommentService {
    private static final String TAG = "FeedbackDetailActivity";
    // Shared in-memory store for all test instances
    private static final List<CommentData> STORE = new ArrayList<>();
    private static final MutableLiveData<List<CommentData>> liveData = new MutableLiveData<>();

    public CommentService(Context ctx) {
        // Initialize LiveData with current STORE contents
        liveData.setValue(new ArrayList<>(STORE));
    }

    /** Clear all comments in the store (call in @Before). */
    public static void clearAll() {
        STORE.clear();
        liveData.postValue(new ArrayList<>());
    }

    /** Seed the store with a given list (optional). */
    public static void setAll(List<CommentData> items) {
        clearAll();
        if (items != null) {
            STORE.addAll(items);
            liveData.postValue(new ArrayList<>(STORE));
        }
    }

    /** Return a copy of all comments. */
    public List<CommentData> getAllComments() {
        return new ArrayList<>(STORE);
    }

    /** Return LiveData wrapping the in-memory list. */
    public LiveData<List<CommentData>> getAllCommentsLiveData() {
        return liveData;
    }

    /**
     * Add a comment to the in-memory store.
     * Logs the same message your Activity expects, so tests pass.
     */
    public void addComment(CommentData comment) {
        STORE.add(comment);
        liveData.postValue(new ArrayList<>(STORE));
        // This Log.d(...) replaces the Firebase write
        Log.d(TAG, "Success: Comment submitted successfully");
    }

    // (If you ever call deleteComment(...) in FeedbackDetailActivity, stub it similarly)
}