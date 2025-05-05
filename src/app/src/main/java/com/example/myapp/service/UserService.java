package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myapp.LocalData;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer for standard user operations.
 * Includes lookup and update for UserData using Firestore.
 * Other data (regulations, feedbacks, comments) remain local via DaoRepository.
 * User IDs must be in the range [10010, 19999].
 */
public class UserService {
    private static final int MIN_USER_ID = 10010;
    private static final int MAX_USER_ID = 19999;

    private static UserService instance;
    private final CollectionReference colRef;

    private final DaoRepository<RegulationData> regulationRepo;
    private final DaoRepository<FeedbackData1>  feedbackRepo;
    private final DaoRepository<CommentData>    commentRepo;

    // Private constructor: initialize Firestore and local repositories
    private UserService(Context context) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        colRef = db.collection("accounts");
        LocalData app = (LocalData) context.getApplicationContext();
        regulationRepo = app.getRepo("regulations");
        feedbackRepo   = app.getRepo("feedbacks");
        commentRepo    = app.getRepo("comments");
    }

    /**
     * Get singleton instance, requires Context on first call.
     */
    public static synchronized UserService getInstance(Context context) {
        if (instance == null) {
            instance = new UserService(context);
        }
        return instance;
    }

    /**
     * Ensure user ID is within valid range.
     */
    private void validateUserId(int id) {
        if (id < MIN_USER_ID || id > MAX_USER_ID) {
            throw new IllegalArgumentException(
                    "User ID must be between " + MIN_USER_ID + " and " + MAX_USER_ID + ". Given: " + id
            );
        }
    }

    /**
     * Lookup a User by ID via Firestore.
     * @param userId    the user account ID
     * @param onSuccess returns UserData on success
     * @param onFailure returns Exception on failure
     */
    public void findUserById(int userId,
                             @NonNull OnSuccessListener<UserData> onSuccess,
                             @NonNull OnFailureListener onFailure) {
        validateUserId(userId);
        String docId = String.valueOf(userId);
        colRef.document(docId)
                .get()
                .addOnSuccessListener((DocumentSnapshot snapshot) -> {
                    if (snapshot.exists()) {
                        int id            = snapshot.getLong("account_id").intValue();
                        String name       = snapshot.getString("name");
                        String email      = snapshot.getString("email");
                        String password   = snapshot.getString("password");
                        long phoneNum     = snapshot.getLong("phone_num");
                        String intro      = snapshot.getString("introduction");
                        boolean isPrivate = Boolean.TRUE.equals(snapshot.getBoolean("profile_is-private"));

                        UserData user = new UserData(
                                id, name, email, password,
                                phoneNum, intro, isPrivate
                        );
                        onSuccess.onSuccess(user);
                    } else {
                        onFailure.onFailure(
                                new Exception("User with ID " + userId + " not found")
                        );
                    }
                })
                .addOnFailureListener(onFailure);
    }

    /**
     * Update fields of an existing User document via Firestore.
     * Only non-null fields in UserData will be updated.
     * @param user      UserData containing updated values
     * @param onSuccess Void callback on success
     * @param onFailure Exception callback on failure
     */
    public void updateUser(@NonNull UserData user,
                           @NonNull OnSuccessListener<Void> onSuccess,
                           @NonNull OnFailureListener onFailure) {
        int id = user.getId();
        validateUserId(id);
        String docId = String.valueOf(id);
        Map<String, Object> updates = new HashMap<>();
        updates.put("name",             user.getName());
        updates.put("email",            user.getEmail());
        updates.put("password",         user.getPassword());
        updates.put("phone_num",         user.getPhoneNum());
        updates.put("introduction",     user.getIntroduction());
        updates.put("profile_is_private", user.isProfileIsPrivate());

        colRef.document(docId)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * Fetch a User profile directly from Firestore by ID.
     *
     * @param userId     the user account ID
     * @param onSuccess  returns the loaded UserData
     * @param onFailure  returns an Exception on error
     */
    public void getUserProfile(int userId,
                               @NonNull OnSuccessListener<UserData> onSuccess,
                               @NonNull OnFailureListener onFailure) {
        // 1. 校验 ID 范围
        validateUserId(userId);
        String docId = String.valueOf(userId);

        // 2. 直接向 Firestore 发起读取请求
        colRef.document(docId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.exists()) {
                        onFailure.onFailure(
                                new Exception("User with ID " + userId + " not found"));
                        return;
                    }
                    // 3. 从快照中提取字段并构造 UserData
                    int   id       = snapshot.getLong("account_id").intValue();
                    String name    = snapshot.getString("name");
                    String email   = snapshot.getString("email");
                    String pwd     = snapshot.getString("password");
                    long   phone   = snapshot.getLong("phone_num");
                    String intro   = snapshot.getString("introduction");
                    boolean isPriv = Boolean.TRUE.equals(
                            snapshot.getBoolean("profile_is_private"));

                    UserData user = new UserData(
                            id, name, email, pwd, phone, intro, isPriv
                    );
                    // 4. 成功回调
                    onSuccess.onSuccess(user);
                })
                .addOnFailureListener(onFailure);
    }

    /**
     * Browse all public regulations (local only).
     */
    public List<RegulationData> browseRegulations() {
        return regulationRepo.getAllInOrder();
    }

    /**
     * Fetch a specific regulation by ID (local only).
     */
    public RegulationData getRegulationById(int regulationId) {
        return regulationRepo.getById(regulationId);
    }

    /**
     * List all feedback authored by the given user (local only).
     */
    public List<FeedbackData1> getFeedbacksByUser(int userId) {
        return feedbackRepo.getAllInOrder().stream()
                .filter(f -> f.getUserID() == userId)
                .collect(Collectors.toList());
    }

    /**
     * Post new feedback (local only).
     */
    public void writeFeedback(FeedbackData1 feedback) {
        feedbackRepo.add(feedback);
    }

    /**
     * Add a comment to an existing feedback (local only).
     */
    public void addComment(CommentData comment) {
        commentRepo.add(comment);
    }

    /**
     * Toggle the user’s “private profile” flag in Firestore.
     *
     * @param userId     the user’s account ID (must be 10010–19999)
     * @param isPrivate  new privacy setting
     * @param onSuccess  called when Firestore merge completes
     * @param onFailure  called if something goes wrong
     */
    public void setUserPrivacy(int userId,
                               boolean isPrivate,
                               @NonNull OnSuccessListener<Void> onSuccess,
                               @NonNull OnFailureListener onFailure) {
        validateUserId(userId);

        // Prepare a one-field update map
        Map<String, Object> updates = new HashMap<>();
        updates.put("profile_is_private", isPrivate);

        // Apply merge update
        colRef.document(String.valueOf(userId))
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    /**
     * A method to fetch all the users
     * @param onSuccess
     * @param onFailure
     */
    public void getAllUsers(@NonNull OnSuccessListener<List<UserData>> onSuccess,
                            @NonNull OnFailureListener onFailure) {
        colRef.get()
                .addOnSuccessListener(querySnapshot -> {
                    List<UserData> users = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        try {
                            int id = doc.getLong("account_id").intValue();
                            String name = doc.getString("name");
                            String email = doc.getString("email");
                            long phone = doc.getLong("phone_num");
                            String intro = doc.getString("introduction");
                            boolean isPrivate = Boolean.TRUE.equals(doc.getBoolean("profile_is_private"));

                            users.add(new UserData(id, name, email, "", phone, intro, isPrivate));
                        } catch (Exception e) {
                            Log.e("UserService", "Invalid user document: " + doc.getId(), e);
                        }
                    }
                    onSuccess.onSuccess(users);
                })
                .addOnFailureListener(onFailure);
    }

}
