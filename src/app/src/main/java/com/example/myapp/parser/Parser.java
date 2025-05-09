package com.example.myapp.parser;

import java.util.List;

/**
 * Grammar:
 * <query>          := <search_command> | <greeting> | <fallback>
 *
 * <search_command> := "search" <collection> <field_value_pair> { "and" <field_value_pair> }*
 *                   | "find" <value>+
 *                   | "show all"
 *
 * <field_value_pair> := <field> <value>+
 *
 * <collection>     := "regulation(s)?" | "account(s)?" | "feedback" | "user(s)?"
 *
 * <field>          := "id" | "name" | "content" | "email" | "category"
 *
 * <value>          := <word>+ | <quoted_string>
 *
 * <quoted_string>  := '"' <word>+ '"'
 * <word>           := [a-zA-Z0-9]+
 *
 * <greeting>       := <greet> <noun>
 * <greet>          := "hello" | "hi" | "hey"
 * <noun>           := "there" | "user" | "admin"
 *
 * <fallback>       := <word>+
 */
public class Parser {

    public String parse(List<Token> tokens) {
        if (tokens.isEmpty()) {
            return "Empty input.";
        }

        // Greeting
        if (tokens.get(0).type == TokenType.GREET &&
                tokens.size() > 1 && tokens.get(1).type == TokenType.NOUN) {
            return "Greeting detected.";
        }

        // Show all
        if (tokens.get(0).type == TokenType.SHOW &&
                tokens.size() > 1 && tokens.get(1).value.equals("all")) {
            return "Show all records.";
        }

        // Search command with multi-word values
        if (tokens.get(0).type == TokenType.SEARCH && tokens.size() >= 3) {
            // Must have at least: search <collection> <field> <value>
            if (tokens.size() >= 4 && tokens.get(1).type == TokenType.COLLECTION) {
                StringBuilder result = new StringBuilder("Search in ")
                        .append(tokens.get(1).value);

                int i = 2;
                boolean expectField = true;
                while (i < tokens.size()) {
                    Token tk = tokens.get(i);

                    // field-value-pair
                    if (tk.type == TokenType.FIELD) {
                        String fieldName = tk.value;
                        i++;

                        // collect one or more VALUE or QUOTED_VALUE tokens
                        StringBuilder val = new StringBuilder();
                        while (i < tokens.size() &&
                                (tokens.get(i).type == TokenType.VALUE ||
                                        tokens.get(i).type == TokenType.QUOTED_VALUE)) {
                            val.append(tokens.get(i).value).append(" ");
                            i++;
                        }

                        result.append(" by ")
                                .append(fieldName)
                                .append(" = '")
                                .append(val.toString().trim())
                                .append("'");

                        expectField = false;
                        continue;
                    }

                    // conjunction `and`
                    if (tk.type == TokenType.CONJUNCTION && tk.value.equals("and") && !expectField) {
                        result.append(" and");
                        expectField = true;
                        i++;
                        continue;
                    }

                    // skip anything else
                    i++;
                }

                return result.toString();
            }
        }

        // Find command
        if (tokens.get(0).type == TokenType.FIND && tokens.size() > 1) {
            StringBuilder v = new StringBuilder();
            for (int j = 1; j < tokens.size(); j++) {
                v.append(tokens.get(j).value).append(" ");
            }
            return "Find entries containing '" + v.toString().trim() + "' in all fields";
        }

        // Fallback single token (ID vs text)
        if (tokens.size() == 1 && tokens.get(0).type == TokenType.VALUE) {
            String w = tokens.get(0).value;
            if (w.matches("\\d+")) {
                return "Search in user by id = '" + w + "'";
            } else {
                return "Find entries containing '" + w + "' in all fields";
            }
        }

        return "Could not understand the query.";
    }
}
