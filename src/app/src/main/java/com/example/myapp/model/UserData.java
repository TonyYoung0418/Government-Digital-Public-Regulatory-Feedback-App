package com.example.myapp.model;

import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.Exclude;

public class UserData extends AccountData {
    private long phoneNum;
    private String introduction;
    private boolean profileIsPrivate;

    // --- Excluded local-only field ---
    @Exclude
    private int profileImageId;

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

    @PropertyName("account_id")
    public int getId() {
        return super.getId();
    }

    @PropertyName("account_id")
    public void setId(int id) {
        super.setId(id);
    }

    @Override
    public String getName() {
        return super.getName();
    }

    public long getPhoneNum() {
        return phoneNum;
    }

    public void setPhoneNum(long phoneNum) {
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

    @Exclude
    public int getProfileImageId() {
        return profileImageId;
    }

    @Exclude
    public void setProfileImageId(int profileImageId) {
        this.profileImageId = profileImageId;
    }
}
