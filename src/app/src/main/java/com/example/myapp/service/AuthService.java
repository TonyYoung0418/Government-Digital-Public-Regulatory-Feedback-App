package com.example.myapp.service;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.*;

import androidx.annotation.NonNull;

/**
 * Authentication service that interacts with Firestore to validate credentials.
 * Uses a callback interface to return results asynchronously.
 */
public class AuthService {
    private static AuthService instance;
    /** Reference to the Firestore "accounts" collection */
    private final CollectionReference usersCollection;

    private AuthService() {
        // Initialize the Firestore collection reference
        usersCollection = FirebaseFirestore
                .getInstance()
                .collection("accounts");
    }

    public AuthService(CollectionReference usersCollection) {
        this.usersCollection = usersCollection;
    }

    /**
     * Returns the singleton AuthService instance.
     */
    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    /**
     * Callback interface for login results.
     */
    public interface LoginCallback {
        /**
         * Called when login attempt completes.
         *
         * @param success   true if credentials matched a document
         * @param isAdmin   true if the authenticated user is in the admin ID range
         * @param userId    the matched user’s account_id
         * @param userName  the matched user’s name
         */
        void onComplete(boolean success, boolean isAdmin, int userId, String userName);
    }

    /**
     * Attempts to log in asynchronously by querying Firestore.
     * Invokes the provided callback when the query succeeds or fails.
     *
     * @param email     the user’s email or login identifier
     * @param password  the user’s password
     * @param cb        the callback to receive the result
     */
    public void login(String email,
                      String password,
                      @NonNull LoginCallback cb) {
        usersCollection
                .whereEqualTo("email", email)
                .whereEqualTo("password", password)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshots) {
                        if (!snapshots.isEmpty()) {
                            // Take the first matching document
                            DocumentSnapshot doc = snapshots.getDocuments().get(0);
                            int id = doc.getLong("account_id").intValue();
                            String name = doc.getString("name");
                            // Determine admin status by ID range
                            boolean isAdmin = (id >= 10000 && id <= 10009);
                            cb.onComplete(true, isAdmin, id, name);
                        } else {
                            // No matching credentials found
                            cb.onComplete(false, false, 0, null);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Treat any query failure as login failure
                        cb.onComplete(false, false, 0, null);
                    }
                });
    }
}
