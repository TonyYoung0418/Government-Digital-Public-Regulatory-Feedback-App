package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myapp.LocalData;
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


    /**
     * Constructs the service by initializing the DAO repository
     * for the "feedbacks" collection.
     */
    public FeedbackService(Context context) {
        LocalData app = (LocalData) context.getApplicationContext();
        this.repo = app.getRepo("feedbacks");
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

    public List<FeedbackData1> getAllFeedbackByOneUser(int id){
        List<FeedbackData1> alldata = getAllFeedback();
        List<FeedbackData1> re = new ArrayList<>();
        for (FeedbackData1 fe : alldata){
            if (fe.getUserID() == id)
                re.add(fe);
        }
        return re;
    }
}