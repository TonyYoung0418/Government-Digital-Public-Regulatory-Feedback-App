// File: RegulationRepositoryJson.java
package com.example.myapp.repository;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import com.example.myapp.data.RegulationDataParser;
import com.example.myapp.model.RegulationData;

import org.json.JSONArray;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * JSON-backed repository for RegulationData instances.
 * Loads data from a JSON file in assets (e.g. "regulations.json").
 */
public class RegulationRepositoryJson {
    private static RegulationRepositoryJson instance;
    private final List<RegulationData> cache;

    /**
     * Private constructor: reads the entire JSON array and parses it.
     *
     * @param context   Android context used to open assets
     * @param fileName  JSON filename under assets/ (e.g. "regulations.json")
     */
    private RegulationRepositoryJson(Context context, String fileName) {
        List<RegulationData> list = new ArrayList<>();
        RegulationDataParser parser = new RegulationDataParser();

        try {
            AssetManager assets = context.getApplicationContext().getAssets();
            InputStream is = assets.open(fileName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            // Parse JSON array
            JSONArray array = new JSONArray(sb.toString());
            list = parser.parseArray(array);
        } catch (Exception e) {
            Log.e("RegRepoJson", "Failed to load or parse JSON", e);
        }

        this.cache = list;
    }

    /**
     * Returns the singleton instance, initializing if needed.
     *
     * @param context Android context for asset access
     * @return RegulationRepositoryJson singleton
     */
    public static synchronized RegulationRepositoryJson getInstance(Context context) {
        if (instance == null) {
            instance = new RegulationRepositoryJson(context, "regulations.json");
        }
        return instance;
    }

    /**
     * Retrieves a regulation by its unique ID.
     *
     * @param id regulation ID to look up
     * @return RegulationData or null if not found
     */
    public RegulationData getById(int id) {
        for (RegulationData item : cache) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /**
     * Retrieves all regulations loaded from JSON.
     *
     * @return list of RegulationData
     */
    public List<RegulationData> getAll() {
        return cache;
    }
}
