package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.model.UserData;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Test‐only stub for UserService that completely overrides the real one.
 * All methods match the production signatures, including the callback style.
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

    /** Clear all in-memory data. */
    public static void clearAll() {
        getInstance(null).store.clear();
    }

    /** Seed your test data; call in @Before. */
    public static void setAll(List<UserData> list) {
        clearAll();
        if (list != null) getInstance(null).store.addAll(list);
    }
}
