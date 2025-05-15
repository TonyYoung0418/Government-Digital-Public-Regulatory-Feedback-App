package com.example.myapp.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import com.example.myapp.model.RegulationData;
import com.example.myapp.util.CategoryMapper;

/**
 * Parses regulation data from JSON into RegulationData objects,
 * using a CategoryMapper to convert string categories into category IDs.
 *
 * Author: Feiran Wu u7896083
 */
public class RegulationDataParser implements JsonDataParser<RegulationData> {

    /**
     * Parses a single JSONObject into a RegulationData object.
     *
     * @param jsonObject JSON object containing regulation data
     * @return RegulationData instance, or null if parsing fails
     */
    @Override
    public RegulationData parse(JSONObject jsonObject) {
        try {
            int id = jsonObject.getInt("regulationID");
            String name = jsonObject.getString("regulationName");
            String categoryStr = jsonObject.getString("category");
            String content = jsonObject.getString("content");

            // Convert category name to its ID using CategoryMapper
            int categoryId = CategoryMapper.getCategoryId(categoryStr);

            return new RegulationData(id, name, categoryId, content);
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Parses a JSON array of regulation objects into a list of RegulationData.
     *
     * @param jsonArray array of regulation JSON objects
     * @return list of RegulationData objects
     */
    public List<RegulationData> parseArray(JSONArray jsonArray) {
        List<RegulationData> regulationList = new ArrayList<>();

        try {
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject regulationObject = jsonArray.getJSONObject(i);
                RegulationData regulation = parse(regulationObject);
                if (regulation != null) {
                    regulationList.add(regulation);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return regulationList;
    }
}