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

        // Extract all field=value conditions from command using regex
        Map<String, String> conditions = extractFieldConditions(command);

        // If no structured command, fallback to free-text search
        if (conditions.isEmpty()) {
            String raw = query.trim().toLowerCase();
            if (raw.isEmpty()) return new ArrayList<>();

            return freeTextSearch(regulationList, Arrays.asList(raw.split("\\s+")));
        }

        List<RegulationData> filtered = new ArrayList<>();
        for (RegulationData r : regulationList) {
            String idStr = String.valueOf(r.getId());
            String nameLower = r.getRegulationName().toLowerCase();
            String contentLower = r.getContent().toLowerCase();
            String categoryLower = CategoryMapper.getCategoryName(r.getCategoryID()).toLowerCase();

            boolean matchAll = true;
            for (Map.Entry<String, String> entry : conditions.entrySet()) {
                String field = entry.getKey();
                String expected = entry.getValue();

                boolean matches = false;
                switch (field) {
                    case "id":
                        matches = idStr.equals(expected);
                        break;
                    case "name":
                        matches = nameLower.contains(expected);
                        break;
                    case "content":
                        matches = contentLower.contains(expected);
                        break;
                    case "category":
                        matches = categoryLower.contains(expected);
                        break;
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

    private static Map<String, String> extractFieldConditions(String command) {
        Map<String, String> map = new HashMap<>();
        Pattern pattern = Pattern.compile("by ([a-z]+) = '([^']+)'");
        Matcher matcher = pattern.matcher(command);

        while (matcher.find()) {
            String field = matcher.group(1).trim();
            String value = matcher.group(2).trim().toLowerCase();
            map.put(field, value);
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
