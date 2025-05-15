package com.example.myapp.model;

import com.google.firebase.firestore.PropertyName;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a government regulation entry.
 *
 * Author: Yixiao Zhao u8022117
 */
public class RegulationData extends DataItem {
    private String regulationName;
    private int categoryID;
    private String content;

    public RegulationData() {
        super(0);
    }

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
                          String content) {
        super(regulationID);
        this.regulationName = regulationName;
        this.categoryID     = categoryID;
        this.content        = content;
    }

    // --- Getters & Setters ---

    @PropertyName("regulation_id")
    public int getId() {
        return super.getId();
    }

    @PropertyName("regulation_id")
    public void setId(int id) {
        super.setId(id);
    }


    /** @return the regulation’s name */
    @PropertyName("name")
    public String getRegulationName() {
        return regulationName;
    }

    /** @param regulationName the name to set */
    @PropertyName("name")
    public void setRegulationName(String regulationName) {
        this.regulationName = regulationName;
    }

    /** @return the category ID */
    @PropertyName("category_id")
    public int getCategoryID() {
        return categoryID;
    }

    /** @param categoryID the category ID to set */
    @PropertyName("category_id")
    public void setCategoryID(int categoryID) {
        this.categoryID = categoryID;
    }

    /** @return the regulation’s content */
    @PropertyName("content")
    public String getContent() {
        return content;
    }

    /** @param content the content to set */
    @PropertyName("content")
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * ToString method
     * @return id, regulationName, categoryID and content
     */
    @Override
    public String toString() {
        return "RegulationData{" +
                "regulationID="   + getId() +
                ", regulationName='" + regulationName + '\'' +
                ", categoryID="   + categoryID +
                ", content='"     + content + '\'' +
                '}';
    }
}
