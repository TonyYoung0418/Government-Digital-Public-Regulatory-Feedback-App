//package com.example.myapp.search;
//
//import com.example.myapp.model.FeedbackData;
//
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.Comparator;
//import java.util.List;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
///**
// * FeedbackDataSearcher provides a reusable API for parsing user queries
// * and searching a list of FeedbackData according to numeric IDs, advisor IDs,
// * regulation IDs, or free text. Other classes can simply call
// * FeedbackDataSearcher.search(dataList, query).
// */
//public class FeedbackDataSearcher {
//
//    /**
//     * Token types for search queries.
//     */
//    private enum TokenType {
//        ID,            // plain numeric token
//        ADVISOR,       // @number
//        REGULATION,    // #number
//        TEXT           // free text
//    }
//
//    /**
//     * Represents a parsed search token.
//     */
//    private static class SearchToken {
//        TokenType type;
//        String value;
//
//        SearchToken(TokenType type, String value) {
//            this.type = type;
//            this.value = value;
//        }
//    }
//
//    // Regex patterns
//    private static final Pattern P_ADVISOR = Pattern.compile("^@(\\d+)$");
//    private static final Pattern P_REG    = Pattern.compile("^#(\\d+)$");
//    private static final Pattern P_NUM    = Pattern.compile("^\\d+$");
//
//    /**
//     * Tokenize the input query string into a list of SearchToken.
//     * @param input raw user query
//     * @return list of tokens
//     */
//    private static List<SearchToken> tokenize(String input) {
//        List<SearchToken> tokens = new ArrayList<>();
//        if (input == null || input.trim().isEmpty()) {
//            return tokens;
//        }
//        String[] parts = input.trim().split("\\s+");
//        for (String part : parts) {
//            Matcher m;
//            if ((m = P_ADVISOR.matcher(part)).matches()) {
//                tokens.add(new SearchToken(TokenType.ADVISOR, m.group(1)));
//            } else if ((m = P_REG.matcher(part)).matches()) {
//                tokens.add(new SearchToken(TokenType.REGULATION, m.group(1)));
//            } else if (P_NUM.matcher(part).matches()) {
//                tokens.add(new SearchToken(TokenType.ID, part));
//            } else {
//                tokens.add(new SearchToken(TokenType.TEXT, part.toLowerCase()));
//            }
//        }
//        return tokens;
//    }
//
//    /**
//     * Search a list of FeedbackData items based on the user query.
//     * @param dataList list of FeedbackData to search
//     * @param query user input string
//     * @return sorted list of matching FeedbackData
//     */
//    public static List<FeedbackData> searchFeedback(List<FeedbackData> dataList, String query) {
//        List<SearchToken> tokens = tokenize(query);
//        if (tokens.isEmpty()) {
//            return new ArrayList<>(dataList);
//        }
//
//        // Score holder
//        class Score {
//            FeedbackData item;
//            int idMatches;
//            int advisorMatches;
//            int regMatches;
//            int textMatches;
//
//            Score(FeedbackData item) { this.item = item; }
//        }
//
//        List<Score> scored = new ArrayList<>();
//        for (FeedbackData d : dataList) {
//            Score s = new Score(d);
//            for (SearchToken t : tokens) {
//                switch (t.type) {
//                    case ID:
//                        if (String.valueOf(d.getId()).contains(t.value)) {
//                            s.idMatches++;
//                        }
//                        if (String.valueOf(d.getAdvisor_id()).contains(t.value)) {
//                            s.advisorMatches++;
//                        }
//                        if (String.valueOf(d.getRegulation_id()).contains(t.value)) {
//                            s.regMatches++;
//                        }
//                        break;
//                    case ADVISOR:
//                        if (String.valueOf(d.getAdvisor_id()).contains(t.value)) {
//                            s.advisorMatches++;
//                        }
//                        break;
//                    case REGULATION:
//                        if (String.valueOf(d.getRegulation_id()).contains(t.value)) {
//                            s.regMatches++;
//                        }
//                        break;
//                    case TEXT:
//                        if (d.getFeedback().toLowerCase().contains(t.value)) {
//                            s.textMatches++;
//                        }
//                        break;
//                }
//            }
//            if (s.idMatches + s.advisorMatches + s.regMatches + s.textMatches > 0) {
//                scored.add(s);
//            }
//        }
//
//        // Sort by priority: ID, Advisor, Regulation, Text
//        Collections.sort(scored, new Comparator<Score>() {
//            @Override
//            public int compare(Score a, Score b) {
//                if (b.idMatches != a.idMatches) return b.idMatches - a.idMatches;
//                if (b.advisorMatches != a.advisorMatches) return b.advisorMatches - a.advisorMatches;
//                if (b.regMatches != a.regMatches) return b.regMatches - a.regMatches;
//                if (b.textMatches != a.textMatches) return b.textMatches - a.textMatches;
//                return Integer.compare(a.item.getId(), b.item.getId());
//            }
//        });
//
//        List<FeedbackData> results = new ArrayList<>();
//        for (Score s : scored) results.add(s.item);
//        return results;
//    }
//}

package com.example.myapp.search;

import com.example.myapp.model.FeedbackData;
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
    public static List<FeedbackData> searchFeedback(List<FeedbackData> dataList, String query) {
        List<Token> tokens = tokenizer.tokenize(query);
        String command = parser.parse(tokens);

        List<FeedbackData> results = new ArrayList<>();
        String value = extractValue(command);

        for (FeedbackData d : dataList) {
            if (command.contains("by id") && fuzzyMatch(String.valueOf(d.getId()), value)) {
                results.add(d);
            } else if (command.contains("by advisor") && fuzzyMatch(String.valueOf(d.getAdvisor_id()), value)) {
                results.add(d);
            } else if (command.contains("by regulation") && fuzzyMatch(String.valueOf(d.getRegulation_id()), value)) {
                results.add(d);
            } else if (command.contains("containing") && fuzzyMatch(d.getFeedback().toLowerCase(), value)) {
                results.add(d);
            } else if (command.contains("show all")) {
                results.add(d);
            }
        }

        Collections.sort(results, new Comparator<FeedbackData>() {
            @Override
            public int compare(FeedbackData a, FeedbackData b) {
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


