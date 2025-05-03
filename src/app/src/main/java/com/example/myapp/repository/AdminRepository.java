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

    /**
     * Update (merge) an existing Admin document.
     * Only non-null fields in the map will be written; other fields remain intact.
     */
    public void updateAdmin(@NonNull AdminData admin,
                            @NonNull OnSuccessListener<Void> onSuccess,
                            @NonNull OnFailureListener onFailure) {
        int id = admin.getId();
        validateAdminId(id);

        String docId = String.valueOf(id);
        DocumentReference docRef = colRef.document(docId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("name",     admin.getName());
        updates.put("email",    admin.getEmail());
        updates.put("password", admin.getPassword());

        docRef.set(updates, SetOptions.merge())
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * Delete an Admin document by its account ID.
     */
    public void deleteAdmin(int accountId,
                            @NonNull OnSuccessListener<Void> onSuccess,
                            @NonNull OnFailureListener onFailure) {
        validateAdminId(accountId);
        colRef.document(String.valueOf(accountId))
                .delete()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * Add a new Admin document (or overwrite if it already exists).
     */
    public void addAdmin(@NonNull AdminData admin,
                         @NonNull OnSuccessListener<Void> onSuccess,
                         @NonNull OnFailureListener onFailure) {
        int id = admin.getId();
        validateAdminId(id);

        colRef.document(String.valueOf(id))
                .set(admin)  // write the whole object
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * Read a single Admin document by its account ID.
     */
    public void getAdminById(int accountId,
                             @NonNull OnSuccessListener<AdminData> onSuccess,
                             @NonNull OnFailureListener onFailure) {
        validateAdminId(accountId);

        colRef.document(String.valueOf(accountId))
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        // Manually map fields to AdminData
                        int id       = snapshot.getLong("account_id").intValue();
                        String name  = snapshot.getString("name");
                        String email = snapshot.getString("email");
                        String pass  = snapshot.getString("password");

                        AdminData admin = new AdminData(id, name, email, pass);
                        onSuccess.onSuccess(admin);
                    } else {
                        onFailure.onFailure(
                                new Exception("Admin with ID " + accountId + " does not exist")
                        );
                    }
                })
                .addOnFailureListener(onFailure);
    }
}
