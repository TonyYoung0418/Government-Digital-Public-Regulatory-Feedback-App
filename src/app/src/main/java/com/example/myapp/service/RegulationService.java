package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myapp.LocalData;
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


    /**
     * Constructs a RegulationService by initializing the DaoRepository.
     * The collection name is fixed as "regulations" and the item type as RegulationData.
     */
    public RegulationService(Context context) {
        LocalData app = (LocalData) context.getApplicationContext();
        this.repo = app.getRepo("regulations");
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