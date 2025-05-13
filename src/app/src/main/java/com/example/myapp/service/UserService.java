package com.example.myapp.service;

import static android.content.ContentValues.TAG;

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

    private UserService(Context ctx) {
        // Firestore-backed repo:
        this.userRepo = RepositoryFactory.getUserRepository();
    }

    // constructor for test
    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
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


    public void addUser(UserData user) {
        DaoRepository<UserData> localRepo =
                RepositoryFactory.getDaoRepository("accounts", UserData.class);
        localRepo.add(user);

        userRepo.addUser(user,
                new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Log.d(TAG, "addUser succeeded for ID=" + user.getId());
                    }
                },
                new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "addUser failed for ID=" + user.getId(), e);
                    }
                }
        );
    }
}
