package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.model.UserData;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Test-only stub for UserService that simulates remote user repository.
 * Stores all data in memory. Compatible with success/failure listeners.
 *
 * Author:
 */
public class FakeUserService {
    private static FakeUserService INSTANCE;
    private final List<UserData> store = new ArrayList<>();

    /** Matches production's factory. */
    public static FakeUserService getInstance(Context ctx) {
        if (INSTANCE == null) {
            INSTANCE = new FakeUserService();
        }
        return INSTANCE;
    }

    private FakeUserService() { /* no‐op */ }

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
        // optionally: failure.onFailure(new Exception("not found"));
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
}
