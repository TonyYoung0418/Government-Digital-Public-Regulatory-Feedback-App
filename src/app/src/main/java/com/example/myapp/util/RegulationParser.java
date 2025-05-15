package com.example.myapp.util;

import android.content.Context;
import com.example.myapp.R;
import com.example.myapp.data.RegulationDataParser;
import com.example.myapp.model.RegulationData;
import org.json.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for parsing regulation data from a raw JSON resource file (e.g., regulations.json).
 *
 * Author: Yijia Wang (u7952272)
 */
public class RegulationParser {

    /**
     * Parses regulations from the raw resource.
     *
     * @param context application context
     * @param resourceId resource ID (e.g. R.raw.regulations)
     * @return list of RegulationData
     */
    public static List<RegulationData> parseFromRaw(Context context, int resourceId) {
        List<RegulationData> regulationList = new ArrayList<>();
        try {
            String jsonString = loadJSONFromRaw(context, resourceId);
            if (jsonString != null) {
                JSONObject jsonObject = new JSONObject(jsonString);
                JSONArray array = jsonObject.getJSONArray("regulations");
                regulationList = new RegulationDataParser().parseArray(array);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return regulationList;
    }

    /**
     * Convenience wrapper for parseFromRaw; ignores filename and defaults to regulations.
     */
    public static List<RegulationData> parseFromAssets(Context context, String fileName) {
        return parseFromRaw(context, R.raw.regulations);
    }

    /**
     * Loads a raw JSON resource as a String.
     */
    private static String loadJSONFromRaw(Context context, int resourceId) {
        try (InputStream is = context.getResources().openRawResource(resourceId);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append("\n");
            return sb.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}