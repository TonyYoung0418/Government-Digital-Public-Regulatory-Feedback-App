package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myapp.factory_observer.RepositoryFactory;
import com.example.myapp.model.UserData;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.repository.UserRepository;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.List;

/**
 * Service layer for user operations.
 *
 * <p>• In production, delegates to the Firestore-backed UserRepository from RepositoryFactory.
 * • In tests, you can inject a fake UserRepository via initForTest().
 * • Call resetForTest() to clear the singleton between tests.</p>
 */
public class UserService {
    private static final String TAG = "UserService";
    private static UserService instance;

    private final UserRepository userRepo;

    // ——— Production constructor ———
    private UserService(@NonNull Context ctx) {
        // obtain the Firestore-backed repo
        this.userRepo = RepositoryFactory.getUserRepository(ctx.getApplicationContext());
    }

    // ——— Test constructor ———
    /** Allows tests to inject a fake UserRepository */
    public UserService(@NonNull UserRepository fakeRepo) {
        this.userRepo = fakeRepo;
    }

    // ——— Singleton getters ———

    /** Production entry point */
    public static synchronized UserService getInstance(@NonNull Context ctx) {
        if (instance == null) {
            instance = new UserService(ctx);
        }
        return instance;
    }

    /** Test entry point: inject a fake repository */
    public static synchronized void initForTest(@NonNull UserRepository fakeRepo) {
        instance = new UserService(fakeRepo);
    }

    /** Test cleanup: clear the singleton so next getInstance() rebuilds with real repo */
    public static synchronized void resetForTest() {
        instance = null;
    }

    // ——— Firestore-backed methods ———

    public void findUserById(int userId,
                             @NonNull OnSuccessListener<UserData> onSuccess,
                             @NonNull OnFailureListener onFailure) {
        userRepo.findUserById(userId, onSuccess, onFailure);
    }

    public void getAllUsers(@NonNull OnSuccessListener<List<UserData>> onSuccess,
                            @NonNull OnFailureListener onFailure) {
        userRepo.getAllUsers(onSuccess, onFailure);
    }

    public void updateUser(UserData user,
                           @NonNull OnSuccessListener<Void> onSuccess,
                           @NonNull OnFailureListener onFailure) {
        userRepo.updateUser(user, onSuccess, onFailure);
    }

    public void addUser(UserData user,
                        @NonNull OnSuccessListener<Void> onSuccess,
                        @NonNull OnFailureListener onFailure) {
        userRepo.addUser(user, onSuccess, onFailure);
    }

    public void deleteUser(int userId,
                           @NonNull OnSuccessListener<Void> onSuccess,
                           @NonNull OnFailureListener onFailure) {
        userRepo.deleteUser(userId, onSuccess, onFailure);
    }

    public void setUserPrivacy(int userId,
                               boolean isPrivate,
                               @NonNull OnSuccessListener<Void> onSuccess,
                               @NonNull OnFailureListener onFailure) {
        userRepo.setUserPrivacy(userId, isPrivate, onSuccess, onFailure);
    }

    public void getUserProfile(int userId,
                               @NonNull OnSuccessListener<UserData> onSuccess,
                               @NonNull OnFailureListener onFailure) {
        // alias for findUserById
        userRepo.findUserById(userId, onSuccess, onFailure);
    }

    // ——— Local-DB helper ———

    /**
     * Adds a user both locally (via DaoRepository) and remotely.
     * Useful for onboarding flows.
     */
    public void addUserLocallyAndRemotely(UserData user) {
        // first add to local SQLite/Room
        DaoRepository<UserData> localRepo =
                RepositoryFactory.getDaoRepository("accounts", UserData.class);
        localRepo.add(user);

        // then call Firestore asynchronously
        userRepo.addUser(user,
                unused -> Log.d(TAG, "addUser succeeded for ID=" + user.getId()),
                e -> Log.e(TAG, "addUser failed for ID=" + user.getId(), e)
        );
    }
}
