package com.example.myapp.util;

import android.content.Context;

import com.example.myapp.R;
import com.example.myapp.data.RegulationDataParser;
import com.example.myapp.model.RegulationData;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for parsing regulation data from the raw resources.
 */
public class RegulationParser {

    /**
     * Parse the regulations.json file from the raw resources.
     *
     * @param context    the context
     * @param resourceId the resource ID, e.g. R.raw.regulations
     * @return a list of RegulationData objects
     */
    public static List<RegulationData> parseFromRaw(Context context, int resourceId) {
        List<RegulationData> regulationList = new ArrayList<>();

        try {
            // Load JSON string from raw resources
            String jsonString = loadJSONFromRaw(context, resourceId);
            if (jsonString != null) {
                JSONObject jsonObject = new JSONObject(jsonString);
                JSONArray regulationsArray = jsonObject.getJSONArray("regulations");

                // Parse the array using RegulationDataParser
                RegulationDataParser parser = new RegulationDataParser();
                regulationList = parser.parseArray(regulationsArray);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return regulationList;
    }

    /**
     * Compatibility method that calls parseFromRaw.
     *
     * @param context  the context
     * @param fileName the file name (not used in this implementation)
     * @return a list of RegulationData objects
     */
    public static List<RegulationData> parseFromAssets(Context context, String fileName) {
        // Load from raw resources instead
        return parseFromRaw(context, R.raw.regulations);
    }

    /**
     * Load the raw JSON content as a string.
     *
     * @param context    the context
     * @param resourceId the resource ID
     * @return the JSON file content as a string, or null on error
     */
    private static String loadJSONFromRaw(Context context, int resourceId) {
        String json = null;
        try {
            InputStream is = context.getResources().openRawResource(resourceId);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            reader.close();
            json = sb.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        return json;
    }
}
