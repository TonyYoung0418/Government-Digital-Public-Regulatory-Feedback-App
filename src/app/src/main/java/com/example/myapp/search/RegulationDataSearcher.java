package com.example.myapp.search;

import com.example.myapp.model.RegulationData;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;
import com.example.myapp.util.CategoryMapper;

import java.util.ArrayList;
import java.util.List;

public class RegulationDataSearcher {
    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    public static List<RegulationData> searchRegulations(List<RegulationData> regulationList, String query) {
        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens);
        String value = extractValue(command);

        List<RegulationData> filteredList = new ArrayList<>();
        for (RegulationData r : regulationList) {
            String categoryName = CategoryMapper.getCategoryName(r.getCategoryID()).toLowerCase();

            if (command.contains("by name") && fuzzyMatch(r.getRegulationName().toLowerCase(), value)) {
                filteredList.add(r);
            } else if (command.contains("by id") && fuzzyMatch(String.valueOf(r.getId()), value)) {
                filteredList.add(r);
            } else if (command.contains("by category") && fuzzyMatch(categoryName, value)) {
                filteredList.add(r);
            } else if (command.contains("containing") &&
                    (r.getRegulationName().toLowerCase().contains(value)
                            || r.getContent().toLowerCase().contains(value)
                            || categoryName.contains(value))) {
                filteredList.add(r);
            } else if (command.contains("show all")) {
                filteredList.add(r);
            }
        }

        return filteredList;
    }

    private static String extractValue(String command) {
        int idx = command.indexOf("='");
        if (idx != -1) {
            return command.substring(idx + 2, command.length() - 1).toLowerCase();
        } else if (command.contains("containing '") && command.endsWith("'")) {
            return command.substring(command.indexOf("containing '") + 11, command.length() - 1).toLowerCase();
        }
        return "";
    }

    private static boolean fuzzyMatch(String source, String query) {
        return source.contains(query) || query.contains(source);
    }
}
