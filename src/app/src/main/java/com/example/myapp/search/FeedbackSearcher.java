package com.example.myapp.search;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Class for searching feedback data using the Parser framework.
 */
public class FeedbackSearcher {
    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    /**
     * Search feedback data based on query string
     */
    public static List<FeedbackData1> searchFeedback(List<FeedbackData1> feedbackList, String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(feedbackList);
        }

        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens).toLowerCase();

        if (command.startsWith("show all")) {
            return new ArrayList<>(feedbackList);
        }

        // Extract all field=value conditions from command using regex
        Map<String, String> conditions = extractFieldConditions(command);

        // If no structured command, fallback to free-text search
        if (conditions.isEmpty() && command.contains("find entries containing")) {
            String searchValue = extractFindValue(command);
            if (searchValue != null) {
                return freeTextSearch(feedbackList, Arrays.asList(searchValue.split("\\s+")));
            }
        }

        // Single numeric query might be an ID search
        if (conditions.isEmpty() && query.trim().matches("\\d+")) {
            String idStr = query.trim();
            List<FeedbackData1> result = new ArrayList<>();
            for (FeedbackData1 feedback : feedbackList) {
                if (String.valueOf(feedback.getId()).equals(idStr)) {
                    result.add(feedback);
                }
            }
            return result;
        }

        // If we have field conditions, apply structured filtering
        if (!conditions.isEmpty()) {
            List<FeedbackData1> filtered = new ArrayList<>();
            for (FeedbackData1 feedback : feedbackList) {
                String idStr = String.valueOf(feedback.getId());
                String contentLower = feedback.getContent().toLowerCase();
                String userIdStr = String.valueOf(feedback.getUserID());
                String regulationIdStr = String.valueOf(feedback.getRegulation());

                boolean matchAll = true;
                for (Map.Entry<String, String> entry : conditions.entrySet()) {
                    String field = entry.getKey();
                    String expected = entry.getValue();

                    boolean matches = false;
                    switch (field) {
                        case "id":
                            matches = idStr.equals(expected);
                            break;
                        case "content":
                            matches = contentLower.contains(expected.toLowerCase());
                            break;
                        case "userid":
                        case "user id":
                            matches = userIdStr.equals(expected);
                            break;
                        case "regulationid":
                        case "regulation id":
                            matches = regulationIdStr.equals(expected);
                            break;
                    }

                    if (!matches) {
                        matchAll = false;
                        break;
                    }
                }

                if (matchAll) {
                    filtered.add(feedback);
                }
            }

            return filtered;
        }

        // Default fallback - simple text search in all fields
        return freeTextSearch(feedbackList, Arrays.asList(query.toLowerCase().split("\\s+")));
    }

    /**
     * Extract field conditions from command string
     */
    private static Map<String, String> extractFieldConditions(String command) {
        Map<String, String> map = new HashMap<>();
        Pattern pattern = Pattern.compile("by ([a-z\\s]+) = '([^']+)'");
        Matcher matcher = pattern.matcher(command);

        while (matcher.find()) {
            String field = matcher.group(1).trim().toLowerCase().replace(" ", "");
            String value = matcher.group(2).trim();
            map.put(field, value);
        }
        return map;
    }

    /**
     * Extract search value from find command
     */
    private static String extractFindValue(String command) {
        Pattern pattern = Pattern.compile("find entries containing '([^']+)'");
        Matcher matcher = pattern.matcher(command);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    /**
     * Free text search across all fields
     */
    private static List<FeedbackData1> freeTextSearch(List<FeedbackData1> data, List<String> values) {
        List<FeedbackData1> result = new ArrayList<>();
        for (FeedbackData1 feedback : data) {
            String idStr = String.valueOf(feedback.getId());
            String contentLower = feedback.getContent().toLowerCase();
            String userIdStr = String.valueOf(feedback.getUserID());
            String regulationIdStr = String.valueOf(feedback.getRegulation());

            for (String val : values) {
                if (idStr.contains(val) ||
                        contentLower.contains(val) ||
                        userIdStr.contains(val) ||
                        regulationIdStr.contains(val)) {
                    result.add(feedback);
                    break;
                }
            }
        }
        return result;
    }
}