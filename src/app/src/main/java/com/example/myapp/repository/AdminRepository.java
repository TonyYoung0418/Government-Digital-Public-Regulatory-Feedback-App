package com.example.myapp.repository;

import com.example.myapp.model.AdminData;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Repository class for managing Admin accounts in FireStore.
 * Valid admin IDs must be within the range [10000, 10009].
 *
 * Author: Feiran Wu u7896083
 */
public class AdminRepository {
    private static final int MIN_ID = 10000;
    private static final int MAX_ID = 10009;

    private static AdminRepository instance;
    private final FirebaseFirestore db;
    private final CollectionReference colRef;

    private AdminRepository() {
        db = FirebaseFirestore.getInstance();
        colRef = db.collection("accounts");
    }

    /**
     * Returns a singleton instance of AdminRepository.
     */
    public static synchronized AdminRepository getInstance() {
        if (instance == null) {
            instance = new AdminRepository();
        }
        return instance;
    }

    /**
     * Validates that the admin ID is within the allowed range.
     *
     * @param id the admin ID to check
     */
    private void validateAdminId(int id) {
        if (id < MIN_ID || id > MAX_ID) {
            throw new IllegalArgumentException("Admin ID must be between " + MIN_ID + " and " + MAX_ID + ". Given: " + id);
        }
    }
}