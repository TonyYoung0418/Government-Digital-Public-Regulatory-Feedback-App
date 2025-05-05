package com.example.myapp.search;

import com.example.myapp.model.UserData;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;

import java.util.ArrayList;
import java.util.List;

public class UserDataSearcher {

    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    public static List<UserData> searchUsers(List<UserData> userList, String query) {
        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens);
        String value = extractValue(command);

        List<UserData> results = new ArrayList<>();
        for (UserData user : userList) {
            if (command.contains("by id") && fuzzyMatch(String.valueOf(user.getId()), value)) {
                results.add(user);
            } else if (command.contains("by email") && fuzzyMatch(user.getEmail().toLowerCase(), value)) {
                results.add(user);
            } else if (command.contains("by name") && fuzzyMatch(user.getName().toLowerCase(), value)) {
                results.add(user);
            } else if (command.contains("find entries containing") &&
                    (user.getName().toLowerCase().contains(value) ||
                            user.getEmail().toLowerCase().contains(value))) {
                results.add(user);
            } else if (command.contains("show all")) {
                results.add(user);
            }
        }

        return results;
    }

    private static String extractValue(String command) {
        int idx = command.indexOf("='");
        if (idx != -1) {
            return command.substring(idx + 2, command.length() - 1).toLowerCase();
        } else if (command.contains("containing '")) {
            return command.substring(command.indexOf("containing '") + 11, command.length() - 1).toLowerCase();
        }
        return "";
    }

    private static boolean fuzzyMatch(String source, String query) {
        return source.contains(query) || query.contains(source);
    }
}
