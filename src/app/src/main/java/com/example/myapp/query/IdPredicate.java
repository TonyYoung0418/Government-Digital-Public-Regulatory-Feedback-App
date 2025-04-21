package com.example.myapp.query;

import com.example.myapp.model.DataItem;

public class IdPredicate implements Predicate {
        public enum Op { EQ, GT, GE, LT, LE }
        private final int value;
        private final Op op;
        public IdPredicate(Op op, int value) { this.op = op; this.value = value; }
        public int getValue() { return value; }
        public boolean isEquality() { return op == Op.EQ; }
        @Override public boolean test(DataItem item) {
            int id = item.getId();
            switch (op) {
                case EQ: return id == value;
                case GT: return id > value;
                case GE: return id >= value;
                case LT: return id < value;
                case LE: return id <= value;
            }
            return false;
        }
    }
