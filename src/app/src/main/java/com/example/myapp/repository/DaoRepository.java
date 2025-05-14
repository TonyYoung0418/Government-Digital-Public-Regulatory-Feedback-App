package com.example.myapp.repository;

import android.util.Log;

import com.example.myapp.model.DataItem;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

import com.example.myapp.util.AVLTree;

import org.checkerframework.checker.index.qual.LengthOf;



public class DaoRepository<T extends DataItem> {
    // The Firestore collection name associated with this repository
    private final String collectionName;
    // The class type for deserializing Firestore documents into T instances
    private final Class<T> clazz;
    // In-memory AVL tree for fast, ordered access to DataItem objects
    private final AVLTree tree;
    // Firestore instance for cloud persistence
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Constructs a new repository that keeps an in-memory AVLTree
     * and synchronizes with the specified Firestore collection.
     *
     * @param collectionName The name of the Firestore collection.
     * @param clazz          The class object for T, used in deserialization.
     */
    public DaoRepository(String collectionName, Class<T> clazz) {
        this.collectionName = collectionName;
        this.clazz          = clazz;
        this.tree           = new AVLTree();  // your AVLTree works with DataItem
        initFromFirebase();
    }


    /**
     * Initializes the repository by fetching all documents from Firestore
     * and building the in-memory AVLTree.
     */
    private void initFromFirebase() {
        db.collection(collectionName)
                .get()
                .addOnSuccessListener(snapshot -> {
                    // Deserialize Firestore docs into T instances
                    List<T> allItems = snapshot.toObjects(clazz);
                    // Insert each into AVLTree
                    for (T item : allItems) {
                        tree.insert(item);
                    }
                    Log.e("DaoRepository", "Success to initialize " + collectionName);
                })
                .addOnFailureListener(e ->
                        Log.e("DaoRepository", "Failed to initialize " + collectionName, e)
                );
    }

    /**
     * Returns all items in the AVLTree in sorted (in-order) order.
     *
     * @return A List of T sorted by ID.
     */
    @SuppressWarnings("unchecked")
    public List<T> getAllInOrder() {
        return (List<T>)(List<?>) tree.inOrder();
    }

    /**
     * Adds a new item:
     * 1) Inserts into the in-memory AVLTree.
     * 2) Persists to Firestore using the item’s ID as document key.
     *
     * @param item The item to add.
     */
    public void add(T item) {
        tree.insert(item);
        db.collection(collectionName)
                .document(String.valueOf(item.getId()))
                .set(item)
                .addOnFailureListener(e ->
                        Log.e("DaoRepository", "Failed to add item to Firestore", e)
                );
    }

    /**
     * Updates an existing item:
     * 1) Removes by ID and reinserts into the AVLTree to rebalance.
     * 2) Overwrites the corresponding Firestore document with set().
     *
     * @param item The item to update.
     */
    public void update(T item) {
        // Note: AVLTree.delete takes an int ID
        tree.delete(item.getId());
        tree.insert(item);
        db.collection(collectionName)
                .document(String.valueOf(item.getId()))
                .set(item)
                .addOnFailureListener(e ->
                        Log.e("DaoRepository", "Failed to update item in Firestore", e)
                );
    }

    /**
     * Deletes an item:
     * 1) Removes it from the in-memory AVLTree by ID.
     * 2) Deletes the corresponding document in Firestore.
     *
     * @param item The item to delete.
     */
    public void delete(T item) {
        tree.delete(item.getId());
        db.collection(collectionName)
                .document(String.valueOf(item.getId()))
                .delete()
                .addOnFailureListener(e ->
                        Log.e("DaoRepository", "Failed to delete item from Firestore", e)
                );
    }
    /**
     * Retrieves a single item by its ID from the in-memory cache.
     *
     * @param id the item ID
     * @return the matching T instance, or null if not found
     */
    @SuppressWarnings("unchecked")
    public T getById(int id) {
        DataItem found = tree.search(id);
        if (found != null) {
            return (T) found;
        }
        return null;
    }
}
