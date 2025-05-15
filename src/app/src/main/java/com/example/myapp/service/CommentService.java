package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.LocalData;
import com.example.myapp.model.CommentData;
import com.example.myapp.repository.DaoRepository;
import java.util.List;

/**
 * Service layer for managing CommentData.
 * Delegates to a DaoRepository backed by AVL tree and Firestore.
 *
 * Author: Chengxu Yang u7954427
 */
public class CommentService {
    private final DaoRepository<CommentData> repo;

    public CommentService(Context context) {
        LocalData app = (LocalData) context.getApplicationContext();
        this.repo = app.getRepo("comments");
    }

    /**
     * Gets all comments in sorted order.
     */
    public List<CommentData> getAllComments() {
        return repo.getAllInOrder();
    }

    /**
     * Gets a specific comment by ID.
     */
    public CommentData getCommentById(int commentId) {
        for (CommentData c : repo.getAllInOrder()) {
            if (c.getId() == commentId) return c;
        }
        return null;
    }

    /**
     * Adds a comment to Firestore and AVL tree.
     */
    public void addComment(CommentData comment) {
        repo.add(comment);
    }
}