package com.example.myapp.data;

import org.json.JSONObject;
import com.example.myapp.model.DataItem;

/**
 * Interface for parsing a JSONObject into a specific DataItem type.
 *
 * @param <T> a type extending DataItem
 *
 * Author: Feiran Wu u7896083
 */
public interface JsonDataParser<T extends DataItem> {

    /**
     * Parses a JSONObject into an instance of type T.
     *
     * @param jsonObject the JSON object to parse
     * @return the parsed DataItem object of type T
     */
    T parse(JSONObject jsonObject);
}