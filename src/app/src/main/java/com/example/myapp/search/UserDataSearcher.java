package com.example.myapp.search;

import com.example.myapp.model.UserData;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UserDataSearcher {

    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    public static List<UserData> searchUsers(List<UserData> userList, String query) {
        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens).toLowerCase();

//        System.out.println("Parsed Command: " + command); // Debug line

        List<String> values = extractValues(command);
        if (values.isEmpty() || (values.size() == 1 && values.get(0).isBlank())) {
            return new ArrayList<>(); // no valid search term
        }

        List<UserData> results = new ArrayList<>();
        for (UserData user : userList) {
            boolean matched = false;

            for (String val : values) {
                if (command.contains("by id") &&
                        fuzzyMatch(String.valueOf(user.getId()), val)) {
                    matched = true;
                } else if (command.contains("by email") &&
                        fuzzyMatch(user.getEmail().toLowerCase(), val)) {
                    matched = true;
                } else if (command.contains("by name") &&
                        fuzzyMatch(user.getName().toLowerCase(), val)) {
                    matched = true;
                } else if (command.contains("find entries containing") &&
                        (user.getName().toLowerCase().contains(val) ||
                                user.getEmail().toLowerCase().contains(val))) {
                    matched = true;
                } else if (command.contains("show all")) {
                    matched = true;
                }
            }

            if (matched) {
                results.add(user);
            }
        }

        return results;
    }

    private static List<String> extractValues(String command) {
        if (command == null) return List.of();
        // find the first and last single‐quote
        int firstQuote = command.indexOf('\'');
        int lastQuote  = command.lastIndexOf('\'');
        if (firstQuote >= 0 && lastQuote > firstQuote) {
            // pull out whatever’s between them, lowercase, split on whitespace
            String inside = command.substring(firstQuote + 1, lastQuote)
                    .toLowerCase()
                    .trim();
            if (inside.isEmpty()) return List.of();
            return Arrays.asList(inside.split("\\s+"));
        }
        return List.of();
    }

    private static boolean fuzzyMatch(String source, String query) {
        return source.contains(query) || query.contains(source);
    }
}
