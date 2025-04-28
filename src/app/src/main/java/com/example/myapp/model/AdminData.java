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

}
