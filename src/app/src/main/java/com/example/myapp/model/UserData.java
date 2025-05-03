package com.example.myapp.model;

import com.google.firebase.firestore.PropertyName;

/**
 * Represents a standard user account.
 * Extends the base AccountData.
 */
public class UserData extends AccountData {
    private long phoneNum;
    private String introduction;
    private boolean profileIsPrivate;

    /**
     * Constructs a new UserData instance.
     *
     * @param accountID        the unique ID of this user account
     * @param name             the user's name
     * @param email            the user's email
     * @param password         the user's password
     * @param phoneNum         the user's phone number
     * @param introduction     a brief self‐introduction text
     * @param profileIsPrivate whether the profile is private
     */
    public UserData(int accountID,
                    String name,
                    String email,
                    String password,
                    long phoneNum,
                    String introduction,
                    boolean profileIsPrivate) {
        super(accountID, name, email, password);
        this.phoneNum         = phoneNum;
        this.introduction     = introduction;
        this.profileIsPrivate = profileIsPrivate;
    }

    // --- Getters & Setters ---


    @PropertyName("account_id")
    public int getId() {
        return super.getId();
    }

    @PropertyName("account_id")
    public void setId(int id) {
        super.setId(id);
    }

    public long getPhoneNum() {
        return phoneNum;
    }

    public void setPhoneNum(int phoneNum) {
        this.phoneNum = phoneNum;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    @PropertyName("profile_is_private")
    public boolean isProfileIsPrivate() {
        return profileIsPrivate;
    }

    public void setProfileIsPrivate(boolean profileIsPrivate) {
        this.profileIsPrivate = profileIsPrivate;
    }

}

