package com.example.myapp.query;

/** A single lexical token produced by {@link QueryTokenizer}. */
public class Token {
    public enum Type { FIELD, COLON, GT, LT, GE, LE, EQ, STRING, INT, EOF }

    private final String lexeme;
    private final Type type;

    public Token(String lexeme, Type type) {
        this.lexeme = lexeme;
        this.type = type;
    }
    public String getLexeme() { return lexeme; }
    public Type getType() { return type; }
    public String toString() { return type + "('" + lexeme + "')"; }
}