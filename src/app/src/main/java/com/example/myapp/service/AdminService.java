package com.example.myapp.service;

import android.content.Context;

import com.example.myapp.model.*;
import com.example.myapp.repository.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for administrator-related operations.
 */
public class AdminService {
    private final AccountRepositoryXml   accountRepo;
    private final RegulationRepositoryJson regulationRepo;
    private final FeedbackRepositoryXml   feedbackRepo;
    private final CommentRepositoryXml    commentRepo;

    /**
     * @param context any Android Context (Activity, Fragment, Application…)
     */
    public AdminService(Context context) {
        // now each getInstance(...) call has the Context it needs
        accountRepo    = AccountRepositoryXml   .getInstance(context);
        regulationRepo = RegulationRepositoryJson.getInstance(context);
        feedbackRepo   = FeedbackRepositoryXml  .getInstance(context);
        commentRepo    = CommentRepositoryXml   .getInstance(context);
    }


    /**
     * Retrieves the profile details of a user by ID.
     *
     * @param userId the ID of the user
     * @return the UserData instance, or null if not found
     */
    public UserData getUserProfile(int userId) {
        return accountRepo.getUserById(userId);
    }

    /**
     * Finds a regulation by its ID.
     *
     * @param regulationId the ID of the regulation
     * @return the RegulationData instance, or null if not found
     */
    public RegulationData getRegulationById(int regulationId) {
        return regulationRepo.getById(regulationId);
    }

    /**
     * Adds a comment under administrative authority.
     *
     * @param comment the CommentData to add
     */
    public void addComment(CommentData comment) {
        commentRepo.saveOrUpdate(comment);
    }

    /**
     * Retrieves all feedback entries (for moderation).
     *
     * @return list of all FeedbackData1
     */
    public List<FeedbackData1> getAllFeedbacks() {
        return feedbackRepo.getAll();
    }
}