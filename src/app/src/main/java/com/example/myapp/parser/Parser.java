package com.example.myapp.parser;

/**
 * <query>         := <search_command> | <greeting> | <fallback>
 *
 * <search_command> := "search" <collection> [<field>] <value>+
 *                   | "find" <value>+
 *                   | "show all"
 *
 * <collection>    := "regulation(s)?" | "account(s)?" | "feedback" | "user(s)?"
 *
 * <field>         := "id" | "name" | "content" | "email" | "category"
 *
 * <value>         := <word>+ | <quoted_string>
 *
 * <quoted_string> := '"' <word>+ '"'
 * <word>          := [a-zA-Z0-9]+
 *
 * <greeting>      := <greet> <noun>
 * <greet>         := "hello" | "hi" | "hey"
 * <noun>          := "there" | "user" | "admin"
 *
 * <fallback>      := <word>+
 */

import java.util.List;

public class Parser {
    public String parse(List<Token> tokens) {
        if (tokens.isEmpty())
            return "Empty input.";

        // Greeting: “hi user”
        if (tokens.get(0).type == TokenType.GREET &&
                tokens.size() > 1 && tokens.get(1).type == TokenType.NOUN) {
            return "Greeting detected.";
        }

        // Show all: “show all”
        if (tokens.get(0).type == TokenType.SHOW &&
                tokens.size() > 1 && tokens.get(1).value.equals("all")) {
            return "Show all records.";
        }

        // Search command: “search <collection> [field] <value>+”
        if (tokens.get(0).type == TokenType.SEARCH) {
            if (tokens.size() >= 4 &&
                    tokens.get(1).type == TokenType.COLLECTION &&
                    tokens.get(2).type == TokenType.FIELD) {
                StringBuilder values = new StringBuilder();
                for (int i = 3; i < tokens.size(); i++) {
                    values.append(tokens.get(i).value).append(" ");
                }
                return "Search in " + tokens.get(1).value +
                        " by " + tokens.get(2).value +
                        " = '" + values.toString().trim() + "'";
            } else if (tokens.size() >= 3 &&
                    tokens.get(1).type == TokenType.COLLECTION) {
                StringBuilder values = new StringBuilder();
                for (int i = 2; i < tokens.size(); i++) {
                    values.append(tokens.get(i).value).append(" ");
                }
                return "Search in " + tokens.get(1).value +
                        " by default field = '" + values.toString().trim() + "'";
            }
        }

        // Find command: “find <value>+”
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

        // Nothing matched
        return "Could not understand the query.";
    }
}
