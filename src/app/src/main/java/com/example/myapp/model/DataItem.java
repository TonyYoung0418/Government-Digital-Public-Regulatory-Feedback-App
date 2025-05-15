package com.example.myapp.model;

/**
 * Base class for all data models with a common ID field.
 *
 * Author: Yixiao Zhao u8022117
 */
public class DataItem {
    private int id; //ID

    /**
     * constructor
     * @param id ID
     */
    public DataItem(int id) {
        this.id = id;
    }

    // Setter and Getter

    /**
     * get ID for Admin
     * @return id
     */
    public int getId() {
        return id;
    }

    /**
     * set ID for Admin
     * @param id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * toString method
     * @return ID
     */
    @Override
    public String toString() {
        return "DataItem{" +
                "id=" + id +
                '}';
    }
}
