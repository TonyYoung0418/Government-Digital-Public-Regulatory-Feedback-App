// AuthService.java
package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.model.UserLoginData;
import com.example.myapp.repository.UserRepository;

/**
 * Service responsible for authentication and session management.
 * Determines user roles based on ID ranges.
 */
public class AuthService {
    private static AuthService instance;
    private final UserRepository userRepo;

    private String currentUsername;
    private int    currentUserId;
    private boolean isAdmin;

    private AuthService(Context context) {
        this.userRepo = UserRepository.getInstance(context.getApplicationContext());
    }

    /**
     * Returns the singleton AuthService, initializing if needed.
     *
     * @param context Android context for repository initialization
     * @return AuthService singleton
     */
    public static synchronized AuthService getInstance(Context context) {
        if (instance == null) {
            instance = new AuthService(context);
        }
        return instance;
    }

    /**
     * Attempts to log in with the provided credentials.
     * Determines administrative status if user ID is between 10000 and 10009.
     *
     * @param username login name
     * @param password login password
     * @return true if authentication succeeds; false otherwise
     */
    public boolean login(String username, String password) {
        UserLoginData user = userRepo.getUser(username, password);
        if (user == null) {
            return false;
        }
        this.currentUsername = user.getUsername();
        this.currentUserId   = user.getId();
        this.isAdmin         = (currentUserId >= 10000 && currentUserId <= 10009);
        return true;
    }

    /**
     * @return true if a session is currently authenticated
     */
    public boolean isLoggedIn() {
        return currentUsername != null;
    }

    /**
     * @return true if the authenticated user is an administrator
     */
    public boolean isAdmin() {
        return isAdmin;
    }

    /**
     * @return the username of the current session, or null if not logged in
     */
    public String getCurrentUsername() {
        return currentUsername;
    }

    /**
     * @return the user ID of the current session, or 0 if not logged in
     */
    public int getCurrentUserId() {
        return currentUserId;
    }
}