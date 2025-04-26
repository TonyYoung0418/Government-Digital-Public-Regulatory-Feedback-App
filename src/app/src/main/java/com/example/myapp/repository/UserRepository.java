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
 * Singleton repository for user login data, using XmlDataSource.
 */
public class UserRepository {
    private static final String USER_FILE = "user.xml";
    private static UserRepository instance;
    private final List<UserLoginData> users;

    private UserRepository(Context context) {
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
     * Obtain the singleton instance, initializing on first call.
     */
    public static synchronized UserRepository getInstance(Context context) {
        if (instance == null) {
            instance = new UserRepository(context);
        }
        return instance;
    }

    /**
     * Validate credentials against loaded users.
     */
    public boolean validateUser(String username, String password) {
        if (username == null || password == null) return false;
        for (UserLoginData user : users) {
            if (user.getUsername().equalsIgnoreCase(username)
                    && user.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }
}