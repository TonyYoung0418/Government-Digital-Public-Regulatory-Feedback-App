package com.example.myapp.parser;

import java.util.*;

/**
 * Converts raw input text into a list of Token objects based on known keywords and patterns.
 *
 * Author: Yijia Wang (u7952272)
 */
public class Tokenizer {
    private static final Set<String> GREETINGS = Set.of("hello", "hi", "hey");
    private static final Set<String> NOUNS = Set.of("there", "user", "admin");
    private static final Set<String> COLLECTIONS = Set.of("regulation", "account", "feedback", "user");
    // Fields should exclude collection names
    private static final Set<String> FIELDS = Set.of(
            "id", "name", "content", "email", "category",
            "userid", "regulationid"
    );
    private static final Set<String> CONJUNCTIONS = Set.of("and", "or");

    // Only keep regulation id as compound field; remove user id to preserve collection
    private static final Map<String, String> COMPOUND_FIELDS = Map.of(
            "regulation id", "regusearlationid"
    );

    /**
     * Tokenizes the input string into logical units (tokens) for parsing.
     * Handles:
     * - quoted strings (multi-word values)
     * - compound fields (e.g., "regulation id")
     * - standard keywords and identifiers
     *
     * @param input the raw user query string (e.g., "search regulation by id = '20001'")
     * @return a list of Token objects representing parsed elements of the input
     */
    public List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();

        // normalize & split (support both single and double quotes)
        input = input.trim().toLowerCase();
        boolean insideQuote = false;
        List<String> rawTokens = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (c == '\'' || c == '"') {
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

        // merge only regulation id
        List<String> processedTokens = new ArrayList<>();
        for (int i = 0; i < rawTokens.size(); i++) {
            String t = rawTokens.get(i);
            if (i + 1 < rawTokens.size()) {
                String two = t + " " + rawTokens.get(i + 1);
                if (COMPOUND_FIELDS.containsKey(two)) {
                    processedTokens.add(COMPOUND_FIELDS.get(two));
                    i++; // skip next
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
                    } else if (word.matches("\"[^\"]*\"")) {
                        // double-quoted
                        tokens.add(new Token(TokenType.QUOTED_VALUE, word.substring(1, word.length() - 1)));
                    } else if (word.matches("'[^']*'")) {
                        // single-quoted
                        tokens.add(new Token(TokenType.QUOTED_VALUE, word.substring(1, word.length() - 1)));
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
        return (word.endsWith("s") && word.length() > 1)
                ? word.substring(0, word.length() - 1)
                : word;
    }
}