package com.example.myapp.search;

import com.example.myapp.model.RegulationData;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;
import com.example.myapp.util.CategoryMapper;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegulationDataSearcher {
    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    public static List<RegulationData> searchRegulations(List<RegulationData> regulationList, String query) {
        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens).toLowerCase();

        if (command.startsWith("show all")) {
            return new ArrayList<>(regulationList);
        }

        Map<String, List<String>> conditions = extractFieldConditions(command);

        if (conditions.isEmpty()) {
            String raw = query.trim().toLowerCase();
            if (raw.isEmpty()) return new ArrayList<>();
            return freeTextSearch(regulationList, Arrays.asList(raw.split("\\s+")));
        }

        List<RegulationData> filtered = new ArrayList<>();
        for (RegulationData r : regulationList) {
            boolean matchAll = true;

            for (Map.Entry<String, List<String>> entry : conditions.entrySet()) {
                String field = entry.getKey();
                List<String> expectedValues = entry.getValue();

                boolean matches = false;
                for (String expected : expectedValues) {
                    expected = expected.toLowerCase();

                    switch (field) {
                        case "id":
                            matches |= String.valueOf(r.getId()).equals(expected);
                            break;
                        case "name":
                            matches |= r.getRegulationName().toLowerCase().contains(expected);
                            break;
                        case "content":
                            matches |= r.getContent().toLowerCase().contains(expected);
                            break;
                        case "category":
                            matches |= CategoryMapper.getCategoryName(r.getCategoryID()).toLowerCase().contains(expected);
                            break;
                    }
                    if (matches) break;
                }

                if (!matches) {
                    matchAll = false;
                    break;
                }
            }

            if (matchAll) {
                filtered.add(r);
            }
        }

        return filtered;
    }

    private static Map<String, List<String>> extractFieldConditions(String cmd) {
        Map<String, List<String>> map = new HashMap<>();
        Pattern pattern = Pattern.compile("by ([a-z]+) = '([^']+)'", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(cmd);

        while (matcher.find()) {
            String field = matcher.group(1).toLowerCase();
            String[] values = matcher.group(2).split("\\s+or\\s+");

            for (String value : values) {
                map.computeIfAbsent(field, k -> new ArrayList<>()).add(value.trim());
            }
        }

        return map;
    }

    private static List<RegulationData> freeTextSearch(List<RegulationData> data, List<String> values) {
        List<RegulationData> result = new ArrayList<>();
        for (RegulationData r : data) {
            String idStr = String.valueOf(r.getId());
            String nameLower = r.getRegulationName().toLowerCase();
            String contentLower = r.getContent().toLowerCase();
            String categoryLower = CategoryMapper.getCategoryName(r.getCategoryID()).toLowerCase();

            for (String val : values) {
                if (idStr.contains(val) ||
                        nameLower.contains(val) ||
                        contentLower.contains(val) ||
                        categoryLower.contains(val)) {
                    result.add(r);
                    break;
                }
            }
        }
        return result;
    }
}