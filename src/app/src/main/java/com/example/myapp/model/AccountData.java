package com.example.myapp.model;

import com.google.firebase.firestore.PropertyName;

/**
 * Represents a generic user account with login credentials.
 * Inherits from DataItem.
 *
 * Author: Yixiao Zhao u8022117
 */
public class AccountData extends DataItem {
    private String name;
    private String email;
    private String password;

    public AccountData() {
        super(0);
    }

    /**
     * Constructs a new AccountData instance.
     *
     * @param accountID the unique ID of this account (passed to super)
     * @param name      the user's full name
     * @param email     the user's email address
     * @param password  the user's password
     */
    public AccountData(int accountID, String name, String email, String password) {
        super(accountID);
        this.name     = name;
        this.email    = email;
        this.password = password;
    }

    @PropertyName("account_id")
    public int getId() {
        return super.getId();
    }
    @PropertyName("account_id")
    public void setId(int id) {
        super.setId(id);
    }

    /** @return the account holder's name */
    public String getName() {
        return name;
    }

    /** @param name the account holder's name to set */
    public void setName(String name) {
        this.name = name;
    }

    /** @return the account holder's email */
    public String getEmail() {
        return email;
    }

    /** @param email the account holder's email to set */
    public void setEmail(String email) {
        this.email = email;
    }

    /** @return the account password */
    public String getPassword() {
        return password;
    }

    /** @param password the account password to set */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Attempts to log in with the given credentials.
     *
     * @param email    the email to authenticate
     * @param password the password to authenticate
     * @return true if credentials match this account, false otherwise
     */
    public boolean login(String email, String password) {
        return this.email.equals(email) && this.password.equals(password);
    }

    /**
     * ToString method
     * @return id, name and email
     */
    @Override
    public String toString() {
        return "AccountData{" +
                "accountID=" + getId() +
                ", name='"  + name + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}

