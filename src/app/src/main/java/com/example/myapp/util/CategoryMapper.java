package com.example.myapp.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for mapping between category IDs and category names.
 */
public class CategoryMapper {

    private static final Map<Integer, String> ID_TO_NAME_MAP = new HashMap<>();
    private static final Map<String, Integer> NAME_TO_ID_MAP = new HashMap<>();

    static {
        // Initialize mapping entries
        addMapping(1, "Raising kids");
        addMapping(2, "Living Arrangement");
        addMapping(3, "Ageing");
        addMapping(4, "Work");
        addMapping(5, "Education");
        addMapping(6, "Health");
    }

    private static void addMapping(int id, String name) {
        ID_TO_NAME_MAP.put(id, name);
        NAME_TO_ID_MAP.put(name, id);
    }

    /**
     * Get the category name corresponding to the given category ID.
     * @param categoryId the category ID
     * @return the category name, or "Unknown" if the ID is not mapped
     */
    public static String getCategoryName(int categoryId) {
        return ID_TO_NAME_MAP.containsKey(categoryId)
                ? ID_TO_NAME_MAP.get(categoryId)
                : "Unknown";
    }

    /**
     * Get the category ID corresponding to the given category name.
     * @param categoryName the category name
     * @return the category ID, or 0 if the name is not mapped
     */
    public static int getCategoryId(String categoryName) {
        return NAME_TO_ID_MAP.containsKey(categoryName)
                ? NAME_TO_ID_MAP.get(categoryName)
                : 0;
    }
}
