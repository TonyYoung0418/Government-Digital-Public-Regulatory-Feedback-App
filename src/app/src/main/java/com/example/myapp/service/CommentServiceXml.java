package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.model.CommentData;
import com.example.myapp.repository.CommentRepositoryXml;

import java.util.List;

/**
 * Service layer for business operations on comments.
 * Delegates to XML-backed repository.
 */
public class CommentServiceXml {
    private final CommentRepositoryXml repo;

    /**
     * Constructs the service with application context for repository.
     *
     * @param context Android context used by repository
     */
    public CommentServiceXml(Context context) {
        this.repo = CommentRepositoryXml.getInstance(context);
    }

    /**
     * Retrieves all comments.
     *
     * @return list of CommentData
     */
    public List<CommentData> getAllComments() {
        return repo.getAll();
    }

    /**
     * Retrieves a comment by its ID.
     *
     * @param commentId unique identifier
     * @return CommentData or null if not found
     */
    public CommentData getCommentById(int commentId) {
        return repo.getById(commentId);
    }
}
