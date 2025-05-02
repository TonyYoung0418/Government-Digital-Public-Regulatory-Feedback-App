package com.example.myapp.service;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.repository.DaoRepository;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for managing feedback entries.
 * Delegates operations to a DAO-backed repository that synchronizes
 * an in-memory AVL tree with Firestore.
 */
public class FeedbackService {
    private static final String TAG = "FeedbackService";

    // DAO-backed repository for feedback data
    private final DaoRepository<FeedbackData1> repo;

    // Direct reference to Firestore collection
    private final CollectionReference feedbacksCollection;

    /**
     * Constructs the service by initializing the DAO repository
     * for the "feedbacks" collection.
     */
    public FeedbackService() {
        // Note: Uses the collection name "feedbackT" from FeedbackData1Uploader
        this.repo = new DaoRepository<>("feedbackT", FeedbackData1.class);
        this.feedbacksCollection = FirebaseFirestore.getInstance().collection("feedbackT");
    }

    /**
     * Callback interface for asynchronously fetching feedback data
     */
    public interface FeedbackDataCallback {
        /**
         * Called when feedback data is ready
         *
         * @param success Whether data was successfully retrieved
         * @param feedbacks List of retrieved feedback entries
         */
        void onComplete(boolean success, List<FeedbackData1> feedbacks);
    }

    /**
     * Callback interface for a single feedback entry
     */
    public interface SingleFeedbackCallback {
        /**
         * Called when a single feedback entry is ready
         *
         * @param success Whether data was successfully retrieved
         * @param feedback The retrieved feedback object
         */
        void onComplete(boolean success, FeedbackData1 feedback);
    }

    /**
     * Asynchronously retrieves all feedback entries
     *
     * @param callback Callback triggered when data is ready
     */
    public void getAllFeedbackAsync(@NonNull FeedbackDataCallback callback) {
        // First attempt to retrieve from AVL tree (if already loaded)
        List<FeedbackData1> cachedData = repo.getAllInOrder();
        if (cachedData != null && !cachedData.isEmpty()) {
            callback.onComplete(true, cachedData);
            return;
        }

        // If no data in AVL tree, fetch directly from Firestore
        feedbacksCollection.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            List<FeedbackData1> feedbacks = queryDocumentSnapshots.toObjects(FeedbackData1.class);
                            callback.onComplete(true, feedbacks);
                        } else {
                            callback.onComplete(false, new ArrayList<>());
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Failed to get feedbacks from Firestore", e);
                        callback.onComplete(false, new ArrayList<>());
                    }
                });
    }

    /**
     * Asynchronously retrieves a single feedback entry by ID
     *
     * @param feedbackId The ID of the feedback
     * @param callback Callback triggered when data is ready
     */
    public void getFeedbackByIdAsync(int feedbackId, @NonNull SingleFeedbackCallback callback) {
        // First attempt to retrieve from AVL tree (if already loaded)
        for (FeedbackData1 f : repo.getAllInOrder()) {
            if (f.getId() == feedbackId) {
                callback.onComplete(true, f);
                return;
            }
        }

        // If not found in AVL tree, fetch directly from Firestore
        feedbacksCollection.whereEqualTo("feedback_id", feedbackId).get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            FeedbackData1 feedback = queryDocumentSnapshots.getDocuments().get(0).toObject(FeedbackData1.class);
                            callback.onComplete(true, feedback);
                        } else {
                            callback.onComplete(false, null);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Failed to get feedback with ID " + feedbackId, e);
                        callback.onComplete(false, null);
                    }
                });
    }

    /**
     * Retrieves all feedback entries in sorted order by ID (in-order traversal).
     *
     * Retained synchronous method for backward compatibility
     *
     * @return A List of FeedbackData1 sorted by their ID.
     */
    public List<FeedbackData1> getAllFeedback() {
        return repo.getAllInOrder();
    }

    /**
     * Finds a single feedback entry by its unique ID.
     *
     * Retained synchronous method for backward compatibility
     *
     * @param feedbackId The unique identifier of the feedback.
     * @return The matching FeedbackData1 if found; otherwise null.
     */
    public FeedbackData1 getFeedbackById(int feedbackId) {
        for (FeedbackData1 f : repo.getAllInOrder()) {
            if (f.getId() == feedbackId) {
                return f;
            }
        }
        return null;
    }

    /**
     * Adds a new feedback entry, updating both the in-memory tree and Firestore.
     *
     * @param feedback The FeedbackData1 to add.
     */
    public void addFeedback(FeedbackData1 feedback) {
        repo.add(feedback);
    }

    /**
     * Updates an existing feedback entry, updating both the in-memory tree and Firestore.
     *
     * @param feedback The FeedbackData1 to update.
     */
    public void updateFeedback(FeedbackData1 feedback) {
        repo.update(feedback);
    }

    /**
     * Deletes a feedback entry, removing it from both the in-memory tree and Firestore.
     *
     * @param feedback The FeedbackData1 to delete.
     */
    public void deleteFeedback(FeedbackData1 feedback) {
        repo.delete(feedback);
    }
}