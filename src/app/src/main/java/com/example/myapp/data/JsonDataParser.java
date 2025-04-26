package com.example.myapp.data;

import org.json.JSONObject;
import com.example.myapp.model.DataItem;

/**
 * Parser interface to convert a JSONObject into a DataItem instance.
 * @param <T> Type of DataItem
 */
public interface JsonDataParser<T extends DataItem> {
    /**
     * Parse a JSONObject into a T object.
     * @param jsonObject JSON object representing the data
     * @return Parsed T instance
     */
    T parse(JSONObject jsonObject);
}