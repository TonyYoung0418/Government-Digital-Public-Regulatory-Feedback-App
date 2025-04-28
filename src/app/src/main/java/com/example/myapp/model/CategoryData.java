package com.example.myapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a category of regulations, extending the base DataItem.
 * Now stores only the IDs of associated regulations.
 */
public class CategoryData extends DataItem {
    private String categoryName;
    private String imgName;
    private String description;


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

    /** @return the name of this category */
    public String getCategoryName() {
        return categoryName;
    }

    /** @param categoryName the name to set for this category */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /** @return the image name associated with this category */
    public String getImgName() {
        return imgName;
    }

    /** @param imgName the image name to set for this category */
    public void setImgName(String imgName) {
        this.imgName = imgName;
    }

    /** @return the description of this category */
    public String getDescription() {
        return description;
    }

    /** @param description the description to set for this category */
    public void setDescription(String description) {
        this.description = description;
    }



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

