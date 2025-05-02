package com.example.myapp.service;

import android.content.Context;

import com.example.myapp.LocalData;
import com.example.myapp.model.CommentData;
import com.example.myapp.repository.DaoRepository;

import java.util.List;

/**
 * Service layer for managing comments.
 * Delegates operations to a DAO-backed repository that synchronizes
 * an in-memory AVL tree with Firestore.
 */
public class CommentService {
    // DAO-backed repository for comment data
    private final DaoRepository<CommentData> repo;

    /**
     * Constructs the service by initializing the DAO repository
     * for the "comments" collection.
     */
    public CommentService(Context context) {
        LocalData app = (LocalData) context.getApplicationContext();
        this.repo = app.getRepo("comments");
    }

    /**
     * Retrieves all comments in sorted order by ID (in-order traversal).
     *
     * @return a List of CommentData sorted by their ID.
     */
    public List<CommentData> getAllComments() {
        return repo.getAllInOrder();
    }

    /**
     * Finds a single comment by its unique ID.
     *
     * @param commentId the unique identifier of the comment.
     * @return the matching CommentData if found; otherwise null.
     */
    public CommentData getCommentById(int commentId) {
        for (CommentData c : repo.getAllInOrder()) {
            if (c.getId() == commentId) {
                return c;
            }
        }
        return null;
    }

    /**
     * Adds a new comment, updating both the in-memory tree and Firestore.
     *
     * @param comment the CommentData to add.
     */
    public void addComment(CommentData comment) {
        repo.add(comment);
    }

    /**
     * Updates an existing comment, updating both the in-memory tree and Firestore.
     *
     * @param comment the CommentData to update.
     */
    public void updateComment(CommentData comment) {
        repo.update(comment);
    }

    /**
     * Deletes a comment, removing it from both the in-memory tree and Firestore.
     *
     * @param comment the CommentData to delete.
     */
    public void deleteComment(CommentData comment) {
        repo.delete(comment);
    }
}
