package com.example.myapp.search;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * FeedbackDataSearcher provides a reusable API for parsing user queries
 * and searching a list of FeedbackData according to parsed grammar using
 * Tokenizer and Parser classes.
 */
public class FeedbackDataSearcher {

    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    /**
     * Search a list of FeedbackData items based on the user query.
     * @param dataList list of FeedbackData to search
     * @param query user input string
     * @return sorted list of matching FeedbackData
     */
    public static List<FeedbackData1> searchFeedback(List<FeedbackData1> dataList, String query) {
        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens);

        List<FeedbackData1> results = new ArrayList<>();
        String value = extractValue(command);

        for (FeedbackData1 d : dataList) {
            if (command.contains("by id") && fuzzyMatch(String.valueOf(d.getId()), value)) {
                results.add(d);
            } else if (command.contains("by advisor") && fuzzyMatch(String.valueOf(d.getUserID()), value)) {
                results.add(d);
            } else if (command.contains("by regulation") && fuzzyMatch(String.valueOf(d.getRegulation()), value)) {
                results.add(d);
            } else if (command.contains("containing") && fuzzyMatch(d.getContent().toLowerCase(), value)) {
                results.add(d);
            } else if (command.contains("show all")) {
                results.add(d);
            }
        }

        Collections.sort(results, new Comparator<FeedbackData1>() {
            @Override
            public int compare(FeedbackData1 a, FeedbackData1 b) {
                return Integer.compare(a.getId(), b.getId());
            }
        });

        return results;
    }

    private static String extractValue(String command) {
        int idx = command.indexOf("='");
        if (idx != -1) {
            return command.substring(idx + 2, command.length() - 1).toLowerCase();
        } else if (command.contains("containing '")) {
            return command.substring(command.indexOf("containing '") + 11, command.length() - 1).toLowerCase();
        }
        return "";
    }

    private static boolean fuzzyMatch(String source, String query) {
        return source.toLowerCase().contains(query.toLowerCase()) || query.toLowerCase().contains(source.toLowerCase());
    }
}


