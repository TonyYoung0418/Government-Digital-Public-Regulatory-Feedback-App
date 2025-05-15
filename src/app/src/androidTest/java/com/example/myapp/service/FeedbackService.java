// androidTest/java/com/example/myapp/service/FeedbackService.java
package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.myapp.model.FeedbackData1;

import java.util.ArrayList;
import java.util.List;

/**
 * Test-only stub that overrides the production FeedbackService in
 * instrumentation tests. Uses a shared static in-memory store so that
 * any FeedbackService instance sees the same data, and it never touches Firestore.
 *
 * Author: Zhihao Li (u7985777)
 */
public class FeedbackService {

    private static final String TAG = "RegDetail";
    private static final List<FeedbackData1> STORE = new ArrayList<>();
    private static final MutableLiveData<List<FeedbackData1>> liveData = new MutableLiveData<>();

    /**
     * Matches the production constructor signature.
     * No backend initialization occurs here.
     */
    public FeedbackService(Context ctx) {
        // Seed our LiveData from the static store on every new instance
        liveData.setValue(new ArrayList<>(STORE));
    }

    // --- Test utilities ---

    /** Clear all feedback from the in-memory store. Call in your @Before to reset. */
    public static void clearAll() {
        STORE.clear();
        liveData.postValue(new ArrayList<>());
    }

    /**
     * Replace the in-memory store with the given list of feedbacks.
     * Call in @Before to seed test data.
     */
    public static void setAll(List<FeedbackData1> items) {
        clearAll();
        if (items != null) {
            STORE.addAll(items);
            liveData.postValue(new ArrayList<>(STORE));
        }
    }

    // --- Production-facing API (stubbed) ---

    /** Observes the current list of feedbacks. */
    public LiveData<List<FeedbackData1>> getFeedbackLiveData() {
        return liveData;
    }

    /** Returns a copy of all feedback in the store. */
    public List<FeedbackData1> getAllFeedback() {
        return new ArrayList<>(STORE);
    }

    /** Adds a new feedback entry to the store and notifies observers. */
    public void addFeedback(FeedbackData1 feedback) {
        STORE.add(feedback);
        liveData.postValue(new ArrayList<>(STORE));
        Log.d(TAG, "Feedback added: " + feedback.getContent());
    }

    /** Deletes a feedback entry from the store and notifies observers. */
    public void deleteFeedback(FeedbackData1 feedback) {
        STORE.remove(feedback);
        liveData.postValue(new ArrayList<>(STORE));
        Log.d(TAG, "Feedback deleted: " + feedback.getContent());
    }

    /** (Optional) stub getFeedbackById if you need it in tests */
    public FeedbackData1 getFeedbackById(int id) {
        for (FeedbackData1 f : STORE) {
            if (f.getId() == id) return f;
        }
        return null;
    }

    /**
     * Returns all feedback entries for the given user ID.
     * This satisfies MyFeedback_Activity’s call to getAllFeedbackByOneUser(...).
     */
    public List<FeedbackData1> getAllFeedbackByOneUser(int userId) {
        List<FeedbackData1> result = new ArrayList<>();
        for (FeedbackData1 f : STORE) {
            if (f.getUserID() == userId) {
                result.add(f);
            }
        }
        return result;
    }
}
