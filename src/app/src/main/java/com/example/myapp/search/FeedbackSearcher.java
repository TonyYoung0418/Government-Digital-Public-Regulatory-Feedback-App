package com.example.myapp.search;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.parser.Parser;
import com.example.myapp.parser.Token;
import com.example.myapp.parser.Tokenizer;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FeedbackSearcher {
    private static final Tokenizer tokenizer = new Tokenizer();
    private static final Parser parser = new Parser();

    public static List<FeedbackData1> searchFeedback(List<FeedbackData1> feedbackList, String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(feedbackList);
        }

        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens).toLowerCase();

        if (command.startsWith("show all")) {
            return new ArrayList<>(feedbackList);
        }

        Map<String, List<String>> conditions = extractFieldConditions(command);

        if (conditions.isEmpty() && command.contains("find entries containing")) {
            String searchValue = extractFindValue(command);
            if (searchValue != null) {
                return freeTextSearch(feedbackList, Arrays.asList(searchValue.split("\\s+")));
            }
        }

        if (conditions.isEmpty() && query.trim().matches("\\d+")) {
            String idStr = query.trim();
            List<FeedbackData1> result = new ArrayList<>();
            for (FeedbackData1 feedback : feedbackList) {
                if (String.valueOf(feedback.getId()).equals(idStr)) {
                    result.add(feedback);
                }
            }
            return result;
        }

        if (!conditions.isEmpty()) {
            List<FeedbackData1> filtered = new ArrayList<>();
            for (FeedbackData1 feedback : feedbackList) {
                boolean matchAll = true;
                for (Map.Entry<String, List<String>> entry : conditions.entrySet()) {
                    String field = entry.getKey();
                    List<String> expectedValues = entry.getValue();

                    boolean matches = false;
                    for (String expected : expectedValues) {
                        expected = expected.toLowerCase();
                        switch (field) {
                            case "id":
                                matches |= String.valueOf(feedback.getId()).equals(expected);
                                break;
                            case "content":
                                matches |= feedback.getContent().toLowerCase().contains(expected);
                                break;
                            case "userid":
                            case "user":
                                matches |= String.valueOf(feedback.getUserID()).equals(expected);
                                break;
                            case "regulationid":
                            case "regulation":
                                matches |= String.valueOf(feedback.getRegulation()).equals(expected);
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
                    filtered.add(feedback);
                }
            }

            return filtered;
        }

        return freeTextSearch(feedbackList, Arrays.asList(query.toLowerCase().split("\\s+")));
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

    private static String extractFindValue(String command) {
        Pattern pattern = Pattern.compile("find entries containing '([^']+)'");
        Matcher matcher = pattern.matcher(command);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    private static List<FeedbackData1> freeTextSearch(List<FeedbackData1> data, List<String> values) {
        List<FeedbackData1> result = new ArrayList<>();
        for (FeedbackData1 feedback : data) {
            String idStr = String.valueOf(feedback.getId());
            String contentLower = feedback.getContent().toLowerCase();
            String userIdStr = String.valueOf(feedback.getUserID());
            String regulationIdStr = String.valueOf(feedback.getRegulation());

            for (String val : values) {
                if (idStr.contains(val) ||
                        contentLower.contains(val) ||
                        userIdStr.contains(val) ||
                        regulationIdStr.contains(val)) {
                    result.add(feedback);
                    break;
                }
            }
        }
        return result;
    }
}