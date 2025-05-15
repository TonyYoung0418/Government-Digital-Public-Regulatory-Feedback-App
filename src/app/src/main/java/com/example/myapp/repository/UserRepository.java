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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository class for managing User documents in FireStore.
 * IDs must be in the range [10010, 19999].
 *
 * Author: Feiran Wu u7896083
 */
public class UserRepository {
    private static final int MIN_ID = 10010;
    private static final int MAX_ID = 19999;

    private static UserRepository instance;
    private final FirebaseFirestore db;
    private final CollectionReference colRef;

    // Private constructor for singleton
    protected UserRepository() {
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
        updates.put("name", user.getName());
        updates.put("email", user.getEmail());
        updates.put("password", user.getPassword());
        updates.put("phone_num", user.getPhoneNum());
        updates.put("introduction", user.getIntroduction());
        updates.put("profile_is_private", user.isProfileIsPrivate());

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
     * Fetches a UserData object by its userId, with null‐safe handling for missing fields.
     *
     * @param userId    the numeric ID of the user document (10010–19999)
     * @param onSuccess called with the populated UserData when the fetch completes successfully
     * @param onFailure called with an Exception if the fetch fails or the data is invalid
     */
    public void findUserById(int userId,
                             OnSuccessListener<UserData> onSuccess,
                             OnFailureListener onFailure) {
        String docId = String.valueOf(userId);
        colRef.document(docId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    // 1. Check that the document actually exists
                    if (!snapshot.exists()) {
                        onFailure.onFailure(new Exception("User not found"));
                        return;
                    }

                    // 2. Safely retrieve the numeric account_id field (may be null)
                    Long idLong = snapshot.getLong("account_id");
                    int id;
                    if (idLong != null) {
                        // Use the stored account_id if present
                        id = idLong.intValue();
                    } else {
                        // Fallback: parse the document ID string into an int
                        try {
                            id = Integer.parseInt(snapshot.getId());
                        } catch (NumberFormatException e) {
                            onFailure.onFailure(new Exception("Invalid user ID format"));
                            return;
                        }
                    }

                    // 3. Retrieve other fields safely (they may also be null)
                    String name = snapshot.getString("name");
                    String password = snapshot.getString("password");
                    String email = snapshot.getString("email");
                    Long phoneLong = snapshot.getLong("phone_num");
                    long phone = (phoneLong != null) ? phoneLong : 0L;
                    String intro = snapshot.getString("introduction");
                    Boolean privFlag = snapshot.getBoolean("profile_is_private");
                    boolean isPrivate = (privFlag != null) ? privFlag : false;
                    // default to false if the field is missing

                    // 4. Construct the UserData object with all retrieved values
                    UserData user = new UserData(id, name, email, password, phone, intro, isPrivate);

                    // 5. Invoke the success callback with the populated UserData
                    onSuccess.onSuccess(user);
                })
                .addOnFailureListener(onFailure);
    }

    /**
     * Set the “profile_is_private” flag for the given user.
     *
     * @param userId     the ID of the user
     * @param isPrivate  true = private, false = public
     * @param onSuccess  callback invoked when the update succeeds
     * @param onFailure  callback invoked if the update fails
     */
    public void setUserPrivacy(int userId,
                               boolean isPrivate,
                               OnSuccessListener<Void> onSuccess,
                               OnFailureListener onFailure) {
        String docId = String.valueOf(userId);
        Map<String, Object> updates = new HashMap<>();
        updates.put("profile_is_private", isPrivate);

        colRef.document(docId)
                .set(updates, SetOptions.merge())  // merge so other fields stay untouched
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * Fetch all users from FireStore, mapping each field manually instead of using toObject().
     */
    public void getAllUsers(@NonNull OnSuccessListener<List<UserData>> onSuccess,
                            @NonNull OnFailureListener onFailure) {
        colRef
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<UserData> list = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        if (!doc.exists()) continue;

                        // Manually extract each field
                        Long    idLong    = doc.getLong("account_id");
                        String  name      = doc.getString("name");
                        String  email     = doc.getString("email");
                        String  password  = doc.getString("password");
                        Long    phoneLong = doc.getLong("phone_num");
                        String  intro     = doc.getString("introduction");
                        Boolean privFlag  = doc.getBoolean("profile_is_private");

                        // Convert nullables to primitives/defaults
                        int    id         = (idLong    != null) ? idLong.intValue() : 0;
                        Long phoneNum   = (phoneLong != null) ? phoneLong : 0;
                        boolean isPrivate = (privFlag  != null) ? privFlag : false;

                        // Build UserData instance
                        UserData u = new UserData(id, name, email, password, phoneNum, intro, isPrivate);

                        list.add(u);
                    }
                    onSuccess.onSuccess(list);
                })
                .addOnFailureListener(onFailure);
    }


}

