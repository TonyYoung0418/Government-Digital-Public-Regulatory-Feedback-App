package com.example.myapp.factory_observer;

import com.example.myapp.model.AdminData;
import com.example.myapp.model.UserData;
import com.example.myapp.model.DataItem;
import com.example.myapp.repository.AdminRepository;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.repository.UserRepository;

public final class RepositoryFactory {

    // Private constructor to prevent instantiation
    private RepositoryFactory() { }

    /**
     * Return the singleton AdminRepository.
     */
    public static AdminRepository getAdminRepository() {
        return AdminRepository.getInstance();
    }

    /**
     * Return the singleton UserRepository.
     */
    public static UserRepository getUserRepository() {
        return UserRepository.getInstance();
    }

    /**
     * Return a DaoRepository for any DataItem subtype.
     *
     * @param collectionName the Firestore collection
     * @param clazz          the DataItem subclass (e.g. RegulationData.class)
     * @param <T>            must extend DataItem
     */
    public static <T extends DataItem> DaoRepository<T> getDaoRepository(
            String collectionName,
            Class<T> clazz
    ) {
        return new DaoRepository<>(collectionName, clazz);
    }
}

