package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.repository.FeedbackRepositoryXml;

import java.util.List;

/**
 * Service layer for business operations on feedback entries.
 * Delegates to XML-backed repository.
 */
public class FeedbackServiceXml {
    private final FeedbackRepositoryXml repo;

    /**
     * Constructs the service with application context for repository.
     *
     * @param context Android context used by repository
     */
    public FeedbackServiceXml(Context context) {
        this.repo = FeedbackRepositoryXml.getInstance(context);
    }

    /**
     * Retrieves all feedback entries.
     *
     * @return list of FeedbackData1
     */
    public List<FeedbackData1> getAllFeedback() {
        return repo.getAll();
    }

    /**
     * Retrieves a feedback entry by its ID.
     *
     * @param feedbackId unique identifier
     * @return FeedbackData1 or null if not found
     */
    public FeedbackData1 getFeedbackById(int feedbackId) {
        return repo.getById(feedbackId);
    }
}