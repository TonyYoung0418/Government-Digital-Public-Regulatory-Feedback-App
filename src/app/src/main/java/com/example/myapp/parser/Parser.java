package com.example.myapp.parser;

import java.util.ArrayList;
import java.util.List;

/**
 * Grammar:
 * <query>          := <search_command> | <greeting> | <fallback>
 *
 * <search_command> := "search" <collection> <field_value_pair> { "and" <field_value_pair> }*
 *                   | "find" <value>+
 *                   | "show all"
 *
 * <field_value_pair> := <field> <value>
 *
 * <collection>     := "regulation(s)?" | "account(s)?" | "feedback" | "user(s)?"
 *
 * <field>          := "id" | "name" | "content" | "email" | "category" | "userid" | "regulationid"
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
        if (tokens.isEmpty())
            return "Empty input.";

        // Greeting: "hi user"
        if (tokens.get(0).type == TokenType.GREET &&
                tokens.size() > 1 && tokens.get(1).type == TokenType.NOUN) {
            return "Greeting detected.";
        }

        // Show all: "show all"
        if (tokens.get(0).type == TokenType.SHOW &&
                tokens.size() > 1 && tokens.get(1).value.equals("all")) {
            return "Show all records.";
        }

        // Search command with multiple field-value pairs
        if (tokens.get(0).type == TokenType.SEARCH && tokens.size() >= 3) {
            if (tokens.get(1).type == TokenType.COLLECTION) {
                StringBuilder result = new StringBuilder("Search in " + tokens.get(1).value);
                int i = 2;
                boolean expectField = true;

                while (i < tokens.size()) {
                    Token token = tokens.get(i);

                    if (token.type == TokenType.FIELD && i + 1 < tokens.size() &&
                            (tokens.get(i + 1).type == TokenType.VALUE || tokens.get(i + 1).type == TokenType.QUOTED_VALUE)) {
                        result.append(" by ").append(token.value)
                                .append(" = '").append(tokens.get(i + 1).value).append("'");
                        i += 2;
                        expectField = false;
                    } else if (token.value.equals("and")) {
                        if (expectField) {
                            i++; // skip invalid "and"
                            continue;
                        }
                        result.append(" and");
                        expectField = true;
                        i++;
                    } else {
                        i++;
                    }
                }

                return result.toString();
            }
        }

        // Find command: "find <value>+"
        if (tokens.get(0).type == TokenType.FIND && tokens.size() > 1) {
            StringBuilder values = new StringBuilder();
            for (int i = 1; i < tokens.size(); i++) {
                values.append(tokens.get(i).value).append(" ");
            }
            return "Find entries containing '" + values.toString().trim() + "' in all fields";
        }

        // Fallback #1: single numeric token → ID search
        if (tokens.size() == 1 &&
                tokens.get(0).type == TokenType.VALUE &&
                tokens.get(0).value.matches("\\d+")) {
            return "Search in user by id = '" + tokens.get(0).value + "'";
        }

        // Fallback #2: single non-numeric token → text search
        if (tokens.size() == 1 &&
                tokens.get(0).type == TokenType.VALUE &&
                !tokens.get(0).value.matches("\\d+")) {
            return "Find entries containing '" + tokens.get(0).value + "' in all fields";
        }

        // Fallback #3: Multiple words that don't match any pattern -> free text search
        if (tokens.size() > 1) {
            boolean allValues = true;
            StringBuilder freeText = new StringBuilder();

            for (Token token : tokens) {
                if (token.type != TokenType.VALUE && token.type != TokenType.QUOTED_VALUE) {
                    allValues = false;
                    break;
                }
                freeText.append(token.value).append(" ");
            }

            if (allValues) {
                return "Find entries containing '" + freeText.toString().trim() + "' in all fields";
            }
        }

        return "Could not understand the query.";
    }
}