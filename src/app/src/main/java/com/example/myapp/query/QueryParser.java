package com.example.myapp.query;

import static com.example.myapp.query.Token.Type.*;

public class QueryParser {
    private final QueryTokenizer tk;
    private Token lookahead;

    private QueryParser(String text) {
        this.tk = new QueryTokenizer(text);
        this.lookahead = tk.next();
    }

    public static Predicate parse(String text) {
        QueryParser p = new QueryParser(text);
        Predicate pred = p.parseSequence();
        if (p.lookahead.getType() != EOF) throw new IllegalProductionException("Trailing tokens");
        return pred;
    }
    private Predicate parseSequence() {
        Predicate result = parseClause();
        while (lookahead.getType() != EOF) {
            Predicate rhs = parseClause();
            result = new AndPredicate(result, rhs);
        }
        return result;
    }
    private Predicate parseClause() {
        if (lookahead.getType() == FIELD) {
            String fieldName = consume(FIELD).getLexeme();
            if (lookahead.getType() == COLON) {
                consume(COLON);
                if (fieldName.equals("id") && isOp(lookahead)) {
                }
                return parseFieldValue(fieldName);
            }
            if (isOp(lookahead)) {
                Token opTok = consume(lookahead.getType());
                Token intTok = consume(INT);
                return buildIdPredicate(fieldName, opTok, intTok);
            }
            return makeGenericTextPredicate(fieldName);
        }
        if (isOp(lookahead)) {
            Token opTok = consume(lookahead.getType());
            Token intTok = consume(INT);
            return buildIdPredicate("id", opTok, intTok);
        }
        Token word = consume(STRING);
        return new StringPredicate(StringPredicate.Field.NAME, word.getLexeme());
    }

    private Predicate parseFieldValue(String fieldName) {
        if (fieldName.equals("id")) {
            Token val = consume(INT);
            return new IdPredicate(IdPredicate.Op.EQ, Integer.parseInt(val.getLexeme()));
        }
        Token valTok = consumeUntilWhitespace();
        if (fieldName.equals("name")) {
            return new StringPredicate(StringPredicate.Field.NAME, valTok.getLexeme());
        } else if (fieldName.equals("category")) {
            return new StringPredicate(StringPredicate.Field.CATEGORY, valTok.getLexeme());
        }
        throw new IllegalProductionException("Unknown field: " + fieldName);
    }

    private boolean isOp(Token t) {
        return t.getType()==GT||t.getType()==GE||t.getType()==LT||t.getType()==LE||t.getType()==EQ;
    }

    private Predicate buildIdPredicate(String fieldName, Token opTok, Token intTok) {
        if (!fieldName.equals("id")) throw new IllegalProductionException("Comparison only allowed on id");
        IdPredicate.Op op;
        switch (opTok.getType()) {
            case GT: op = IdPredicate.Op.GT; break;
            case GE: op = IdPredicate.Op.GE; break;
            case LT: op = IdPredicate.Op.LT; break;
            case LE: op = IdPredicate.Op.LE; break;
            case EQ: op = IdPredicate.Op.EQ; break;
            default: throw new IllegalProductionException("Bad operator");
        }
        int val = Integer.parseInt(intTok.getLexeme());
        return new IdPredicate(op, val);
    }

    private Predicate makeGenericTextPredicate(String text) {
        return new OrPredicate(
                new StringPredicate(StringPredicate.Field.NAME, text),
                new StringPredicate(StringPredicate.Field.CATEGORY, text));
    }

    private Token consume(Token.Type expected) {
        if (lookahead.getType()!=expected)
            throw new IllegalProductionException("Expected " + expected + " but got " + lookahead.getType());
        Token current = lookahead;
        lookahead = tk.next();
        return current;
    }
    private Token consumeUntilWhitespace() {
        StringBuilder sb = new StringBuilder();
        while (lookahead.getType()!=EOF && lookahead.getType()!=FIELD && !isOp(lookahead)) {
            sb.append(lookahead.getLexeme());
            lookahead = tk.next();
        }
        return new Token(sb.toString().trim(), STRING);
    }
}