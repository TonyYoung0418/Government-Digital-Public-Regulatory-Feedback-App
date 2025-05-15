package com.example.myapp.repository;

import android.util.Log;
import com.example.myapp.model.DataItem;
import com.example.myapp.util.AVLTree;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic repository class that manages DataItem-based FireStore collections.
 * Maintains an in-memory AVL tree for fast sorted access.
 *
 * @param <T> type of data extending DataItem
 *
 * Author: Feiran Wu u7896083
 */
public class DaoRepository<T extends DataItem> {
    private final String collectionName;
    private final Class<T> clazz;
    private final AVLTree tree;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public DaoRepository(String collectionName, Class<T> clazz) {
        this.collectionName = collectionName;
        this.clazz = clazz;
        this.tree = new AVLTree();
        initFromFirebase();
    }

    /**
     * Initializes AVL tree by loading all documents from FireStore.
     */
    private void initFromFirebase() {
        db.collection(collectionName)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<T> allItems = snapshot.toObjects(clazz);
                    for (T item : allItems) {
                        tree.insert(item);
                    }
                    Log.e("DaoRepository", "Success to initialize " + collectionName);
                })
                .addOnFailureListener(e -> Log.e("DaoRepository", "Failed to initialize " + collectionName, e));
    }

    /**
     * Returns all items in in-order (sorted) from AVL tree.
     */
    @SuppressWarnings("unchecked")
    public List<T> getAllInOrder() {
        return (List<T>) (List<?>) tree.inOrder();
    }

    /**
     * Adds a new item to both the AVL tree and FireStore.
     */
    public void add(T item) {
        tree.insert(item);
        db.collection(collectionName)
                .document(String.valueOf(item.getId()))
                .set(item)
                .addOnFailureListener(e -> Log.e("DaoRepository", "Failed to add item to Firestore", e));
    }

    /**
     * Updates an item by removing and reinserting into AVL tree, and overwriting in FireStore.
     */
    public void update(T item) {
        tree.delete(item.getId());
        tree.insert(item);
        db.collection(collectionName)
                .document(String.valueOf(item.getId()))
                .set(item)
                .addOnFailureListener(e -> Log.e("DaoRepository", "Failed to update item in Firestore", e));
    }

    /**
     * Deletes the item from AVL tree and FireStore.
     */
    public void delete(T item) {
        tree.delete(item.getId());
        db.collection(collectionName)
                .document(String.valueOf(item.getId()))
                .delete()
                .addOnFailureListener(e -> Log.e("DaoRepository", "Failed to delete item from Firestore", e));
    }

    /**
     * Searches for a specific item in the AVL tree by ID.
     */
    @SuppressWarnings("unchecked")
    public T getById(int id) {
        DataItem found = tree.search(id);
        return (T) found;
    }
}