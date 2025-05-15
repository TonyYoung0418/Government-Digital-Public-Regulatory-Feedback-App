package com.example.myapp.factory_observer;

import android.content.Context;

import com.example.myapp.model.DataItem;
import com.example.myapp.repository.AdminRepository;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.repository.UserRepository;

/**
 * Factory for returning singleton repository instances used across the app.
 *
 * Author: Feiran Wu u7896083
 */
public final class RepositoryFactory {

    // Private constructor to prevent instantiation
    private RepositoryFactory() { }

    /**
     * Returns the singleton instance of AdminRepository.
     *
     * @return AdminRepository singleton
     */
    public static AdminRepository getAdminRepository() {
        return AdminRepository.getInstance();
    }

    /**
     * Returns the singleton instance of UserRepository.
     *
     * @param applicationContext the Android application context
     * @return UserRepository singleton
     */
    public static UserRepository getUserRepository(Context applicationContext) {
        return UserRepository.getInstance();
    }

    /**
     * Creates a DaoRepository for the given FireStore collection and data type.
     *
     * @param collectionName the name of the FireStore collection
     * @param clazz          the model class extending DataItem
     * @param <T>            type extending DataItem
     * @return a new DaoRepository instance
     */
    public static <T extends DataItem> DaoRepository<T> getDaoRepository(
            String collectionName,
            Class<T> clazz
    ) {
        return new DaoRepository<>(collectionName, clazz);
    }
}

