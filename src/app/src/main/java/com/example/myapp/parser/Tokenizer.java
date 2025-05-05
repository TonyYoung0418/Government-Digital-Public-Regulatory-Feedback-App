package com.example.myapp.parser;

import java.util.*;

public class Tokenizer {
    private static final Set<String> GREETINGS = Set.of("hello", "hi", "hey");
    private static final Set<String> NOUNS = Set.of("there", "user", "admin");
    private static final Set<String> COLLECTIONS = Set.of("regulation", "regulations", "account", "accounts", "feedback");
    private static final Set<String> FIELDS = Set.of("id", "name", "content", "email", "category");

    public List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        String[] words = input.trim().toLowerCase().split("\\s+");

        for (String word : words) {
            if (word.equals("search")) {
                tokens.add(new Token(TokenType.SEARCH, word));
            } else if (word.equals("find")) {
                tokens.add(new Token(TokenType.FIND, word));
            } else if (word.equals("show")) {
                tokens.add(new Token(TokenType.SHOW, word));
            } else if (GREETINGS.contains(word)) {
                tokens.add(new Token(TokenType.GREET, word));
            } else if (NOUNS.contains(word)) {
                tokens.add(new Token(TokenType.NOUN, word));
            } else if (COLLECTIONS.contains(word)) {
                tokens.add(new Token(TokenType.COLLECTION, word));
            } else if (FIELDS.contains(word)) {
                tokens.add(new Token(TokenType.FIELD, word));
            } else if (word.matches("[a-zA-Z0-9]+")) {
                tokens.add(new Token(TokenType.VALUE, word));
            } else {
                tokens.add(new Token(TokenType.UNKNOWN, word));
            }
        }
        return tokens;
    }
}
