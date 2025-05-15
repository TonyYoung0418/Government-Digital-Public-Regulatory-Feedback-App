package com.example.myapp.parser;

/**
 * Represents a single token with a type and value.
 * Used by the tokenizer to label different parts of a user's input.
 *
 * Author: Yijia Wang (u7952272)
 */
public class Token {
    public final TokenType type;
    public final String value;

    /**
     * Constructs a Token object.
     *
     * @param type  the type of token (e.g., FIELD, VALUE, OPERATOR)
     * @param value the raw string value associated with the token
     */
    public Token(TokenType type, String value) {
        this.type = type;
        this.value = value;
    }

    /**
     * Returns a string representation of the token.
     * Useful for debugging or logging purposes.
     *
     * @return a formatted string like: Token(FIELD, 'name')
     */
    @Override
    public String toString() {
        return "Token(" + type + ", '" + value + "')";
    }
}