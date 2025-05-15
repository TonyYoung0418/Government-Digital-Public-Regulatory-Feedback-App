package com.example.myapp.parser;

/**
 * Enum representing the types of tokens that can appear in user queries.
 *
 * Author: Yijia Wang (u7952272)
 */
public enum TokenType {
    SEARCH,         // e.g. "search"
    FIND,           // e.g. "find"
    SHOW,           // e.g. "show"
    GREET,          // e.g. "hi", "hello"
    NOUN,           // e.g. "admin", "user"

    COLLECTION,     // e.g. "user", "regulation"
    FIELD,          // e.g. "id", "name", "content"
    VALUE,          // general unquoted values
    QUOTED_VALUE,   // string inside quotes
    UNKNOWN,        // unrecognized
    CONJUNCTION     // "and", "or"
}