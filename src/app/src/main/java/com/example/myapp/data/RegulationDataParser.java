package com.example.myapp.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import com.example.myapp.model.RegulationData;
import com.example.myapp.util.CategoryMapper;

/**
 * Parser for Regulation data in JSON format.
 */
public class RegulationDataParser implements JsonDataParser<RegulationData> {

    /**
     * Parse a single JSONObject into a RegulationData object.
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

            // Create an empty list to hold feedback IDs
            List<Integer> feedbackList = new ArrayList<>();

            // If there is feedback data in JSON, parse it
            if (jsonObject.has("feedbacks")) {
                JSONArray feedbackArray = jsonObject.getJSONArray("feedbacks");
                for (int i = 0; i < feedbackArray.length(); i++) {
                    feedbackList.add(feedbackArray.getInt(i));
                }
            }

            return new RegulationData(id, name, categoryId, content, feedbackList);
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Parse a JSONArray containing multiple regulation objects.
     * @param jsonArray JSON array of regulation objects
     * @return List of RegulationData instances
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
