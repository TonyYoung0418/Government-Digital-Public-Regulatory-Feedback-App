package com.example.myapp.search;

import com.example.myapp.model.UserData;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Provides search capabilities over a list of UserData objects, supporting
 * free-text searches, structured queries with field-based filters, "show all",
 * and both AND/OR logic across fields.
 *
 * Author: Yijia Wang (u7952272)
 */
public class UserDataSearcher {

    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    /**
     * Searches the provided list of users based on the given query string.
     * <p>
     * Behavior:
     * <ol>
     *   <li>If the query is not a structured command (doesn't start with "search" or "find"),
     *       performs a free-text search across all fields, supporting OR/AND operators.
     *   <li>If the command starts with "show all", returns all users.
     *   <li>If structured filters are present, applies field-based matching using
     *       AND by default or OR across fields if "or" is detected.</li>
     *   <li>Otherwise, falls back to free-text search within the parsed command.</li>
     * </ol>
     *
     * @param userList the full list of UserData to search
     * @param query the user-supplied query string
     * @return a list of matching UserData instances
     */
    public static List<UserData> searchUsers(List<UserData> userList, String query) {
        String raw = query == null ? "" : query.trim().toLowerCase();

        // 1) Free-text before grammar for non-structured inputs
        if (!raw.startsWith("search ") && !raw.startsWith("find ") && !raw.equals("show all")) {
            String[] tokens = raw.split("\\s+");
            List<String> terms = new ArrayList<>();
            boolean isOrSearch = false;
            for (String t : tokens) {
                if (t.equals("or")) {
                    isOrSearch = true;
                } else if (!t.equals("and")) {
                    terms.add(t);
                }
            }

            Set<UserData> resultSet = new LinkedHashSet<>();
            if (isOrSearch) {
                // OR free-text: union of any term match
                for (String term : terms) {
                    for (UserData user : userList) {
                        if (matchesAnyField(user, term)) {
                            resultSet.add(user);
                        }
                    }
                }
            } else {
                // AND free-text: require all terms match
                for (UserData user : userList) {
                    boolean allMatch = true;
                    for (String term : terms) {
                        if (!matchesAnyField(user, term)) {
                            allMatch = false;
                            break;
                        }
                    }
                    if (allMatch) {
                        resultSet.add(user);
                    }
                }
            }
            return new ArrayList<>(resultSet);
        }

        // 2) Grammar-based structured queries
        List<Token> tokens = tokenizer.tokenize(raw);
        String command = parser.parse(tokens).toLowerCase();

        // 2a) "show all" returns everything
        if (command.startsWith("show all")) {
            return new ArrayList<>(userList);
        }

        // 2b) Extract structured field conditions
        Map<String, List<String>> conditions = extractFieldConditions(command);
        boolean hasOrAcrossFields = command.contains(" or ");

        if (!conditions.isEmpty()) {
            // OR across fields: union of each single-field filter
            if (hasOrAcrossFields) {
                Set<UserData> union = new LinkedHashSet<>();
                for (Map.Entry<String, List<String>> entry : conditions.entrySet()) {
                    String field = entry.getKey();
                    for (String val : entry.getValue()) {
                        String expected = val.toLowerCase();
                        for (UserData user : userList) {
                            if (matchesField(user, field, expected)) {
                                union.add(user);
                            }
                        }
                    }
                }
                return new ArrayList<>(union);
            }
            // AND across fields: require all field conditions
            List<UserData> results = new ArrayList<>();
            for (UserData user : userList) {
                boolean allMatch = true;
                for (Map.Entry<String, List<String>> entry : conditions.entrySet()) {
                    boolean fieldMatch = false;
                    for (String val : entry.getValue()) {
                        if (matchesField(user, entry.getKey(), val.toLowerCase())) {
                            fieldMatch = true;
                            break;
                        }
                    }
                    if (!fieldMatch) {
                        allMatch = false;
                        break;
                    }
                }
                if (allMatch) {
                    results.add(user);
                }
            }
            return results;
        }

        // 3) Grammar fallback to free-text in parsed command
        List<String> words = extractFreeTextValues(command);
        boolean orFallback = words.contains("or");
        Set<UserData> fallbackSet = new LinkedHashSet<>();

        if (orFallback) {
            for (String w : words) {
                if (w.equals("or")) continue;
                for (UserData user : userList) {
                    if (matchesAnyField(user, w)) {
                        fallbackSet.add(user);
                    }
                }
            }
        } else {
            for (UserData user : userList) {
                boolean allMatch = true;
                for (String w : words) {
                    if (!matchesAnyField(user, w)) {
                        allMatch = false;
                        break;
                    }
                }
                if (allMatch) {
                    fallbackSet.add(user);
                }
            }
        }
        return new ArrayList<>(fallbackSet);
    }

    /**
     * Checks if any searchable field of a UserData matches the given term.
     * Fields checked: id, name, email.
     *
     * @param user the UserData instance
     * @param term the search term (raw, may contain partial text)
     * @return true if at least one field contains the term
     */
    private static boolean matchesAnyField(UserData user, String term) {
        term = normalize(term);
        return normalize(user.getName()).contains(term)
                || normalize(user.getEmail()).contains(term)
                || String.valueOf(user.getId()).contains(term);
    }

    /**
     * Checks if a specific field of a UserData matches the expected value.
     * Supported fields: id, name, email.
     *
     * @param user the UserData instance
     * @param field the field name to check
     * @param value the lowercase expected string
     * @return true if the field matches exactly (id) or contains the text (name/email)
     */
    private static boolean matchesField(UserData user, String field, String value) {
        switch (field) {
            case "id":
                return String.valueOf(user.getId()).equals(value);
            case "name":
                return normalize(user.getName()).contains(value);
            case "email":
                return normalize(user.getEmail()).contains(value);
            default:
                return false;
        }
    }

    /**
     * Normalizes a string for case-insensitive comparison: trims whitespace,
     * collapses internal whitespace to single spaces, and lowercases.
     *
     * @param s the input string
     * @return the normalized string
     */
    private static String normalize(String s) {
        return s == null ? "" : s.toLowerCase().trim().replaceAll("\\s+", " ");
    }

    /**
     * Extracts structured filter conditions of the form: by <field> = '<value>'.
     * Supports multiple values separated by " or " inside the quotes.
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
            String[] vals = matcher.group(2).split("\\s+or\\s+");
            for (String v : vals) {
                map.computeIfAbsent(field, k -> new ArrayList<>()).add(v.trim());
            }
        }
        return map;
    }

    /**
     * Parses free-text values from the command, extracting the quoted segment if present,
     * otherwise splitting on whitespace.
     *
     * @param cmd the parsed command string
     * @return a list of terms for free-text matching
     */
    private static List<String> extractFreeTextValues(String cmd) {
        int first = cmd.indexOf("'");
        int last = cmd.lastIndexOf("'");
        if (first >= 0 && last > first) {
            return Arrays.asList(cmd.substring(first+1, last).trim().split("\\s+"));
        }
        return Arrays.asList(cmd.split("\\s+"));
    }
}