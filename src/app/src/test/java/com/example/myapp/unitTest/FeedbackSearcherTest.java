package com.example.myapp.unitTest;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.search.FeedbackSearcher;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Tests for FeedbackSearcher
 *
 * Author: Yijia Wang (u7952272)
 */
public class FeedbackSearcherTest {

    private List<FeedbackData1> feedbackList;

    /**
     * Prepare three feedback entries with distinct ids, regulationIds, contents and userIds.
     */
    @Before
    public void setUp() {
        feedbackList = Arrays.asList(
                new FeedbackData1(1, 20001, "Great service",     true,  null, 101),
                new FeedbackData1(2, 20002, "Needs improvement", false, null, 102),
                new FeedbackData1(3, 20001, "Very helpful",      true,  null, 101)
        );
    }

    /**
     * show all → returns every entry.
     */
    @Test
    public void testShowAllFeedback() {
        List<FeedbackData1> result = FeedbackSearcher.searchFeedback(feedbackList, "show all");
        assertEquals(3, result.size());
    }

    /**
     * Filter by feedback id.
     */
    @Test
    public void testSearchById() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "search feedback by id '1'");
        assertEquals(1, result.size());
        assertEquals("Great service", result.get(0).getContent());
    }

    /**
     * Filter by userId.
     */
    @Test
    public void testSearchByUserId() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "search feedback by userid '101'");
        // userId=101 appears in entries 1 and 3
        assertEquals(new HashSet<>(Arrays.asList(1, 3)), toIdSet(result));
    }

    /**
     * Filter by regulationId.
     */
    @Test
    public void testSearchByRegulationId() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "search feedback by regulationid '20001'");
        // regulationId=20001 appears in entries 1 and 3
        assertEquals(new HashSet<>(Arrays.asList(1, 3)), toIdSet(result));
    }

    /**
     * Free-text single term fallback.
     */
    @Test
    public void testSearchByContentFreeText() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "helpful");
        assertEquals(1, result.size());
        assertEquals("Very helpful", result.get(0).getContent());
    }

    /**
     * Free-text OR between two terms.
     */
    @Test
    public void testFreeTextMultipleOr() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "helpful or improvement");
        // "helpful" → id=3, "improvement" → id=2
        assertEquals(new HashSet<>(Arrays.asList(2, 3)), toIdSet(result));
    }

    /**
     * Free-text AND between two terms (must match both).
     */
    @Test
    public void testFreeTextMultipleAnd() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "great and service");
        // id=1 has both "great" and "service" in content
        assertEquals(Collections.singleton(1), toIdSet(result));
    }

    /**
     * Multi-field AND: userId=101 AND regulationId=20001.
     */
    @Test
    public void testSearchWithAndCondition() {
        List<FeedbackData1> result = FeedbackSearcher.searchFeedback(feedbackList,
                "search feedback by userid '101' and by regulationid '20001'");
        assertEquals(new HashSet<>(Arrays.asList(1, 3)), toIdSet(result));
    }

    /**
     * Multi-field OR: userId=101 OR userId=102 → union {1,2,3}
     */
    @Test
    public void testSearchWithOrCondition() {
        List<FeedbackData1> result = FeedbackSearcher.searchFeedback(feedbackList,
                "search feedback by userid '101' or by userid '102'"
        );
        assertEquals(
                new HashSet<>(Arrays.asList(1, 2)),
                toIdSet(result)
        );
    }

    /**
     * OR-across-all-conditions: id='1' AND id='3' OR id='2'
     * → union of id=1,3,2 = {1,2,3}
     */
    @Test
    public void testComplexOrAndById() {
        List<FeedbackData1> result = FeedbackSearcher.searchFeedback(feedbackList,
                "search feedback by id '1' and by id '3' or by id '2'"
        );
        assertEquals(
                new HashSet<>(Arrays.asList(1, 2, 3)),
                toIdSet(result)
        );
    }

    /**
     * Multi-search: content='Very' AND id=3 OR userid=102 →
     * (3 only) OR (entries with userId=102 => id=2) -> {2,3}
     */
    @Test
    public void testComplexOrAndByContentAndUserId() {
        List<FeedbackData1> result = FeedbackSearcher.searchFeedback(feedbackList,
                "search feedback by content 'Very helpful' and by id '3' or by userid '102'");
        assertEquals(new HashSet<>(Arrays.asList(2, 3)), toIdSet(result));
    }

    /**
     * Unsupported field falls back to free-text:
     * "search feedback by foo 'bar'" → tokens [search,feedback,by,foo,bar]
     * matches any entry containing e.g. "bar" or "foo" or "feedback" etc.
     * In our data, none match "bar" or "foo", but every content contains "feedback"?
     * Actually fallback matches on content strings only, so result is empty.
     */
    @Test
    public void testInvalidFieldFallbackEmpty() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "search feedback by foo 'bar'");
        assertTrue(result.isEmpty());
    }

    /**
     * Multi-word content filter:
     * content 'Great service' → matches entry 1 exactly.
     */
    @Test
    public void testSearchByMultiWordContent() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "search feedback by content 'Great service'");
        assertEquals(Collections.singleton(1), toIdSet(result));
    }

    /**
     * Public-schools example (no hits in our data).
     */
    @Test
    public void testSearchByPublicSchoolsOrId() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList,
                        "search feedback by content 'public schools' or by id '100002'");
        assertTrue(result.isEmpty());
    }

    /**
     * Find‐command for exact substring.
     */
    @Test
    public void testFindEntriesContaining() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "find service");
        // 'service' matches entry 1
        assertEquals(Collections.singleton(1), toIdSet(result));
    }

    /**
     * Numeric‐only query falls back to id lookup.
     */
    @Test
    public void testNumericIdSearch() {
        List<FeedbackData1> result =
                FeedbackSearcher.searchFeedback(feedbackList, "2");
        assertEquals(Collections.singleton(2), toIdSet(result));
    }

    /**
     * Empty or null queries return all entries.
     */
    @Test
    public void testEmptyOrNullQueryReturnsAll() {
        assertEquals(3, FeedbackSearcher.searchFeedback(feedbackList, "").size());
        assertEquals(3, FeedbackSearcher.searchFeedback(feedbackList, null).size());
    }

    // Helper to extract feedback IDs from a result list
    private Set<Integer> toIdSet(List<FeedbackData1> list) {
        Set<Integer> ids = new HashSet<>();
        for (FeedbackData1 f : list) {
            ids.add(f.getId());
        }
        return ids;
    }
}