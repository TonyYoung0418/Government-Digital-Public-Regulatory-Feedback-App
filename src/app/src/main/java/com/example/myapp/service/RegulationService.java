package com.example.myapp.service;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myapp.model.RegulationData;
import com.example.myapp.repository.DaoRepository;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for business operations on regulations.
 * Uses an in-memory AVL tree backed by Firestore via DaoRepository.
 */
public class RegulationService {
    private static final String TAG = "RegulationService";

    // Internal DaoRepository for the "regulations" collection
    private final DaoRepository<RegulationData> repo;

    // Direct reference to Firestore collection
    private final CollectionReference regulationsCollection;

    /**
     * Constructs a RegulationService by initializing the DaoRepository.
     * The collection name is fixed as "regulations" and the item type as RegulationData.
     */
    public RegulationService() {
        this.repo = new DaoRepository<>("regulations", RegulationData.class);
        this.regulationsCollection = FirebaseFirestore.getInstance().collection("regulations");
    }

    /**
     * Callback interface definition for asynchronously fetching regulation data
     */
    public interface RegulationDataCallback {
        /**
         * Called when regulation data is ready
         *
         * @param success Whether data was successfully retrieved
         * @param regulations List of retrieved regulations
         */
        void onComplete(boolean success, List<RegulationData> regulations);
    }

    /**
     * Callback interface for a single regulation
     */
    public interface SingleRegulationCallback {
        /**
         * Called when a single regulation data is ready
         *
         * @param success Whether data was successfully retrieved
         * @param regulation The retrieved regulation object
         */
        void onComplete(boolean success, RegulationData regulation);
    }

    /**
     * Asynchronously retrieves all regulations
     *
     * @param callback Callback triggered when data is ready
     */
    public void getAllRegulationsAsync(@NonNull RegulationDataCallback callback) {
        // First attempt to retrieve from AVL tree (if already loaded)
        List<RegulationData> cachedData = repo.getAllInOrder();
        if (cachedData != null && !cachedData.isEmpty()) {
            callback.onComplete(true, cachedData);
            return;
        }

        // If no data in AVL tree, fetch directly from Firestore
        regulationsCollection.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            List<RegulationData> regulations = queryDocumentSnapshots.toObjects(RegulationData.class);
                            callback.onComplete(true, regulations);
                        } else {
                            callback.onComplete(false, new ArrayList<>());
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Failed to get regulations from Firestore", e);
                        callback.onComplete(false, new ArrayList<>());
                    }
                });
    }

    /**
     * Asynchronously retrieves a single regulation by ID
     *
     * @param regulationId The ID of the regulation
     * @param callback Callback triggered when data is ready
     */
    public void getRegulationByIdAsync(int regulationId, @NonNull SingleRegulationCallback callback) {
        // First attempt to retrieve from AVL tree (if already loaded)
        for (RegulationData r : repo.getAllInOrder()) {
            if (r.getId() == regulationId) {
                callback.onComplete(true, r);
                return;
            }
        }

        // If not found in AVL tree, fetch directly from Firestore
        regulationsCollection.whereEqualTo("id", regulationId).get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            RegulationData regulation = queryDocumentSnapshots.getDocuments().get(0).toObject(RegulationData.class);
                            callback.onComplete(true, regulation);
                        } else {
                            callback.onComplete(false, null);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Failed to get regulation with ID " + regulationId, e);
                        callback.onComplete(false, null);
                    }
                });
    }

    /**
     * Retrieves all regulations in sorted order by ID (in-order traversal of the AVL tree).
     *
     * Retained synchronous method for backward compatibility
     *
     * @return A List of RegulationData sorted by ID.
     */
    public List<RegulationData> getAllRegulations() {
        return repo.getAllInOrder();
    }

    /**
     * Finds a single RegulationData by its ID.
     *
     * Retained synchronous method for backward compatibility
     *
     * @param regulationId The ID of the regulation to look up.
     * @return The matching RegulationData if found; otherwise, null.
     */
    public RegulationData getRegulationById(int regulationId) {
        for (RegulationData r : repo.getAllInOrder()) {
            if (r.getId() == regulationId) {
                return r;
            }
        }
        return null;
    }

    /**
     * Adds a new regulation to both the in-memory AVL tree and Firestore.
     *
     * @param regulation The RegulationData to add.
     */
    public void addRegulation(RegulationData regulation) {
        repo.add(regulation);
    }

    /**
     * Updates an existing regulation in both the in-memory AVL tree and Firestore.
     *
     * @param regulation The RegulationData to update.
     */
    public void updateRegulation(RegulationData regulation) {
        repo.update(regulation);
    }

    /**
     * Deletes a regulation from both the in-memory AVL tree and Firestore.
     *
     * @param regulation The RegulationData to delete.
     */
    public void deleteRegulation(RegulationData regulation) {
        repo.delete(regulation);
    }
}