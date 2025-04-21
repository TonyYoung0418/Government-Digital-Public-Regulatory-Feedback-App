package com.example.myapp.query;

import com.example.myapp.model.DataItem;
public interface Predicate {
    boolean test(DataItem item);
}

    class AndPredicate implements Predicate {
        private final Predicate left, right;
        AndPredicate(Predicate l, Predicate r) { this.left = l; this.right = r; }
        @Override public boolean test(DataItem item) { return left.test(item) && right.test(item); }
}

    class StringPredicate implements Predicate {
        public enum Field { NAME, CATEGORY }
        private final Field field; private final String needle;
        StringPredicate(Field f, String n) { field = f; needle = n.toLowerCase(); }
        @Override public boolean test(DataItem item) {
            String hay = (field==Field.NAME ? item.getName() : item.getCategory()).toLowerCase();
            return hay.contains(needle);
        }
    }

    class OrPredicate implements Predicate {
        private final Predicate left, right;
        OrPredicate(Predicate l, Predicate r) {
            this.left = l;
            this.right = r;
        }
    @Override public boolean test(DataItem item) {
        return left.test(item) || right.test(item);
    }
}

