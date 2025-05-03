package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import com.example.myapp.LocalData;
import com.example.myapp.model.AdminData;
import com.example.myapp.model.AccountData;
import com.example.myapp.model.CommentData;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.model.RegulationData;
import com.example.myapp.model.UserData;
import com.example.myapp.repository.DaoRepository;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import androidx.annotation.NonNull;

/**
 * Service layer for administrator-only operations.
 * Includes lookup and update for AdminData using Firestore.
 * Other data (regulations, feedbacks, comments) remain local via DaoRepository.
 */
public class AdminService {
    private static final int MIN_ADMIN_ID = 10000;
    private static final int MAX_ADMIN_ID = 10009;

    private static AdminService instance;
    private final CollectionReference colRef;
    private final DaoRepository<RegulationData> regulationRepo;
    private final DaoRepository<FeedbackData1> feedbackRepo;
    private final DaoRepository<CommentData> commentRepo;
    private final DaoRepository<AccountData> accountRepo;

    private AdminService(Context context) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        colRef = db.collection("accounts");
        LocalData app = (LocalData) context.getApplicationContext();
        feedbackRepo = app.getRepo("feedbacks");
        regulationRepo = app.getRepo("regulations");
        commentRepo = app.getRepo("comments");
        accountRepo = app.getRepo("accounts");
    }

    /**
     * Initialize or retrieve singleton instance. Requires Context for first call.
     */
    public static synchronized AdminService getInstance(Context context) {
        if (instance == null) {
            instance = new AdminService(context);
        }
        return instance;
    }

    /**
     * Validate that admin ID is within allowed range.
     */
    private void validateAdminId(int id) {
        if (id < MIN_ADMIN_ID || id > MAX_ADMIN_ID) {
            throw new IllegalArgumentException(
                    "Admin ID must be between " + MIN_ADMIN_ID + " and " + MAX_ADMIN_ID + ". Given: " + id
            );
        }
    }

    /**
     * Lookup an Admin by ID via Firestore.
     * @param adminId    the admin account ID
     * @param onSuccess  returns AdminData on success
     * @param onFailure  returns Exception on failure
     */
    public void findAdminById(int adminId,
                              @NonNull OnSuccessListener<AdminData> onSuccess,
                              @NonNull OnFailureListener onFailure) {
        validateAdminId(adminId);
        String docId = String.valueOf(adminId);
        colRef.document(docId)
                .get()
                .addOnSuccessListener((DocumentSnapshot snapshot) -> {
                    if (snapshot.exists()) {
                        int id = snapshot.getLong("account_id").intValue();
                        String name = snapshot.getString("name");
                        String email = snapshot.getString("email");
                        String password = snapshot.getString("password");

                        AdminData admin = new AdminData(id, name, email, password);
                        onSuccess.onSuccess(admin);
                    } else {
                        onFailure.onFailure(
                                new Exception("Admin with ID " + docId + " not found")
                        );
                    }
                })
                .addOnFailureListener(onFailure);
    }

    /**
     * Update fields of an existing Admin document via Firestore.
     * Only non-null fields in AdminData will be updated.
     * @param admin      AdminData containing updated values
     * @param onSuccess  Void callback on success
     * @param onFailure  Exception callback on failure
     */
    public void updateAdmin(@NonNull AdminData admin,
                            @NonNull OnSuccessListener<Void> onSuccess,
                            @NonNull OnFailureListener onFailure) {
        int id = admin.getId();
        validateAdminId(id);
        String docId = String.valueOf(id);
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", admin.getName());
        updates.put("email", admin.getEmail());
        updates.put("password", admin.getPassword());

        colRef.document(docId)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * Create or update a regulation for public release (local only).
     */
    public void releaseRegulation(RegulationData regulation) {
        regulationRepo.update(regulation);
    }

    /**
     * Deletes a regulation by its ID (local only).
     * Removes from memory cache and local datastore.
     */
    public void deleteRegulation(int regulationId) {
        RegulationData regulation = regulationRepo.getById(regulationId);
        if (regulation != null) {
            regulationRepo.delete(regulation);
        } else {
            Log.w("AdminService", "Regulation with ID " + regulationId + " not found for deletion.");
        }
    }

    /**
     * Search for users whose name contains the query (local only).
     */
    public List<UserData> searchUsers(String nameQuery) {
        return accountRepo.getAllInOrder().stream()
                .filter(a -> a instanceof UserData)
                .map(a -> (UserData) a)
                .filter(u -> u.getName().contains(nameQuery))
                .collect(Collectors.toList());
    }

    /**
     * Retrieve a user’s profile details by ID (local only).
     */
    public UserData getUserProfile(int userId) {
        AccountData a = accountRepo.getById(userId);
        return (a instanceof UserData) ? (UserData) a : null;
    }

    /**
     * Add a new comment under admin authority (local only).
     */
    public void addComment(CommentData comment) {
        commentRepo.add(comment);
    }

    /**
     * List all feedback entries for moderation (local only).
     */
    public List<FeedbackData1> getAllFeedbacks() {
        return feedbackRepo.getAllInOrder();
    }
}
