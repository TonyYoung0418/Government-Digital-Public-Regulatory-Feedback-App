package com.example.myapp.parser;

import java.util.*;

public class Tokenizer {
    private static final Set<String> GREETINGS = Set.of("hello", "hi", "hey");
    private static final Set<String> NOUNS = Set.of("there", "user", "admin");
    private static final Set<String> COLLECTIONS = Set.of("regulation", "account", "feedback", "user");
    // Enhanced field set with feedback-specific fields
    private static final Set<String> FIELDS = Set.of("id", "name", "content", "email", "category",
            "userid", "regulationid", "user", "regulation");
    private static final Set<String> CONJUNCTIONS = Set.of("and");

    // Support for compound field names
    private static final Map<String, String> COMPOUND_FIELDS = Map.of(
            "user id", "userid",
            "regulation id", "regulationid"
    );

    public List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();

        input = input.trim().toLowerCase();
        boolean insideQuote = false;
        StringBuilder quoted = new StringBuilder();

        // Split by whitespace to get raw tokens
        String[] rawTokens = input.split("\\s+");

        // Process compound fields first
        List<String> processedTokens = new ArrayList<>();

        for (int i = 0; i < rawTokens.length; i++) {
            // Check for compound fields
            if (i < rawTokens.length - 1) {
                String potentialCompound = rawTokens[i] + " " + rawTokens[i + 1];
                if (COMPOUND_FIELDS.containsKey(potentialCompound)) {
                    processedTokens.add(COMPOUND_FIELDS.get(potentialCompound));
                    i++; // Skip the next token as it's part of the compound
                    continue;
                }
            }
            processedTokens.add(rawTokens[i]);
        }

        // Now process the tokens
        for (String raw : processedTokens) {
            if (insideQuote) {
                quoted.append(" ").append(raw);
                if (raw.endsWith("\"")) {
                    insideQuote = false;
                    tokens.add(new Token(TokenType.QUOTED_VALUE, quoted.toString().replace("\"", "").trim()));
                    quoted.setLength(0);
                }
                continue;
            }

            if (raw.startsWith("\"") && !raw.endsWith("\"")) {
                insideQuote = true;
                quoted.append(raw);
                continue;
            }

            String word = raw.replace("\"", "");

            switch (word) {
                case "search":
                    tokens.add(new Token(TokenType.SEARCH, word));
                    break;
                case "find":
                    tokens.add(new Token(TokenType.FIND, word));
                    break;
                case "show":
                    tokens.add(new Token(TokenType.SHOW, word));
                    break;
                case "and":
                    tokens.add(new Token(TokenType.CONJUNCTION, word));
                    break;
                default:
                    if (GREETINGS.contains(word)) {
                        tokens.add(new Token(TokenType.GREET, word));
                    } else if (NOUNS.contains(word)) {
                        tokens.add(new Token(TokenType.NOUN, word));
                    } else if (COLLECTIONS.contains(singularize(word))) {
                        tokens.add(new Token(TokenType.COLLECTION, singularize(word)));
                    } else if (FIELDS.contains(word)) {
                        tokens.add(new Token(TokenType.FIELD, word));
                    } else if (word.matches("[a-zA-Z0-9]+")) {
                        tokens.add(new Token(TokenType.VALUE, word));
                    } else {
                        tokens.add(new Token(TokenType.UNKNOWN, word));
                    }
                    break;
            }
        }

        return tokens;
    }

    private String singularize(String word) {
        return word.endsWith("s") && word.length() > 1 ? word.substring(0, word.length() - 1) : word;
    }
}