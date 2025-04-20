package com.example.myapp.model;

public class UserLoginData extends DataItem{
    // Inheritance enables the reuse of the id field
    private String username;
    private String password;

    public UserLoginData(int id, String username, String password) {
        super(id);
        this.username = username;
        this.password = password;
    }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    @Override public String toString() {
        return "UserItem{" + "id=" + getId() +
                ", username='" + username + '\'' + '}';
    }
}
