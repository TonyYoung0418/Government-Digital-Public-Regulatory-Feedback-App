package com.example.myapp.search;

import com.example.myapp.model.UserData;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserDataSearcher {

    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser    parser     = new Parser();

    public static List<UserData> searchUsers(List<UserData> userList, String query) {
        String raw = query.trim().toLowerCase();

        // 1) Free-text before grammar: support both OR and AND free-text
        if (!raw.startsWith("search ") && !raw.startsWith("find ") && !raw.equals("show all")) {
            // split terms, filtering out conjunction words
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
                // OR-style free-text: any term match
                for (String term : terms) {
                    for (UserData user : userList) {
                        if (matchesAnyField(user, term)) {
                            resultSet.add(user);
                        }
                    }
                }
            } else {
                // AND-style free-text: all terms must match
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

        // 2) Grammar + structured filters
        List<Token> tokens  = tokenizer.tokenize(raw);
        String      command = parser.parse(tokens).toLowerCase();

        // Show all
        if (command.startsWith("show all")) {
            return new ArrayList<>(userList);
        }

        // Extract any field=value conditions
        Map<String, List<String>> conditions = extractFieldConditions(command);

        // If parser failed to capture some fields (e.g. email with dots), extract from raw
        if (!raw.isEmpty()) {
            if (raw.contains("email ") && !conditions.containsKey("email")) {
                Matcher m = Pattern.compile("email\\s+([^\\s]+)").matcher(raw);
                if (m.find()) {
                    conditions.put("email", Collections.singletonList(m.group(1)));
                }
            }
            if (raw.contains("name ") && !conditions.containsKey("name") && raw.contains(" by name ")) {
                Matcher m = Pattern.compile("by name\\s+([^\\s]+(?:\\s+[^\\s]+)*)").matcher(raw);
                if (m.find()) {
                    conditions.put("name", Collections.singletonList(m.group(1)));
                }
            }
        }

        List<UserData> results = new ArrayList<>();

        if (!conditions.isEmpty()) {
            for (UserData user : userList) {
                boolean allFieldsMatch = true;

                for (Map.Entry<String, List<String>> entry : conditions.entrySet()) {
                    String field = entry.getKey();
                    List<String> options = entry.getValue(); // already split

                    boolean fieldMatch = false;
                    for (String opt : options) {
                        if (matchesField(user, field, opt)) {
                            fieldMatch = true;
                            break;
                        }
                    }

                    if (!fieldMatch) {
                        allFieldsMatch = false;
                        break;
                    }
                }

                if (allFieldsMatch) {
                    results.add(user);
                }
            }
            return results;
        }


        // 3) Grammar fallback: split on quoted values or whitespace
        List<String> words = extractFreeTextValues(command);
        boolean orFallback = words.contains("or");
        Set<UserData> fallbackSet = new LinkedHashSet<>();

        if (orFallback) {
            // OR-style grammar fallback
            for (String w : words) {
                if (w.equals("or")) continue;
                for (UserData user : userList) {
                    if (matchesAnyField(user, w)) {
                        fallbackSet.add(user);
                    }
                }
            }
        } else {
            // AND-style grammar fallback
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
     * Helper to check if any user-field contains the term (case-insensitive)
     */
    private static boolean matchesAnyField(UserData user, String term) {
        term = normalize(term);
        return normalize(user.getName()).contains(term)
                || normalize(user.getEmail()).contains(term)
                || String.valueOf(user.getId()).contains(term);
    }

    /**
     * Check a specific field (id, name, email)
     */
    private static boolean matchesField(UserData user, String field, String value) {
        value = normalize(value);
        switch (field) {
            case "id":    return String.valueOf(user.getId()).equals(value);
            case "name":  return normalize(user.getName()).contains(value);
            case "email": return normalize(user.getEmail()).contains(value);
            default:       return false;
        }
    }

    private static String normalize(String s) {
        return s == null ? "" : s.toLowerCase().trim().replaceAll("\\s+", " ");
    }

    /**
     * Extract all by-field = 'value' conditions from the parser-generated command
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
     * If the parser wrapped a quoted group, grab inside; else split on whitespace
     */
    private static List<String> extractFreeTextValues(String cmd) {
        int first = cmd.indexOf("'");
        int last  = cmd.lastIndexOf("'");
        if (first >= 0 && last > first) {
            String inside = cmd.substring(first+1, last).trim();
            return Arrays.asList(inside.split("\\s+"));
        }
        return Arrays.asList(cmd.split("\\s+"));
    }
}
