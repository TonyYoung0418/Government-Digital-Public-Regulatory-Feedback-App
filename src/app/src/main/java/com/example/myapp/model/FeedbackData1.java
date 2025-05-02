package com.example.myapp.model;

import com.google.firebase.firestore.PropertyName;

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
     */
    public FeedbackData1(int feedbackID,
                        int regulationID,
                        String content,
                        boolean isPublic,
                        LocalDateTime timestamp,
                        int userID) {
        super(feedbackID);
        this.regulationID = regulationID;
        this.content    = content;
        this.isPublic   = isPublic;
        this.timestamp  = timestamp;
        this.userID     = userID;
    }

    // --- Getters & Setters ---

    @PropertyName("feedback_id")
    public int getId() {
        return super.getId();
    }

    @PropertyName("feedback_id")
    public void setId(int id) {
        super.setId(id);
    }

    @PropertyName("regulation_id")
    public int getRegulation() {
        return regulationID;
    }

    @PropertyName("regulation_id")
    public void setRegulation(int regulationID) {
        this.regulationID = regulationID;
    }

    @PropertyName("content")
    public String getContent() {
        return content;
    }

    @PropertyName("content")
    public void setContent(String content) {
        this.content = content;
    }

    @PropertyName("is_public")
    public boolean isPublic() {
        return isPublic;
    }


    @PropertyName("is_public")
    public void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    @PropertyName("timestamp")
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @PropertyName("timestamp")
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @PropertyName("user_id")
    public int getUserID() {
        return userID;
    }

    @PropertyName("user_id")
    public void setUserID(int userID) {
        this.userID = userID;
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
                '}';
    }
}
