package com.example.myapp.model;

import java.util.List;

/**
 * Represents an administrator account with elevated permissions.
 * Extends the base AccountData.
 */
public class AdminData extends AccountData {

    /**
     * Constructs a new AdminData instance.
     *
     * @param accountID the unique ID of this admin account
     * @param name      the admin's name
     * @param email     the admin's email
     * @param password  the admin's password
     */
    public AdminData(int accountID, String name, String email, String password) {
        super(accountID, name, email, password);
    }

    /**
     * Releases a regulation for public access or review.
     */
    public void releaseRegulation() {
        // TODO: implement release logic
    }

    /**
     * Deletes the regulation with the given ID.
     *
     * @param regulationID the ID of the regulation to delete
     */
    public void deleteRegulation(int regulationID) {
        // TODO: implement delete logic
    }

    /**
     * Searches for users whose name matches the given query.
     *
     * @param userName the username to search for
     * @return a list of matching user accounts (possibly empty)
     */
    public List<UserData> searchUser(String userName) {
        // TODO: implement search logic
        return List.of();
    }

    /**
     * Checks the profile details of the user with the given ID.
     *
     * @param userID the ID of the user to inspect
     */
    public void checkUserProfile(int userID) {
        // TODO: implement profile‐inspection logic
    }

    /**
     * Searches for a regulation by its ID.
     *
     * @param regulationID the ID of the regulation to find
     */
    public void searchRegulation(int regulationID) {
        // TODO: implement regulation lookup
    }

    /**
     * Adds a comment (by comment ID) under the admin's authority.
     *
     * @param commentID the ID of the comment to post
     */
    public void comment(int commentID) {
        // TODO: implement comment logic
    }
}
