package com.example.myapp.model;

import java.time.LocalDateTime;

/**
 * Represents a comment data item, extending the base DataItem.
 */
public class CommentData extends DataItem {
    private int feedbackID;
    private String content;
    private LocalDateTime timestamp;
    private int userID;

    /**
     * Constructs a new CommentData instance.
     *
     * @param commentID  the unique ID of this comment (passed to super)
     * @param feedbackID the ID of the related feedback
     * @param content    the text content of the comment
     * @param timestamp  the date and time when the comment was created
     * @param userID     the ID of the user who made this comment
     */
    public CommentData(int commentID,
                       int feedbackID,
                       String content,
                       LocalDateTime timestamp,
                       int userID) {
        super(commentID);
        this.feedbackID = feedbackID;
        this.content    = content;
        this.timestamp  = timestamp;
        this.userID     = userID;
    }

    // --- Getters and Setters ---

    /** @return the related feedback ID */
    public int getFeedbackID() {
        return feedbackID;
    }

    /** @param feedbackID the feedback ID to set */
    public void setFeedbackID(int feedbackID) {
        this.feedbackID = feedbackID;
    }

    /** @return the comment content */
    public String getContent() {
        return content;
    }

    /** @param content the comment content to set */
    public void setContent(String content) {
        this.content = content;
    }

    /** @return the timestamp when the comment was created */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /** @param timestamp the creation timestamp to set */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /** @return the ID of the user who posted the comment */
    public int getUserID() {
        return userID;
    }

    /** @param userID the user ID to set */
    public void setUserID(int userID) {
        this.userID = userID;
    }


    @Override
    public String toString() {
        return "CommentData{" +
                "commentID="   + getId() +
                ", feedbackID=" + feedbackID +
                ", content='"  + content + '\'' +
                ", timestamp=" + timestamp +
                ", userID="    + userID +
                '}';
    }
}
