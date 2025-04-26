package com.example.myapp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a feedback entry, extending the base DataItem.
 */
public class FeedbackData1 extends DataItem {
    private int regulationID;
    private String content;
    private boolean isPublic;
    private LocalDateTime timestamp;
    private int userID;
    private UserData user;
    private List<CommentData> comments = new ArrayList<>();

    /**
     * Constructs a new FeedbackData.
     *
     * @param feedbackID the unique ID of this feedback (passed to super)
     * @param regulationID the Regulation this feedback is about
     * @param content    the text of the feedback
     * @param isPublic   whether this feedback is publicly visible
     * @param timestamp  when the feedback was created
     * @param userID     the ID of the author
     * @param user       the UserData of the author
     */
    public FeedbackData1(int feedbackID,
                        int regulationID,
                        String content,
                        boolean isPublic,
                        LocalDateTime timestamp,
                        int userID,
                        UserData user) {
        super(feedbackID);
        this.regulationID = regulationID;
        this.content    = content;
        this.isPublic   = isPublic;
        this.timestamp  = timestamp;
        this.userID     = userID;
        this.user       = user;
    }

    // --- Getters & Setters ---

    public int getRegulation() {
        return regulationID;
    }

    public void setRegulation(int regulationID) {
        this.regulationID = regulationID;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public UserData getUser() {
        return user;
    }

    public void setUser(UserData user) {
        this.user = user;
    }

    /**
     * Adds a comment to this feedback.
     *
     * @param comment the CommentData to add
     */
    public void addComment(CommentData comment) {
        comments.add(comment);
    }

    /**
     * @return the list of comments on this feedback
     */
    public List<CommentData> getComments() {
        return comments;
    }

    @Override
    public String toString() {
        return "FeedbackData{" +
                "feedbackID=" + getId() +
                ", regulationID=" + regulationID +
                ", content='" + content + '\'' +
                ", isPublic=" + isPublic +
                ", timestamp=" + timestamp +
                ", userID=" + userID +
                ", user=" + user +
                ", comments=" + comments +
                '}';
    }
}
