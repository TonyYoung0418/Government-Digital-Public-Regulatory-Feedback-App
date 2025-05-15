package com.example.myapp.search;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Provides search capabilities over a list of FeedbackData1 objects, supporting
 * structured queries (field-based filters with AND/OR), free-text searches,
 * "show all" commands, find-by-text, and numeric ID lookups.
 *
 * Author: Yijia Wang (u7952272)
 */
public class FeedbackSearcher {
    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    /**
     * Searches the provided list of feedback entries based on the given query string.
     * <p>
     * Supports:
     * <ul>
     *   <li>"show all" to return all entries</li>
     *   <li>Structured filters with AND (default) or OR across fields if "or" detected</li>
     *   <li>Free-text search when no structured conditions are present</li>
     *   <li>Numeric-only ID lookup for pure digit queries</li>
     *   <li>"find entries containing '<value>'" syntax for targeted text search</li>
     * </ul>
     *
     * @param feedbackList the full list of FeedbackData1 to search
     * @param query the user-supplied query string
     * @return a list of matching FeedbackData1 instances
     */
    public static List<FeedbackData1> searchFeedback(List<FeedbackData1> feedbackList, String query) {
        // 1) Null or empty query: return all entries
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(feedbackList);
        }

        // 2) Tokenize and parse into a normalized command string
        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens).toLowerCase();

        // 3) "show all" returns all entries
        if (command.startsWith("show all")) {
            return new ArrayList<>(feedbackList);
        }

        // 4) Extract structured conditions and detect OR logic
        Map<String, List<String>> conditions = extractFieldConditions(command);
        boolean hasOrAcrossFields = command.contains(" or ");

        // 5) "find entries containing '<value>'" free-text clause
        if (conditions.isEmpty() && command.contains("find entries containing")) {
            String searchValue = extractFindValue(command);
            if (searchValue != null) {
                // Split into terms and apply free-text search
                return freeTextSearch(feedbackList, Arrays.asList(searchValue.split("\\s+")));
            }
        }

        // 6) Numeric-only fallback: treat entire query as an ID lookup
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

        // 7) Structured field-based filtering
        if (!conditions.isEmpty()) {
            if (hasOrAcrossFields) {
                // OR logic: union of each field filter
                Set<FeedbackData1> union = new LinkedHashSet<>();
                for (Map.Entry<String, List<String>> entry : conditions.entrySet()) {
                    String field = entry.getKey();
                    for (String expected : entry.getValue()) {
                        String exp = expected.toLowerCase();
                        for (FeedbackData1 feedback : feedbackList) {
                            if (matchesCondition(feedback, field, exp)) {
                                union.add(feedback);
                                break;
                            }
                        }
                    }
                }
                return new ArrayList<>(union);
            } else {
                // AND logic: intersection across all filters
                List<FeedbackData1> filtered = new ArrayList<>();
                for (FeedbackData1 feedback : feedbackList) {
                    boolean matchAll = true;
                    for (Map.Entry<String, List<String>> entry : conditions.entrySet()) {
                        boolean matchesThisField = false;
                        for (String expected : entry.getValue()) {
                            if (matchesCondition(feedback, entry.getKey(), expected.toLowerCase())) {
                                matchesThisField = true;
                                break;
                            }
                        }
                        if (!matchesThisField) {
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
        }

        // 8) Final fallback: free-text search across all fields
        return freeTextSearch(feedbackList, Arrays.asList(query.toLowerCase().split("\\s+")));
    }

    /**
     * Determines if a FeedbackData1 instance satisfies a single field condition.
     *
     * @param feedback the FeedbackData1 object
     * @param field the field name to match (id, content, userid, regulationid)
     * @param expected the lowercase expected string or value
     * @return true if the field matches the expected condition
     */
    private static boolean matchesCondition(FeedbackData1 feedback, String field, String expected) {
        switch (field) {
            case "id":
                return String.valueOf(feedback.getId()).equals(expected);
            case "content":
                return feedback.getContent().toLowerCase().contains(expected);
            case "userid":
            case "user":
                return String.valueOf(feedback.getUserID()).equals(expected);
            case "regulationid":
            case "regulation":
                return String.valueOf(feedback.getRegulation()).equals(expected);
            default:
                return false;
        }
    }

    /**
     * Extracts structured field conditions from a command string.
     * Recognizes patterns of the form: by <field> = '<value>'.
     * Supports multiple values separated by " or " inside the quotes.
     *
     * @param cmd the parsed command string
     * @return a map of field names to lists of expected values
     */
    private static Map<String, List<String>> extractFieldConditions(String cmd) {
        Map<String, List<String>> map = new HashMap<>();
        Pattern pattern = Pattern.compile("by ([a-z]+) = '([^']+)'", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(cmd);
        while (matcher.find()) {
            String field = matcher.group(1).toLowerCase();
            String[] values = matcher.group(2).split("\\s+or\\s+");
            for (String value : values) {
                map.computeIfAbsent(field, k -> new ArrayList<>()).add(value.trim());
            }
        }
        return map;
    }

    /**
     * Extracts the search term from a "find entries containing '<value>'" command.
     *
     * @param command the parsed command string
     * @return the extracted search value, or null if none found
     */
    private static String extractFindValue(String command) {
        Pattern pattern = Pattern.compile("find entries containing '([^']+)'", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(command);
        return matcher.find() ? matcher.group(1).trim() : null;
    }

    /**
     * Performs a free-text search: each term is matched against all fields of FeedbackData1.
     * Returns entries containing at least one of the search terms.
     *
     * @param data the list of FeedbackData1 to search
     * @param values the list of search terms
     * @return a list of matching FeedbackData1 instances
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
