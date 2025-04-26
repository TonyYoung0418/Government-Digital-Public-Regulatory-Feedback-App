package com.example.myapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a regulation, extending the base DataItem.
 */
public class RegulationData extends DataItem {
    private String regulationName;
    private int categoryID;
    private String content;
    private List<Integer> feedbackIDList = new ArrayList<>();

    /**
     * Constructs a new RegulationData.
     *
     * @param regulationID   the unique ID of this regulation (passed to super)
     * @param regulationName the name of this regulation
     * @param categoryID     the ID of the category this regulation belongs to
     * @param content        the full text of the regulation
     */
    public RegulationData(int regulationID,
                          String regulationName,
                          int categoryID,
                          String content,
                          List<Integer> feedbackIDList) {
        super(regulationID);
        this.regulationName = regulationName;
        this.categoryID     = categoryID;
        this.content        = content;
        this.feedbackIDList = feedbackIDList;
    }

    // --- Getters & Setters ---

    /** @return the regulation’s name */
    public String getRegulationName() {
        return regulationName;
    }

    /** @param regulationName the name to set */
    public void setRegulationName(String regulationName) {
        this.regulationName = regulationName;
    }

    /** @return the category ID */
    public int getCategoryID() {
        return categoryID;
    }

    /** @param categoryID the category ID to set */
    public void setCategoryID(int categoryID) {
        this.categoryID = categoryID;
    }

    /** @return the regulation’s content */
    public String getContent() {
        return content;
    }

    /** @param content the content to set */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Adds a feedback entry to this regulation’s feedback list.
     *
     * @param fb the FeedbackData to add
     */
    public void addFeedback(int fb) {
        feedbackIDList.add(fb);
    }

    /**
     * @return all feedback entries attached to this regulation
     */
    public List<Integer> getFeedbacks() {
        return feedbackIDList;
    }

    @Override
    public String toString() {
        return "RegulationData{" +
                "regulationID="   + getId() +
                ", regulationName='" + regulationName + '\'' +
                ", categoryID="   + categoryID +
                ", content='"     + content + '\'' +
                ", feedbackList=" + feedbackIDList +
                '}';
    }
}
