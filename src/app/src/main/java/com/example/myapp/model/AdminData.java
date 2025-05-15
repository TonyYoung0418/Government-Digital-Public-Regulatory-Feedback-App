package com.example.myapp.model;

import java.util.List;

/**
 * Represents an admin user with elevated privileges.
 * Inherits from AccountData.
 *
 * Author: Yixiao Zhao u8022117
 */
public class AdminData extends AccountData {

    /**
     * Constructs a new AdminData instance.
     *
     * @param accountID the ID of the admin
     * @param name      the name of the admin
     * @param email     admin email
     * @param password  admin password
     */
    public AdminData(int accountID, String name, String email, String password) {
        super(accountID, name, email, password);
    }

}
