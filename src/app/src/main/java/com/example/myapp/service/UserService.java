package com.example.myapp.service;

import android.content.Context;

import com.example.myapp.model.*;
import com.example.myapp.repository.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for user-related operations.
 */
public class UserService {
    private final AccountRepositoryXml   accountRepo;
    private final RegulationRepositoryJson regulationRepo;
    private final FeedbackRepositoryXml   feedbackRepo;
    private final CommentRepositoryXml    commentRepo;

    /**
     * Construct the service, wiring in the Android Context so that
     * each XML-backed repository can load its file from assets.
     *
     * @param context any valid Android Context (Activity, Application...)
     */
    public UserService(Context context) {
        // pass the context into each singleton
        accountRepo    = AccountRepositoryXml.getInstance(context);
        regulationRepo = RegulationRepositoryJson.getInstance(context);
        feedbackRepo   = FeedbackRepositoryXml.getInstance(context);
        commentRepo    = CommentRepositoryXml.getInstance(context);
    }

    /**
     * Retrieves the profile of a user by ID.
     *
     * @param userId the ID of the user
     * @return the UserData instance, or null if not found
     */
    public UserData getUserProfile(int userId) {
        return accountRepo.getUserById(userId);
    }

    /**
     * Retrieves all available regulations.
     *
     * @return list of RegulationData
     */
    public List<RegulationData> browseRegulations() {
        return regulationRepo.getAll();
    }

    /**
     * Finds a specific regulation by its ID.
     *
     * @param regulationId the ID of the regulation
     * @return the RegulationData instance, or null if not found
     */
    public RegulationData getRegulationById(int regulationId) {
        return regulationRepo.getById(regulationId);
    }

    /**
     * Retrieves all feedback entries authored by a given user.
     *
     * @param userId the ID of the user
     * @return list of FeedbackData1
     */
    public List<FeedbackData1> getFeedbacksByUser(int userId) {
        return feedbackRepo.getAll().stream()
                .filter(f -> f.getUserID() == userId)
                .collect(Collectors.toList());
    }

    /**
     * Creates or updates a feedback entry.
     *
     * @param feedback the feedback to write
     */
    public void writeFeedback(FeedbackData1 feedback) {
        feedbackRepo.saveOrUpdate(feedback);
    }

    /**
     * Posts a comment under a specific feedback.
     *
     * @param comment the CommentData to add
     */
    public void addComment(CommentData comment) {
        commentRepo.saveOrUpdate(comment);
    }

    /**
     * Likes a feedback entry by ID (if supported).
     *
     * @param feedbackId the ID of the feedback to like
     */
    public void likeFeedback(int feedbackId) {
        FeedbackData1 fb = feedbackRepo.getById(feedbackId);
        if (fb != null) {
            // Example: toggle a flag or increment a counter (not defined in model)
            // fb.setLikedByCurrentUser(true);
            feedbackRepo.saveOrUpdate(fb);
        }
    }
}