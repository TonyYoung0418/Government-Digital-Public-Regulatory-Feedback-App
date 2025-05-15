package com.example.myapp.parser;

import java.util.List;

/**
 * Parses a stream of tokens into a structured command string according to the defined grammar.
 *
 * Author: Yijia Wang (u7952272)
 */

/**
 * Parses a stream of tokens into a structured command string according to the defined grammar:
 *
 * <query>          := <search_command> | <greeting> | <fallback>
 * <search_command> := "search" <collection> <field_value_pair> { ("and" | "or") <field_value_pair> }
 *                   | "find" <value>+
 *                   | "show all"
 * <field_value_pair> := "by" <field> "=" <value>
 * <collection>     := "regulation(s)?" | "account(s)?" | "feedback" | "user(s)?"
 * <field>          := "id" | "name" | "content" | "email" | "category" | "userid" | "regulationid"
 * <value>          := <word>+ | <quoted_string>
 * <quoted_string>  := '"' <word>+ '"' | '\'' <word>+ '\''
 * <greeting>       := <greet> <noun>
 * <greet>          := "hello" | "hi" | "hey"
 * <noun>           := "there" | "user" | "admin"
 * <fallback>       := arbitrary VALUE tokens
 */
public class Parser {

    /**
     * Converts a list of tokens into a normalized command string.
     * Supports:
     *  - Greetings: "hi user"
     *  - Show-all: "show all"
     *  - Search commands: mixed AND/OR, multi-word values, quoted strings
     *  - Find commands: "find <term>..."
     *  - Numeric and textual fallbacks
     *
     * @param tokens the tokens to parse
     * @return a formatted command or an error message if unrecognized
     */
    public String parse(List<Token> tokens) {
        if (tokens.isEmpty()) {
            return "Empty input.";
        }

        // Greeting: "hi user", "hello admin"
        if (tokens.get(0).type == TokenType.GREET
                && tokens.size() > 1
                && tokens.get(1).type == TokenType.NOUN) {
            return "Greeting detected.";
        }

        // Show-all: "show all"
        if (tokens.get(0).type == TokenType.SHOW
                && tokens.size() > 1
                && "all".equals(tokens.get(1).value)) {
            return "Show all records.";
        }

        // Search command: "search <collection> ..."
        if (tokens.get(0).type == TokenType.SEARCH && tokens.size() >= 3) {
            // Expect a collection token next
            if (tokens.get(1).type == TokenType.COLLECTION) {
                StringBuilder result = new StringBuilder("Search in " + tokens.get(1).value);
                int i = 2;
                boolean expectField = true;

                while (i < tokens.size()) {
                    Token token = tokens.get(i);

                    // FIELD followed by one or more VALUE/QUOTED_VALUE tokens
                    if (token.type == TokenType.FIELD
                            && i + 1 < tokens.size()
                            && (tokens.get(i + 1).type == TokenType.VALUE
                            || tokens.get(i + 1).type == TokenType.QUOTED_VALUE)) {

                        // Gather all consecutive VALUE or QUOTED_VALUE tokens
                        String fieldName = token.value;
                        StringBuilder valBuilder = new StringBuilder();
                        int j = i + 1;
                        while (j < tokens.size()
                                && (tokens.get(j).type == TokenType.VALUE
                                || tokens.get(j).type == TokenType.QUOTED_VALUE)) {
                            if (valBuilder.length() > 0) {
                                valBuilder.append(' ');
                            }
                            valBuilder.append(tokens.get(j).value);
                            j++;
                        }

                        // Append " by <field> = '<value...value>'"
                        result.append(" by ")
                                .append(fieldName)
                                .append(" = '")
                                .append(valBuilder)
                                .append("'");

                        // Advance past field and all value tokens
                        i = j;
                        expectField = false;
                        continue;
                    }

                    // Conjunction (and/or) between clauses
                    if (token.type == TokenType.CONJUNCTION && !expectField) {
                        result.append(' ').append(token.value);
                        expectField = true;
                        i++;
                        continue;
                    }

                    // Skip any unhandled tokens
                    i++;
                }

                return result.toString();
            }
        }

        // Find command: "find <value>..."
        if (tokens.get(0).type == TokenType.FIND && tokens.size() > 1) {
            StringBuilder values = new StringBuilder();
            for (int k = 1; k < tokens.size(); k++) {
                if (k > 1) {
                    values.append(' ');
                }
                values.append(tokens.get(k).value);
            }
            return "Find entries containing '" + values + "' in all fields";
        }

        // Fallback #1: single numeric VALUE → ID search in default collection
        if (tokens.size() == 1
                && tokens.get(0).type == TokenType.VALUE
                && tokens.get(0).value.matches("\\d+")) {
            return "Search in user by id = '" + tokens.get(0).value + "'";
        }

        // Fallback #2: single non-numeric VALUE → free-text search
        if (tokens.size() == 1
                && tokens.get(0).type == TokenType.VALUE) {
            return "Find entries containing '" + tokens.get(0).value + "' in all fields";
        }

        // Fallback #3: multiple VALUE/QUOTED_VALUE tokens → free-text search
        boolean allValues = true;
        StringBuilder free = new StringBuilder();
        for (Token t : tokens) {
            if (t.type != TokenType.VALUE && t.type != TokenType.QUOTED_VALUE) {
                allValues = false;
                break;
            }
            if (free.length() > 0) free.append(' ');
            free.append(t.value);
        }
        if (allValues) {
            return "Find entries containing '" + free + "' in all fields";
        }

        // Unrecognized input
        return "Could not understand the query.";
    }
}