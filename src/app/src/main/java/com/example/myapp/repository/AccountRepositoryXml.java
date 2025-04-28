package com.example.myapp.repository;

import android.content.Context;
import com.example.myapp.data.DataParser;
import com.example.myapp.factory_observer.DataSourceFactory;
import com.example.myapp.factory_observer.DataSourceFactory.SourceType;
import com.example.myapp.data.AccountDataParser;
import com.example.myapp.model.AccountData;
import com.example.myapp.model.UserData;

import java.util.List;

/**
 * XML-backed repository for AccountData.
 */
public class AccountRepositoryXml {
    private static AccountRepositoryXml instance;
    private final List<AccountData> cache;

    private AccountRepositoryXml(Context context, String fileName) {
        DataParser<AccountData> parser = new AccountDataParser();
        this.cache = DataSourceFactory.create(
                SourceType.FILE,
                context.getApplicationContext(),
                fileName,
                parser,
                0
        ).loadData();
    }

    public static synchronized AccountRepositoryXml getInstance(Context context) {
        if (instance == null) {
            instance = new AccountRepositoryXml(context, "accounts.xml");
        }
        return instance;
    }

    /**
     * Returns all AccountData items loaded from XML.
     */
    public List<AccountData> getAll() {
        return cache;
    }

    /**
     * Finds an AccountData by its ID.
     */
    public AccountData getById(int id) {
        for (AccountData a : cache) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    public UserData getUserById(int userId) {
        // To do
        return null;
    }
}