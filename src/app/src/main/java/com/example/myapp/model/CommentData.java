package com.example.myapp.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.PropertyName;

import java.time.LocalDateTime;

/**
 * Represents a comment made by a user on a feedback.
 *
 * Author: Yixiao Zhao u8022117
 */
public class CommentData extends DataItem {
    private int feedbackID;
    private String content;
    private Timestamp timestamp;

    private int userID;

    public CommentData(){
        super(0);
    }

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
                       Timestamp timestamp,
                       int userID) {
        super(commentID);
        this.feedbackID = feedbackID;
        this.content    = content;
        this.timestamp  = timestamp;
        this.userID     = userID;
    }

    // --- Getters and Setters ---

    @PropertyName("comment_id")
    public int getId() {
        return super.getId();
    }

    @PropertyName("comment_id")
    public void setId(int id) {
        super.setId(id);
    }

    /** @return the related feedback ID */
    @PropertyName("feedback_id")
    public int getFeedbackID() {
        return feedbackID;
    }

    /** @param feedbackID the feedback ID to set */
    @PropertyName("feedback_id")
    public void setFeedbackID(int feedbackID) {
        this.feedbackID = feedbackID;
    }

    /** @return the comment content */
    @PropertyName("content")
    public String getContent() {
        return content;
    }

    /** @param content the comment content to set */
    @PropertyName("content")
    public void setContent(String content) {
        this.content = content;
    }

    /** @return the timestamp when the comment was created */
    @PropertyName("timestamp")
    public Timestamp getTimestamp() {
        return timestamp;
    }

    /** @param timestamp the creation timestamp to set */
    @PropertyName("timestamp")
    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    /** @return the ID of the user who posted the comment */
    @PropertyName("user_id")
    public int getUserID() {
        return userID;
    }

    /** @param userID the user ID to set */
    @PropertyName("user_id")
    public void setUserID(int userID) {
        this.userID = userID;
    }

    /**
     * ToString method
     * @return id, feedbackID, content, timeStamp and userID
     */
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
