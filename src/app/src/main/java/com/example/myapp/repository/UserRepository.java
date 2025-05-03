package com.example.myapp.repository;

import androidx.annotation.NonNull;

import com.example.myapp.model.UserData;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Repository class for managing User documents in Firestore.
 * IDs must be in the range [10010, 19999].
 */
public class UserRepository {
    private static final int MIN_ID = 10010;
    private static final int MAX_ID = 19999;

    private static UserRepository instance;
    private final FirebaseFirestore db;
    private final CollectionReference colRef;

    // Private constructor for singleton
    private UserRepository() {
        db = FirebaseFirestore.getInstance();
        colRef = db.collection("accounts");
    }

    /**
     * Returns the singleton instance of UserRepository.
     */
    public static synchronized UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    /**
     * Validates that a user ID is within the allowed range.
     */
    private void validateUserId(int id) {
        if (id < MIN_ID || id > MAX_ID) {
            throw new IllegalArgumentException(
                    "User ID must be between " + MIN_ID + " and " + MAX_ID + ". Given: " + id
            );
        }
    }

    /**
     * Adds a new User document (or overwrites if it already exists).
     */
    public void addUser(@NonNull UserData user,
                        @NonNull OnSuccessListener<Void> onSuccess,
                        @NonNull OnFailureListener onFailure) {
        int id = user.getId();
        validateUserId(id);

        colRef.document(String.valueOf(id))
                .set(user)
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * Updates an existing User document by merging provided fields.
     * Only non-null values in the map will overwrite existing fields.
     */
    public void updateUser(@NonNull UserData user,
                           @NonNull OnSuccessListener<Void> onSuccess,
                           @NonNull OnFailureListener onFailure) {
        int id = user.getId();
        validateUserId(id);

        String docId = String.valueOf(id);
        Map<String, Object> updates = new HashMap<>();
        updates.put("name",               user.getName());
        updates.put("email",              user.getEmail());
        updates.put("password",           user.getPassword());
        updates.put("phoneNum",           user.getPhoneNum());
        updates.put("introduction",       user.getIntroduction());
        updates.put("profileIsPrivate",   user.isProfileIsPrivate());

        colRef.document(docId)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * Deletes a User document by its account ID.
     */
    public void deleteUser(int userId,
                           @NonNull OnSuccessListener<Void> onSuccess,
                           @NonNull OnFailureListener onFailure) {
        validateUserId(userId);

        colRef.document(String.valueOf(userId))
                .delete()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * Reads a single User document by its account ID.
     */
    public void getUserById(int userId,
                            @NonNull OnSuccessListener<UserData> onSuccess,
                            @NonNull OnFailureListener onFailure) {
        validateUserId(userId);
        String docId = String.valueOf(userId);

        colRef.document(docId)
                .get()
                .addOnSuccessListener((DocumentSnapshot snapshot) -> {
                    if (snapshot.exists()) {
                        // Map fields manually to UserData
                        int id                = snapshot.getLong("account_id").intValue();
                        String name           = snapshot.getString("name");
                        String email          = snapshot.getString("email");
                        String password       = snapshot.getString("password");
                        long phoneNum         = snapshot.getLong("phoneNum");
                        String introduction   = snapshot.getString("introduction");
                        Boolean isPrivateFlag = snapshot.getBoolean("profileIsPrivate");
                        boolean isPrivate     = isPrivateFlag != null && isPrivateFlag;

                        UserData user = new UserData(
                                id,
                                name,
                                email,
                                password,
                                phoneNum,
                                introduction,
                                isPrivate
                        );
                        onSuccess.onSuccess(user);
                    } else {
                        onFailure.onFailure(
                                new Exception("User with ID " + userId + " does not exist")
                        );
                    }
                })
                .addOnFailureListener(onFailure);
    }
}
