package com.example.myapp.model;

import com.google.firebase.firestore.PropertyName;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a category in the regulation system (e.g., Health, Education).
 *
 * Author: Yixiao Zhao u8022117
 */
public class CategoryData extends DataItem {
    private String categoryName;
    private String imgName;
    private String description;

    public CategoryData() {
        super(0);
    }


    /**
     * Constructs a new CategoryData.
     *
     * @param categoryID   the unique ID of this category (passed to super)
     * @param categoryName the display name of the category
     * @param imgName      the filename or resource name of the category image
     * @param description  a textual description of the category
     */
    public CategoryData(int categoryID,
                        String categoryName,
                        String imgName,
                        String description) {
        super(categoryID);
        this.categoryName = categoryName;
        this.imgName      = imgName;
        this.description  = description;
    }


    // --- Getters & Setters ---

    @PropertyName("category_id")
    public int getId() {
        return super.getId();
    }

    @PropertyName("category_id")
    public void setId(int id) {
        super.setId(id);
    }


    /** @return the name of this category */

    @PropertyName("category_name")
    public String getCategoryName() {
        return categoryName;
    }

    /** @param categoryName the name to set for this category */
    @PropertyName("category_name")
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /** @return the image name associated with this category */
    @PropertyName("img_name")
    public String getImgName() {
        return imgName;
    }

    /** @param imgName the image name to set for this category */
    @PropertyName("img_name")
    public void setImgName(String imgName) {
        this.imgName = imgName;
    }

    /** @return the description of this category */
    @PropertyName("description")
    public String getDescription() {
        return description;
    }

    /** @param description the description to set for this category */
    @PropertyName("description")
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * ToString method
     * @return id, name and description
     */
    @Override
    public String toString() {
        return "CategoryData{" +
                "categoryID="   + getId() +
                ", categoryName='" + categoryName + '\'' +
                ", imgName='"    + imgName + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}

