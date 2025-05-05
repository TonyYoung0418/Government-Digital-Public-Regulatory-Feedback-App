package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myapp.factory_observer.RepositoryFactory;
import com.example.myapp.model.CommentData;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.model.RegulationData;
import com.example.myapp.model.UserData;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.repository.UserRepository;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for standard user operations.
 * Now delegates Firestore calls to UserRepository and
 * local CRUD to DaoRepository via RepositoryFactory.
 */
public class UserService {
    private static UserService instance;

    private final UserRepository    userRepo;
    private final DaoRepository<RegulationData> regulationRepo;
    private final DaoRepository<FeedbackData1>  feedbackRepo;
    private final DaoRepository<CommentData>    commentRepo;

    private UserService(Context ctx) {
        // Firestore-backed repo:
        this.userRepo       = RepositoryFactory.getUserRepository();
        // Local repos:
        this.regulationRepo = RepositoryFactory.getDaoRepository("regulations", RegulationData.class);
        this.feedbackRepo   = RepositoryFactory.getDaoRepository("feedbacks",    FeedbackData1.class);
        this.commentRepo    = RepositoryFactory.getDaoRepository("comments",     CommentData.class);
    }

    public static synchronized UserService getInstance(Context ctx) {
        if (instance == null) {
            instance = new UserService(ctx.getApplicationContext());
        }
        return instance;
    }

    /** Firestore: find a user by ID */
    public void findUserById(int userId,
                             @NonNull OnSuccessListener<UserData> onSuccess,
                             @NonNull OnFailureListener onFailure) {
        userRepo.findUserById(userId, onSuccess, onFailure);
    }

    /** Firestore: update an existing user */
    public void updateUser(UserData user,
                           @NonNull OnSuccessListener<Void> onSuccess,
                           @NonNull OnFailureListener onFailure) {
        userRepo.updateUser(user, onSuccess, onFailure);
    }

    /** Firestore: add a new user */
    public void addUser(UserData user,
                        @NonNull OnSuccessListener<Void> onSuccess,
                        @NonNull OnFailureListener onFailure) {
        userRepo.addUser(user, onSuccess, onFailure);
    }

    /** Firestore: delete a user */
    public void deleteUser(int userId,
                           @NonNull OnSuccessListener<Void> onSuccess,
                           @NonNull OnFailureListener onFailure) {
        userRepo.deleteUser(userId, onSuccess, onFailure);
    }

    /** Firestore: set privacy flag */
    public void setUserPrivacy(int userId,
                               boolean isPrivate,
                               @NonNull OnSuccessListener<Void> onSuccess,
                               @NonNull OnFailureListener onFailure) {
        userRepo.setUserPrivacy(userId, isPrivate, onSuccess, onFailure);
    }

    /**
     * Fetch a user's profile from Firestore via the UserRepository.
     */
    public void getUserProfile(int userId,
                               @NonNull OnSuccessListener<UserData> onSuccess,
                               @NonNull OnFailureListener onFailure) {
        userRepo.findUserById(userId, onSuccess, onFailure);
    }

    /** Local: list all regulations in order */
    public List<RegulationData> browseRegulations() {
        return regulationRepo.getAllInOrder();
    }

    /** Local: get a single regulation */
    public RegulationData getRegulationById(int id) {
        return regulationRepo.getById(id);
    }

    /** Local: admin adds/updates/deletes a regulation */
    public void addOrUpdateRegulation(RegulationData reg) {
        regulationRepo.add(reg);
    }

    /** Local: get feedback by user */
    public List<FeedbackData1> getFeedbacksByUser(int userId) {
        return feedbackRepo.getAllInOrder()
                .stream()
                .filter(f -> f.getUserID() == userId)
                .collect(Collectors.toList());
    }

    /**
     * Retrieve all users from Firestore.
     *
     * @param onSuccess returns the full list of users
     * @param onFailure returns an Exception on error
     */
    public void getAllUsers(@NonNull OnSuccessListener<List<UserData>> onSuccess,
                            @NonNull OnFailureListener onFailure) {
        userRepo.getAllUsers(onSuccess, onFailure);
    }




}
