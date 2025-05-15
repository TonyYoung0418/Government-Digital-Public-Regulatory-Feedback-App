package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import com.example.myapp.model.UserData;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Test-only stub for UserService that simulates remote user repository.
 * Stores all data in memory. Compatible with success/failure listeners.
 *
 * Author: Zhihao Li (u7985777)
 */
public class UserService {
    private static UserService INSTANCE;
    private final List<UserData> store = new ArrayList<>();

    /** Matches production's factory. */
    public static UserService getInstance(Context ctx) {
        if (INSTANCE == null) {
            INSTANCE = new UserService();
        }
        return INSTANCE;
    }

    private UserService() { /* no‐op */ }

    /**
     * Production calls: find by ID via callbacks.
     */
    public void findUserById(int id,
                             OnSuccessListener<UserData> success,
                             OnFailureListener failure) {
        for (UserData u : store) {
            if (u.getId() == id) {
                success.onSuccess(u);
                return;
            }
        }
        failure.onFailure(new Exception("not found"));
    }

    /** Also used elsewhere: list all users. */
    public void getAllUsers(OnSuccessListener<List<UserData>> success,
                            OnFailureListener failure) {
        success.onSuccess(new ArrayList<>(store));
    }

    /** And search by name/ID. */
    public void searchUsers(String query,
                            OnSuccessListener<List<UserData>> success,
                            OnFailureListener failure) {
        String q = (query == null ? "" : query).toLowerCase();
        List<UserData> out = new ArrayList<>();
        for (UserData u : store) {
            if (u.getName().toLowerCase().contains(q) ||
                    String.valueOf(u.getId()).contains(q)) {
                out.add(u);
            }
        }
        success.onSuccess(out);
    }

    // --- Test helpers ---

    /**
     * Clears all stored test users.
     */
    public static void clearAll() {
        getInstance(null).store.clear();
    }

    /**
     * Replaces all users with test data.
     *
     * @param list list of test users
     */
    public static void setAll(List<UserData> list) {
        clearAll();
        if (list != null) getInstance(null).store.addAll(list);
    }

    /**
     * This little helper just satisfies the Adapter’s call to getUserProfile(...)
     * by delegating straight to the already-working findUserById(...)
     */
    public void getUserProfile(int id,
                               com.google.android.gms.tasks.OnSuccessListener<com.example.myapp.model.UserData> success,
                               com.google.android.gms.tasks.OnFailureListener failure) {
        // simply forward to your existing in-memory store
        findUserById(id, success, failure);
    }

    /**
     * Test-only stub for the privacy toggle call in Profile_activity.
     * Matches signature: setUserPrivacy(int userId, boolean isPrivate,
     *     OnSuccessListener<Void> onSuccess, OnFailureListener onFailure)
     */
    public void setUserPrivacy(
            int userId,
            boolean isPrivate,
            com.google.android.gms.tasks.OnSuccessListener<Void> onSuccess,
            com.google.android.gms.tasks.OnFailureListener onFailure
    ) {
        // log so our logcat-based test can verify it was called
        android.util.Log.d("Profile_activity",
                "setUserPrivacy(" + userId + ", " + isPrivate + ")");
        // immediately succeed
        onSuccess.onSuccess(null);
    }
}
