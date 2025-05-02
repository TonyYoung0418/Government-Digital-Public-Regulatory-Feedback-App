package com.example.myapp.service;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.repository.DaoRepository;

import java.util.List;

/**
 * Service layer for managing feedback entries.
 * Delegates operations to a DAO-backed repository that synchronizes
 * an in-memory AVL tree with Firestore.
 */
public class FeedbackService {
    // DAO-backed repository for feedback data
    private final DaoRepository<FeedbackData1> repo;

    /**
     * Constructs the service by initializing the DAO repository
     * for the "feedbacks" collection.
     */
    public FeedbackService() {
        this.repo = new DaoRepository<>("feedbacks", FeedbackData1.class);
    }

    /**
     * Retrieves all feedback entries in sorted order by ID (in-order traversal).
     *
     * @return a List of FeedbackData1 sorted by their ID.
     */
    public List<FeedbackData1> getAllFeedback() {
        return repo.getAllInOrder();
    }

    /**
     * Finds a single feedback entry by its unique ID.
     *
     * @param feedbackId the unique identifier of the feedback.
     * @return the matching FeedbackData1 if found; otherwise null.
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
     * @param feedback the FeedbackData1 to add.
     */
    public void addFeedback(FeedbackData1 feedback) {
        repo.add(feedback);
    }

    /**
     * Updates an existing feedback entry, updating both the in-memory tree and Firestore.
     *
     * @param feedback the FeedbackData1 to update.
     */
    public void updateFeedback(FeedbackData1 feedback) {
        repo.update(feedback);
    }

    /**
     * Deletes a feedback entry, removing it from both the in-memory tree and Firestore.
     *
     * @param feedback the FeedbackData1 to delete.
     */
    public void deleteFeedback(FeedbackData1 feedback) {
        repo.delete(feedback);
    }
}
