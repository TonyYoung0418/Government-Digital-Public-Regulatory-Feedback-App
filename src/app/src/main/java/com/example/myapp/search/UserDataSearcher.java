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
    private static final Parser parser     = new Parser();

    public static List<UserData> searchUsers(List<UserData> userList, String query) {
        String raw = query.trim().toLowerCase();

        if (!raw.startsWith("search ") && !raw.startsWith("find ") && !raw.equals("show all")) {
            List<UserData> results = new ArrayList<>();
            String phrase = normalize(raw);

            for (UserData user : userList) {
                String name  = normalize(user.getName());
                String email = normalize(user.getEmail());
                String idStr = String.valueOf(user.getId());

                // Strict full_phrase match only
                if (name.contains(phrase) || email.contains(phrase) || idStr.contains(phrase)) {
                    results.add(user);
                }
            }
            return results;
        }

        List<Token> tokens  = tokenizer.tokenize(raw);
        String      command = parser.parse(tokens).toLowerCase();

        // Show all
        if (command.startsWith("show all")) {
            return new ArrayList<>(userList);
        }

        // Extract any field=value conditions
        Map<String,String> conditions = extractFieldConditions(command);
        List<UserData>     results    = new ArrayList<>();

        if (!conditions.isEmpty()) {
            // Multi-field structured filter
            for (UserData user : userList) {
                boolean ok = true;
                for (Map.Entry<String,String> e : conditions.entrySet()) {
                    String field    = e.getKey();
                    String expected = normalize(e.getValue());
                    boolean match   = false;

                    switch (field) {
                        case "id":
                            match = String.valueOf(user.getId()).equals(expected);
                            break;
                        case "name":
                            match = normalize(user.getName()).contains(expected);
                            break;
                        case "email":
                            match = normalize(user.getEmail()).contains(expected);
                            break;
                    }
                    if (!match) { ok=false; break; }
                }
                if (ok) results.add(user);
            }
        } else {
            // Fallback for grammar inputs without structured fields
            List<String> words    = extractFreeTextValues(command);
            String       fullPhrase = normalize(String.join(" ", words));

            for (UserData user : userList) {
                String name  = normalize(user.getName());
                String email = normalize(user.getEmail());
                String idStr = String.valueOf(user.getId());

                if (name.contains(fullPhrase) || email.contains(fullPhrase) || idStr.contains(fullPhrase)) {
                    results.add(user);
                }
            }
        }

        return results;
    }
    
    private static String normalize(String s) {
        return s == null ? "" : s.toLowerCase().trim().replaceAll("\\s+", " ");
    }

    private static Map<String,String> extractFieldConditions(String cmd) {
        Map<String,String> map = new HashMap<>();
        Pattern p = Pattern.compile("by ([a-z]+) = '([^']+)'");
        Matcher m = p.matcher(cmd);
        while (m.find()) {
            map.put(m.group(1), m.group(2));
        }
        return map;
    }

    private static List<String> extractFreeTextValues(String cmd) {
        int first = cmd.indexOf('\'');
        int last  = cmd.lastIndexOf('\'');
        if (first >= 0 && last > first) {
            String inside = cmd.substring(first+1, last).trim();
            return Arrays.asList(inside.split("\\s+"));
        }
        // No quotes → split entire cmd
        return Arrays.asList(cmd.split("\\s+"));
    }
}
