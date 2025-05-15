package com.example.myapp.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for mapping between category IDs and human-readable category names.
 * Used for display, filtering, and reverse lookup.
 *
 * Author: Yijia Wang (u7952272)
 */
public class CategoryMapper {

    private static final Map<Integer, String> ID_TO_NAME_MAP = new HashMap<>();
    private static final Map<String, Integer> NAME_TO_ID_MAP = new HashMap<>();

    static {
        addMapping(1, "Raising kids");
        addMapping(2, "Living Arrangement");
        addMapping(3, "Ageing");
        addMapping(4, "Work");
        addMapping(5, "Education");
        addMapping(6, "Health");
    }

    /** Adds both forward and reverse mapping for a category ID-name pair. */
    private static void addMapping(int id, String name) {
        ID_TO_NAME_MAP.put(id, name);
        NAME_TO_ID_MAP.put(name, id);
    }

    /**
     * Gets the name for a given category ID.
     */
    public static String getCategoryName(int categoryId) {
        return ID_TO_NAME_MAP.getOrDefault(categoryId, "Unknown");
    }

    /**
     * Gets the ID for a given category name.
     */
    public static int getCategoryId(String categoryName) {
        return NAME_TO_ID_MAP.getOrDefault(categoryName, 0);
    }
}