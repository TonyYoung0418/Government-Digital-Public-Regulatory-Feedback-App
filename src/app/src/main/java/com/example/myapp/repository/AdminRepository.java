package com.example.myapp.repository;

import androidx.annotation.NonNull;

import com.example.myapp.model.AdminData;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Repository class for managing Admin documents in Firestore.
 * IDs must be in the range [10000, 10009].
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

    public static synchronized AdminRepository getInstance() {
        if (instance == null) {
            instance = new AdminRepository();
        }
        return instance;
    }

    // Validate that the admin ID is within the allowed range
    private void validateAdminId(int id) {
        if (id < MIN_ID || id > MAX_ID) {
            throw new IllegalArgumentException(
                    "Admin ID must be between " + MIN_ID + " and " + MAX_ID + ". Given: " + id
            );
        }
    }
}
