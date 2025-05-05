package com.example.myapp.parser;
/**
 * <query>         := <search_command> | <greet> <noun> | <str>
 *
 * <search_command> := "search" <collection> <field> <value>
 *                   | "search" <collection> <value>
 *                   | "find" <value>
 *                   | "show all"
 *
 * <collection>    := "regulation" | "regulations" | "account" | "accounts" | "feedback"
 *
 * <field>         := "id" | "name" | "content" | "email" | "category"
 *
 * <value>         := <word>+
 * <word>          := [a-zA-Z0-9]+
 *
 * <greet>         := "hello" | "hi" | "hey"
 * <noun>          := "there" | "user" | "admin"
 *
 * <str>           := <word>+
 */

import java.util.List;

public class Parser {
    public String parse(List<Token> tokens) {
        if (tokens.isEmpty()) {
            return "Empty input.";
        }

        if (tokens.get(0).type == TokenType.GREET && tokens.size() > 1 && tokens.get(1).type == TokenType.NOUN) {
            return "Greeting detected.";
        }

        if (tokens.get(0).type == TokenType.SHOW && tokens.size() > 1 && tokens.get(1).value.equals("all")) {
            return "Show all records.";
        }

        if (tokens.get(0).type == TokenType.SEARCH) {
            if (tokens.size() >= 4 && tokens.get(1).type == TokenType.COLLECTION && tokens.get(2).type == TokenType.FIELD) {
                StringBuilder values = new StringBuilder();
                for (int i = 3; i < tokens.size(); i++) {
                    values.append(tokens.get(i).value).append(" ");
                }
                return "Search in " + tokens.get(1).value + " by " + tokens.get(2).value + " = '" + values.toString().trim() + "'";
            } else if (tokens.size() >= 3 && tokens.get(1).type == TokenType.COLLECTION) {
                StringBuilder values = new StringBuilder();
                for (int i = 2; i < tokens.size(); i++) {
                    values.append(tokens.get(i).value).append(" ");
                }
                return "Search in " + tokens.get(1).value + " by default field = '" + values.toString().trim() + "'";
            }
        }

        if (tokens.get(0).type == TokenType.FIND && tokens.size() > 1) {
            StringBuilder values = new StringBuilder();
            for (int i = 1; i < tokens.size(); i++) {
                values.append(tokens.get(i).value).append(" ");
            }
            return "Find entries containing '" + values.toString().trim() + "' in all fields";
        }

        return "Could not understand the query.";
    }
}
