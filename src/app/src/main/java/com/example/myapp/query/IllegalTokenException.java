package com.example.myapp.query;
public class IllegalTokenException extends RuntimeException {
    public IllegalTokenException(char c, int pos) {
        super("Illegal character '" + c + "' at position " + pos);
    }
}
