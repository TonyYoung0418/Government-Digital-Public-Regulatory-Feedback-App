package com.example.myapp.unitTest;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.TokenType;
import com.example.myapp.parser.Tokenizer;

import java.util.List;

/**
 * ParserTest
 * ------------
 * This test class verifies the correctness of the Parser and Tokenizer
 * implementations. It covers:
 *  - Greeting detection
 *  - "Show all" commands
 *  - Single- and multi-field search parsing (including quoted values)
 *  - AND/OR logic handling
 *  - Find and fallback behaviors (numeric and textual)
 *  - Case insensitivity
 *
 *  Author: Yijia Wang (u7952272)
 */
public class ParserTest {

    private Tokenizer tokenizer;
    private Parser    parser;

    /**
     * Initialize a fresh Tokenizer and Parser before each test.
     */
    @Before
    public void setUp() {
        tokenizer = new Tokenizer();
        parser    = new Parser();
    }

    // ---------- Tokenizer Tests ----------

    /**
     * Verify that greetings are tokenized into a GREET followed by a NOUN.
     */
    @Test
    public void testTokenizerGreeting() {
        List<Token> tokens = tokenizer.tokenize("Hi Admin");
        assertEquals(2, tokens.size());
        assertEquals(TokenType.GREET, tokens.get(0).type);
        assertEquals("hi", tokens.get(0).value);
        assertEquals(TokenType.NOUN,  tokens.get(1).type);
        assertEquals("admin", tokens.get(1).value);
    }

    /**
     * Ensure plural collection names are singularized correctly.
     */
    @Test
    public void testTokenizerCollectionSingularization() {
        List<Token> tokens = tokenizer.tokenize("Regulations");
        assertEquals(1, tokens.size());
        assertEquals(TokenType.COLLECTION, tokens.get(0).type);
        assertEquals("regulation",    tokens.get(0).value);
    }

    /**
     * Confirm that quoted strings produce a single QUOTED_VALUE token.
     */
    @Test
    public void testTokenizerQuotedValue() {
        List<Token> tokens = tokenizer.tokenize("search user name 'John Doe'");
        assertTrue(tokens.stream().anyMatch(
                t -> t.type == TokenType.QUOTED_VALUE && t.value.equals("john doe")
        ));
    }

    // ---------- Parser Tests ----------

    /**
     * Greeting inputs should be recognized by the parser.
     */
    @Test
    public void testParserGreeting() {
        String result = parser.parse(tokenizer.tokenize("hello user"));
        assertEquals("Greeting detected.", result);
    }

    /**
     * "show all" should map to the correct parser output (case-insensitive).
     */
    @Test
    public void testParserShowAll() {
        assertEquals("Show all records.", parser.parse(tokenizer.tokenize("show all")));
        assertEquals("Show all records.", parser.parse(tokenizer.tokenize("SHOW ALL")));
    }

    /**
     * Single-field search (ID) should produce the expected command string.
     */
    @Test
    public void testParserSearchSingleField() {
        String res = parser.parse(tokenizer.tokenize("search users by id 12345"));
        assertEquals("Search in user by id = '12345'", res);
    }

    /**
     * Parser should accept a manually-constructed QUOTED_VALUE token.
     */
    @Test
    public void testParserWithManualQuotedValueToken() {
        List<Token> tokens = List.of(
                new Token(TokenType.SEARCH,     "search"),
                new Token(TokenType.COLLECTION, "user"),
                new Token(TokenType.FIELD,      "name"),
                new Token(TokenType.QUOTED_VALUE, "alice smith")
        );
        String result = parser.parse(tokens);
        assertEquals("Search in user by name = 'alice smith'", result);
    }

    /**
     * Unquoted multi-word values should be combined correctly.
     */
    @Test
    public void testParserSearchMultiWordUnquoted() {
        String res = parser.parse(tokenizer.tokenize("search users by name James Williams"));
        assertEquals("Search in user by name = 'james williams'", res);
    }

    /**
     * AND logic between two field clauses.
     */
    @Test
    public void testParserSearchAnd() {
        String res = parser.parse(tokenizer.tokenize("search users by name Alice and id 1001"));
        assertEquals("Search in user by name = 'alice' and by id = '1001'", res);
    }

    /**
     * OR logic between two field clauses.
     */
    @Test
    public void testParserSearchOr() {
        String res = parser.parse(tokenizer.tokenize("search users by id 1 or name Bob"));
        assertEquals("Search in user by id = '1' or by name = 'bob'", res);
    }

    /**
     * "find" should wrap all following terms into a free-text search.
     */
    @Test
    public void testParserFindFallback() {
        String res = parser.parse(tokenizer.tokenize("find urgent update"));
        assertEquals("Find entries containing 'urgent update' in all fields", res);
    }

    /**
     * Numeric-only input should map to an ID search fallback.
     */
    @Test
    public void testParserNumericFallback() {
        String res = parser.parse(tokenizer.tokenize("98765"));
        assertEquals("Search in user by id = '98765'", res);
    }

    /**
     * Single-term free-text fallback.
     */
    @Test
    public void testParserTextualFallbackSingle() {
        String res = parser.parse(tokenizer.tokenize("foobar"));
        assertEquals("Find entries containing 'foobar' in all fields", res);
    }

    /**
     * Multi-term free-text fallback.
     */
    @Test
    public void testParserTextualFallbackMultiple() {
        String res = parser.parse(tokenizer.tokenize("foo bar baz"));
        assertEquals("Find entries containing 'foo bar baz' in all fields", res);
    }

    /**
     * Unrecognized input should result in an error message.
     */
    @Test
    public void testParserUnrecognized() {
        String res = parser.parse(tokenizer.tokenize("search foo & bar"));
        assertEquals("Could not understand the query.", res);
    }

    /**
     * Parser should handle mixed-case commands uniformly.
     */
    @Test
    public void testParserCaseInsensitive() {
        String res = parser.parse(tokenizer.tokenize("SeArCh USers BY ID 42"));
        assertEquals("Search in user by id = '42'", res);
    }

    /**
     * Double-quoted values should be recognized and processed correctly.
     */
    @Test
    public void testParserDoubleQuotedValue() {
        String res = parser.parse(tokenizer.tokenize("search regulation by category \"public health\""));
        assertEquals("Search in regulation by category = 'public health'", res);
    }
}