package com.example.myapp.model;

/**
 * Represents a standard user account.
 * Extends the base AccountData.
 */
public class UserData extends AccountData {
    private int phoneNum;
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
                    int phoneNum,
                    String introduction,
                    boolean profileIsPrivate) {
        super(accountID, name, email, password);
        this.phoneNum         = phoneNum;
        this.introduction     = introduction;
        this.profileIsPrivate = profileIsPrivate;
    }

    // --- Getters & Setters ---

    public int getPhoneNum() {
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

    public boolean isProfileIsPrivate() {
        return profileIsPrivate;
    }

    public void setProfileIsPrivate(boolean profileIsPrivate) {
        this.profileIsPrivate = profileIsPrivate;
    }

    /**
     * Checks the current user's own profile visibility and settings.
     */
    public void checkMyProfile() {
        // TODO: implement self‐profile inspection
    }

    /** Browses available public content or feeds. */
    public void browse() {
        // TODO: implement browse logic
    }

    /**
     * Searches for a regulation by its ID.
     *
     * @param regulationID the ID of the regulation to find
     */
    public void searchRegulation(int regulationID) {
        // TODO: implement regulation lookup
    }

    /** Retrieves this user's own feedback entries. */
    public void checkMyFeedback() {
        // TODO: implement feedback retrieval
    }

    /**
     * Posts a comment under this user's authority.
     *
     * @param commentID the ID of the comment to post
     */
    public void comment(int commentID) {
        // TODO: implement comment logic
    }

    /**
     * Checks another user's profile details.
     *
     * @param userID the ID of the user to inspect
     */
    public void checkUserProfile(int userID) {
        // TODO: implement profile inspection
    }

    /**
     * Writes a new feedback entry, optionally marking it private.
     *
     * @param isPrivate whether the feedback should be private
     */
    public void writeFeedback(boolean isPrivate) {
        // TODO: implement feedback‐writing logic
    }

    /**
     * Likes the feedback entry with the given ID.
     *
     * @param feedbackID the ID of the feedback to like
     */
    public void like(int feedbackID) {
        // TODO: implement like logic
    }
}

