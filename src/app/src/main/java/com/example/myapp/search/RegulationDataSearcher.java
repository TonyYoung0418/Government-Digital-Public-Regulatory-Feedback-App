package com.example.myapp.search;

import com.example.myapp.model.RegulationData;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;
import com.example.myapp.util.CategoryMapper;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Provides search capabilities over a list of RegulationData objects, supporting
 * structured queries (e.g., field-based filters with AND/OR), free-text searches,
 * and "show all" commands.
 *
 * Author: Yijia Wang (u7952272)
 */
public class RegulationDataSearcher {
    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    /**
     * Searches the provided list of regulations based on the given query string.
     * <p>
     * Supports:
     * <ul>
     *   <li>"show all" to return all regulations</li>
     *   <li>Field-based filters with AND (default) or OR (union across fields)</li>
     *   <li>Free-text search when no structured conditions are present</li>
     * </ul>
     *
     * @param regulationList the full list of RegulationData to search
     * @param query the user-supplied query string
     * @return a list of matching RegulationData instances
     */
    public static List<RegulationData> searchRegulations(List<RegulationData> regulationList, String query) {
        // Tokenize and parse the query into a command string
        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens).toLowerCase();

        // 1) Handle "show all"
        if (command.startsWith("show all")) {
            return new ArrayList<>(regulationList);
        }

        // 2) Extract structured field conditions
        Map<String, List<String>> conditions = extractFieldConditions(command);
        boolean hasOrAcrossFields = command.contains(" or ");

        // 3) If no structured conditions, fallback to free-text search or empty
        if (conditions.isEmpty()) {
            String raw = query == null ? "" : query.trim().toLowerCase();
            if (raw.isEmpty()) {
                // No input yields no results
                return new ArrayList<>();
            }
            // Filter out conjunction tokens "and"/"or" from free-text terms
            String[] rawTokens = raw.split("\\s+");
            List<String> terms = new ArrayList<>();
            for (String tk : rawTokens) {
                if (!tk.equals("and") && !tk.equals("or")) {
                    terms.add(tk);
                }
            }
            return freeTextSearch(regulationList, terms);
        }

        // 4) Structured filters present
        if (hasOrAcrossFields) {
            // OR logic: union of results for each individual field condition
            Set<RegulationData> union = new LinkedHashSet<>();
            for (Map.Entry<String, List<String>> entry : conditions.entrySet()) {
                String field = entry.getKey();
                for (String expected : entry.getValue()) {
                    String exp = expected.toLowerCase();
                    for (RegulationData r : regulationList) {
                        if (matchesField(r, field, exp)) {
                            union.add(r);
                        }
                    }
                }
            }
            return new ArrayList<>(union);
        }

        // 5) Default AND logic: intersection across all conditions
        List<RegulationData> filtered = new ArrayList<>();
        for (RegulationData r : regulationList) {
            boolean matchAll = true;
            for (Map.Entry<String, List<String>> entry : conditions.entrySet()) {
                String field = entry.getKey();
                boolean fieldMatches = false;
                for (String expected : entry.getValue()) {
                    String exp = expected.toLowerCase();
                    if (matchesField(r, field, exp)) {
                        fieldMatches = true;
                        break;
                    }
                }
                if (!fieldMatches) {
                    matchAll = false;
                    break;
                }
            }
            if (matchAll) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    /**
     * Extracts field-based filter conditions from the parsed command string.
     * Recognizes patterns of the form: by <field> = '<value>'
     * Supports multiple values separated by " or " within the quotes.
     *
     * @param cmd the parsed command string
     * @return a map from field names to lists of expected values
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
     * Performs a free-text search: each term is matched against all string fields of RegulationData.
     * Returns any regulation containing at least one term in any field.
     *
     * @param data the list to search
     * @param values the search terms
     * @return the list of matching RegulationData
     */
    private static List<RegulationData> freeTextSearch(List<RegulationData> data, List<String> values) {
        List<RegulationData> result = new ArrayList<>();
        for (RegulationData r : data) {
            String idStr = String.valueOf(r.getId());
            String nameLower = r.getRegulationName().toLowerCase();
            String contentLower = r.getContent().toLowerCase();
            String categoryLower = CategoryMapper.getCategoryName(r.getCategoryID())
                    .toLowerCase();
            for (String val : values) {
                if (idStr.contains(val) ||
                        nameLower.contains(val) ||
                        contentLower.contains(val) ||
                        categoryLower.contains(val)) {
                    result.add(r);
                    break;
                }
            }
        }
        return result;
    }

    /**
     * Checks whether a single field of RegulationData matches the expected value.
     *
     * @param r the RegulationData instance
     * @param field the field name ("id", "name", "content", or "category")
     * @param expected lowercase expected string to match
     * @return true if the field matches the expected value
     */
    private static boolean matchesField(RegulationData r, String field, String expected) {
        switch (field) {
            case "id":
                return String.valueOf(r.getId()).equals(expected);
            case "name":
                return r.getRegulationName().toLowerCase().contains(expected);
            case "content":
                return r.getContent().toLowerCase().contains(expected);
            case "category":
                return CategoryMapper.getCategoryName(r.getCategoryID())
                        .toLowerCase().contains(expected);
            default:
                return false;
        }
    }
}
