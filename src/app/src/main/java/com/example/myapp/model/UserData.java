package com.example.myapp.model;

import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.Exclude;

/**
 * Represents a regular user account in the system, with additional fields like
 * phone number, profile introduction, and privacy setting.
 * Inherits from AccountData.
 *
 * Author: Yixiao Zhao u8022117
 */
public class UserData extends AccountData {
    private long phoneNum;
    private String introduction;
    private boolean profileIsPrivate;

    // Local-only image resource ID, excluded from Firestore
    @Exclude
    private int profileImageId;

    /**
     * Constructs a new UserData instance with all properties.
     *
     * @param accountID         the user's ID
     * @param name              user name
     * @param email             email address
     * @param password          account password
     * @param phoneNum          phone number
     * @param introduction      user bio or intro
     * @param profileIsPrivate  whether the profile is private
     */
    public UserData(int accountID,
                    String name,
                    String email,
                    String password,
                    long phoneNum,
                    String introduction,
                    boolean profileIsPrivate) {
        super(accountID, name, email, password);
        this.phoneNum = phoneNum;
        this.introduction = introduction;
        this.profileIsPrivate = profileIsPrivate;
    }

    // --- Getters & Setters ---

    /**
     * Gets the user ID.
     *
     * @return account ID
     */
    @PropertyName("account_id")
    public int getId() {
        return super.getId();
    }

    /**
     * Sets the user ID.
     *
     * @param id account ID
     */
    @PropertyName("account_id")
    public void setId(int id) {
        super.setId(id);
    }

    /**
     * Returns the user name.
     *
     * @return user's name
     */
    @Override
    public String getName() {
        return super.getName();
    }

    /**
     * Gets the user's phone number.
     *
     * @return phone number
     */
    public long getPhoneNum() {
        return phoneNum;
    }

    /**
     * Sets the user's phone number.
     *
     * @param phoneNum new phone number
     */
    public void setPhoneNum(long phoneNum) {
        this.phoneNum = phoneNum;
    }

    /**
     * Gets the user's introduction or bio.
     *
     * @return introduction string
     */
    public String getIntroduction() {
        return introduction;
    }

    /**
     * Sets the user's introduction or bio.
     *
     * @param introduction intro text
     */
    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    /**
     * Checks if the user's profile is private.
     *
     * @return true if private, false otherwise
     */
    @PropertyName("profile_is_private")
    public boolean isProfileIsPrivate() {
        return profileIsPrivate;
    }

    /**
     * Sets whether the user's profile is private.
     *
     * @param profileIsPrivate true for private profile
     */
    public void setProfileIsPrivate(boolean profileIsPrivate) {
        this.profileIsPrivate = profileIsPrivate;
    }

    /**
     * Gets the local profile image resource ID.
     * Not stored in Firestore.
     *
     * @return image resource ID
     */
    @Exclude
    public int getProfileImageId() {
        return profileImageId;
    }

    /**
     * Sets the local profile image resource ID.
     * Not stored in Firestore.
     *
     * @param profileImageId image resource ID
     */
    @Exclude
    public void setProfileImageId(int profileImageId) {
        this.profileImageId = profileImageId;
    }
}