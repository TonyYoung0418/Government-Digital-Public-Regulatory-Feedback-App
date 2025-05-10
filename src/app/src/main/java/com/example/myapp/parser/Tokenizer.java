package com.example.myapp.parser;

import java.util.*;

public class Tokenizer {
    private static final Set<String> GREETINGS = Set.of("hello", "hi", "hey");
    private static final Set<String> NOUNS = Set.of("there", "user", "admin");
    private static final Set<String> COLLECTIONS = Set.of("regulation", "account", "feedback", "user");
    // Enhanced field set with feedback-specific fields
    private static final Set<String> FIELDS = Set.of(
            "id", "name", "content", "email", "category",
            "userid", "regulationid", "user", "regulation"
    );
    private static final Set<String> CONJUNCTIONS = Set.of("and", "or");

    // Support for compound field names
    private static final Map<String, String> COMPOUND_FIELDS = Map.of(
            "user id",       "userid",
            "regulation id", "regulationid"
    );

    public List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();

        // normalize & split
        input = input.trim().toLowerCase();
        boolean insideQuote = false;
        List<String> rawTokens = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (c == '\'') {
                insideQuote = !insideQuote;
                cur.append(c);
            } else if (Character.isWhitespace(c) && !insideQuote) {
                if (cur.length() > 0) {
                    rawTokens.add(cur.toString());
                    cur.setLength(0);
                }
            } else {
                cur.append(c);
            }
        }
        if (cur.length() > 0) rawTokens.add(cur.toString());

        // merge compound fields (e.g. "user id" → "userid")
        List<String> processedTokens = new ArrayList<>();
        for (int i = 0; i < rawTokens.size(); i++) {
            String t = rawTokens.get(i);
            if (i + 1 < rawTokens.size()) {
                String two = t + " " + rawTokens.get(i + 1);
                if (COMPOUND_FIELDS.containsKey(two)) {
                    processedTokens.add(COMPOUND_FIELDS.get(two));
                    i++;
                    continue;
                }
            }
            processedTokens.add(t);
        }

        // actual token creation
        for (String word : processedTokens) {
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
                // handle both "and" and "or" as conjunctions
                case "and":
                case "or":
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
                    } else if (word.matches("[a-zA-Z0-9]+") ||
                            word.matches("'[^']*'")) {
                        tokens.add(new Token(TokenType.VALUE, word.replace("'", "")));
                    } else {
                        tokens.add(new Token(TokenType.UNKNOWN, word));
                    }
                    break;
            }
        }

        return tokens;
    }

    private String singularize(String word) {
        return (word.endsWith("s") && word.length() > 1)
                ? word.substring(0, word.length() - 1)
                : word;
    }
}