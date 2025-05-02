package com.example.myapp.service;

import android.util.Log;

import com.example.myapp.model.*;
import com.example.myapp.repository.DaoRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for administrator-only operations.
 * Uses DaoRepository<T> for all persistence.
 */
public class AdminService {
    private final DaoRepository<AccountData>    accountRepo;
    private final DaoRepository<RegulationData> regulationRepo;
    private final DaoRepository<FeedbackData1>  feedbackRepo;
    private final DaoRepository<CommentData>    commentRepo;

    public AdminService() {
        accountRepo    = new DaoRepository<>("accounts",    AccountData.class);
        regulationRepo = new DaoRepository<>("regulations", RegulationData.class);
        feedbackRepo   = new DaoRepository<>("feedbacks",   FeedbackData1.class);
        commentRepo    = new DaoRepository<>("comments",    CommentData.class);
    }

    /**
     * Create or update a regulation for public release.
     */
    public void releaseRegulation(RegulationData regulation) {
        regulationRepo.update(regulation);
    }

    /**
     * Deletes a regulation by its ID.
     *
     * 1) Removes it from the in‐memory AVLTree cache.
     * 2) Deletes the corresponding Firestore document.
     *
     * @param regulationId the ID of the regulation to delete
     */
    public void deleteRegulation(int regulationId) {
        RegulationData regulation = regulationRepo.getById(regulationId);
        if (regulation != null) {
            regulationRepo.delete(regulation);
        } else {
            Log.w("AdminService", "Regulation with ID " + regulationId + " not found for deletion.");
        }
    }

    /**
     * Search for users whose name contains the query.
     */
    public List<UserData> searchUsers(String nameQuery) {
        return accountRepo.getAllInOrder().stream()
                .filter(a -> a instanceof UserData)
                .map(a -> (UserData)a)
                .filter(u -> u.getName().contains(nameQuery))
                .collect(Collectors.toList());
    }

    /**
     * Retrieve a user’s profile details by ID.
     */
    public UserData getUserProfile(int userId) {
        AccountData a = accountRepo.getById(userId);
        return (a instanceof UserData) ? (UserData)a : null;
    }

    /**
     * Get a regulation by its ID.
     */
    public RegulationData getRegulationById(int regulationId) {
        return regulationRepo.getById(regulationId);
    }

    /**
     * Get a regulation by its Name.
     */
    /**
     * Retrieves a regulation by its name.
     *
     * @param name the regulation name to search for
     * @return the first RegulationData whose name matches, or null if not found
     */
    public RegulationData getRegulationByName(String name) {
        return regulationRepo.getAllInOrder().stream()
                .filter(r -> r.getRegulationName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Add a new comment under admin authority.
     */
    public void addComment(CommentData comment) {
        commentRepo.add(comment);
    }

    /**
     * List **all** feedback entries for moderation.
     */
    public List<FeedbackData1> getAllFeedbacks() {
        return feedbackRepo.getAllInOrder();
    }
}
