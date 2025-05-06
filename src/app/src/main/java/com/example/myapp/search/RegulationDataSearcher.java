package com.example.myapp.search;

import com.example.myapp.model.RegulationData;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;
import com.example.myapp.util.CategoryMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RegulationDataSearcher {
    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser    parser    = new Parser();

    public static List<RegulationData> searchRegulations(
            List<RegulationData> regulationList,
            String query
    ) {
        // 1) Tokenize & parse, then lowercase the command so .contains() is case-insensitive.
        List<Token> tokens  = tokenizer.tokenize(query);
        String      command = parser.parse(tokens).toLowerCase();

        // 2) Try to pull quoted/extracted values out of the parse output:
        List<String> values = extractValues(command);

        // 3) If parser gave us nothing quoted (free-text mode), split raw query:
        if (values.isEmpty()) {
            String raw = query.trim().toLowerCase();
            if (raw.isEmpty()) {
                return new ArrayList<>();
            }
            values = Arrays.asList(raw.split("\\s+"));
        }

        // 4) Filter each RegulationData against those tokens:
        List<RegulationData> filtered = new ArrayList<>();
        for (RegulationData r : regulationList) {
            String idStr        = String.valueOf(r.getId());
            String nameLower    = r.getRegulationName().toLowerCase();
            String contentLower = r.getContent().toLowerCase();
            String categoryLower= CategoryMapper.getCategoryName(r.getCategoryID())
                    .toLowerCase();

            boolean matched = false;
            for (String val : values) {
                // 4a) Explicit field searches:
                if (command.contains("by id") &&
                        idStr.contains(val)) {
                    matched = true;

                } else if (command.contains("by name") &&
                        nameLower.contains(val)) {
                    matched = true;

                } else if (command.contains("by category") &&
                        categoryLower.contains(val)) {
                    matched = true;

                } else if (command.contains("containing") &&
                        (nameLower.contains(val)
                                || contentLower.contains(val)
                                || categoryLower.contains(val))) {
                    matched = true;

                } else if (command.contains("show all")) {
                    matched = true;

                } else {
                    // 4b) Free-text fallback: match ANY field
                    if (idStr.contains(val)
                            || nameLower.contains(val)
                            || contentLower.contains(val)
                            || categoryLower.contains(val)) {
                        matched = true;
                    }
                }

                if (matched) {
                    filtered.add(r);
                    break;
                }
            }
        }

        return filtered;
    }

    /**
     * If parser.parse() produced a "... = '...'" or "containing '...'" clause,
     * this will extract whatever was between the first & last single‐quote,
     * split on spaces, lowercase, and return a List.
     * Otherwise returns empty.
     */
    private static List<String> extractValues(String command) {
        if (command == null) return List.of();

        int first = command.indexOf('\'');
        int last  = command.lastIndexOf('\'');
        if (first >= 0 && last > first) {
            String inside = command.substring(first+1, last)
                    .trim()
                    .toLowerCase();
            if (!inside.isEmpty()) {
                return Arrays.asList(inside.split("\\s+"));
            }
        }
        return List.of();
    }
}