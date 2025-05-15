package com.example.myapp.service;

import android.content.Context;
import androidx.annotation.NonNull;
import com.example.myapp.factory_observer.RepositoryFactory;
import com.example.myapp.model.UserData;
import com.example.myapp.repository.UserRepository;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import java.util.List;

/**
 * Service layer for user account management.
 * Wraps FireStore-based UserRepository with production/test constructors.
 *
 * Author: Yixiao Zhao u8022117
 */
public class UserService {
    private static UserService instance;
    private final UserRepository userRepo;

    private UserService(@NonNull Context ctx) {
        this.userRepo = RepositoryFactory.getUserRepository(ctx.getApplicationContext());
    }

    public UserService(@NonNull UserRepository fakeRepo) {
        this.userRepo = fakeRepo;
    }

    public static synchronized UserService getInstance(@NonNull Context ctx) {
        if (instance == null) instance = new UserService(ctx);
        return instance;
    }

    public static synchronized void initForTest(@NonNull UserRepository fakeRepo) {
        instance = new UserService(fakeRepo);
    }

    public static synchronized void resetForTest() {
        instance = null;
    }

    public void findUserById(int userId, @NonNull OnSuccessListener<UserData> onSuccess,
                             @NonNull OnFailureListener onFailure) {
        userRepo.findUserById(userId, onSuccess, onFailure);
    }

    public void getAllUsers(@NonNull OnSuccessListener<List<UserData>> onSuccess,
                            @NonNull OnFailureListener onFailure) {
        userRepo.getAllUsers(onSuccess, onFailure);
    }

    public void updateUser(UserData user, @NonNull OnSuccessListener<Void> onSuccess,
                           @NonNull OnFailureListener onFailure) {
        userRepo.updateUser(user, onSuccess, onFailure);
    }

    public void addUser(UserData user, @NonNull OnSuccessListener<Void> onSuccess,
                        @NonNull OnFailureListener onFailure) {
        userRepo.addUser(user, onSuccess, onFailure);
    }

    public void deleteUser(int userId, @NonNull OnSuccessListener<Void> onSuccess,
                           @NonNull OnFailureListener onFailure) {
        userRepo.deleteUser(userId, onSuccess, onFailure);
    }

    public void setUserPrivacy(int userId, boolean isPrivate,
                               @NonNull OnSuccessListener<Void> onSuccess,
                               @NonNull OnFailureListener onFailure) {
        userRepo.setUserPrivacy(userId, isPrivate, onSuccess, onFailure);
    }

    public void getUserProfile(int userId, @NonNull OnSuccessListener<UserData> onSuccess,
                               @NonNull OnFailureListener onFailure) {
        userRepo.findUserById(userId, onSuccess, onFailure);
    }
}