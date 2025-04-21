package com.example.myapp.query;

import java.util.NoSuchElementException;

/**
 * Streaming tokenizer — call {@link #next()} repeatedly until you get EOF.
 */
public class QueryTokenizer {
    private final String src;
    private int pos;
    public QueryTokenizer(String src) { this.src = src; this.pos = 0; }

    /** Returns the next {@link Token}. */
    public Token next() {
        while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++;
        if (pos >= src.length()) return new Token("", Token.Type.EOF);
        char ch = src.charAt(pos);
        switch (ch) {
            case ':': pos++; return new Token(":", Token.Type.COLON);
            case '>':
                pos++;
                if (peek('=') ) { pos++; return new Token(">=", Token.Type.GE); }
                return new Token(">", Token.Type.GT);
            case '<':
                pos++;
                if (peek('=')) { pos++; return new Token("<=", Token.Type.LE); }
                return new Token("<", Token.Type.LT);
            case '=':
                pos++; return new Token("=", Token.Type.EQ);
        }
        if (Character.isDigit(ch)) {
            int start = pos;
            while (pos < src.length() && Character.isDigit(src.charAt(pos))) pos++;
            return new Token(src.substring(start, pos), Token.Type.INT);
        }
        if (Character.isLetter(ch)) {
            int start = pos;
            while (pos < src.length() && (Character.isLetterOrDigit(src.charAt(pos)) || src.charAt(pos)=='_')) pos++;
            return new Token(src.substring(start, pos).toLowerCase(), Token.Type.FIELD);
        }
        throw new IllegalTokenException(ch, pos);
    }

    private boolean peek(char expected) {
        return pos < src.length() && src.charAt(pos) == expected;
    }
}