// UserRepository.java
package com.example.myapp.repository;

import android.content.Context;
import android.util.Log;

import com.example.myapp.data.DataParser;
import com.example.myapp.data.DataSource;
import com.example.myapp.factory_observer.DataSourceFactory;
import com.example.myapp.data.UserLoginDataParser;
import com.example.myapp.model.UserLoginData;

import java.util.List;

/**
 * Repository for user login data, backed by an XML data source.
 * Provides credential validation and retrieval of user details.
 */
public class UserRepositoryXml {
    private static final String USER_FILE = "user.xml";
    private static UserRepositoryXml instance;
    private final List<UserLoginData> users;

    private UserRepositoryXml(Context context) {
        DataParser<UserLoginData> parser = new UserLoginDataParser();
        DataSource<UserLoginData> source = DataSourceFactory.create(
                DataSourceFactory.SourceType.FILE,
                context.getApplicationContext(),
                USER_FILE,
                parser,
                0
        );
        users = source.loadData();
        Log.d("UserRepository", "Loaded " + users.size() + " users.");
    }

    /**
     * Returns the singleton instance, initializing on first access.
     *
     * @param context Android context for asset access
     * @return UserRepository singleton
     */
    public static synchronized UserRepositoryXml getInstance(Context context) {
        if (instance == null) {
            instance = new UserRepositoryXml(context);
        }
        return instance;
    }

    /**
     * Validates the given credentials.
     *
     * @param username login name to validate
     * @param password password to validate
     * @return true if a matching user exists; false otherwise
     */
    public boolean validateUser(String username, String password) {
        return getUser(username, password) != null;
    }

    /**
     * Retrieves the UserLoginData matching the given credentials.
     *
     * @param username login name to search for
     * @param password password to match
     * @return UserLoginData if found; null otherwise
     */
    public UserLoginData getUser(String username, String password) {
        if (username == null || password == null) return null;
        for (UserLoginData user : users) {
            if (user.getUsername().equalsIgnoreCase(username)
                    && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }
}