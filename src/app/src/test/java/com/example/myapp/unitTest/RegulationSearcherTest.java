package com.example.myapp.unitTest;

import com.example.myapp.model.RegulationData;
import com.example.myapp.search.RegulationDataSearcher;
import com.example.myapp.util.CategoryMapper;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for RegulationDataSearcher.
 * Verifies the behavior of various query types (id, name, content, category, etc.)
 * across free-text and structured search.
 *
 * Author: Yijia Wang (u7952272)
 */
public class RegulationSearcherTest {

    private List<RegulationData> regs;

    /**
     * Sets up test data before each test case.
     */
    @Before
    public void setUp() {
        regs = Arrays.asList(
                new RegulationData(1, "Privacy Policy",         1, "Data handling and privacy guidance."),
                new RegulationData(2, "Data Protection Regulation",1, "Protection of data and privacy."),
                new RegulationData(3, "Tax and VAT Rules",       2, "Regulations about tax and finance."),
                new RegulationData(4, "Health and Safety",       3, "Providing health and safety guidelines."),
                new RegulationData(5, "Employment Law",          4, "Regulations on employment and contracts.")
        );
    }

    /**
     * Tests that "show all" returns all entries.
     */
    @Test
    public void testShowAll() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "show all");
        assertEquals(5, result.size());
    }

    /**
     * Tests that show all is case- and space-insensitive.
     */
    @Test
    public void testShowAllCaseInsensitive() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "  SHOW   ALL ");
        assertEquals(5, result.size());
    }

    /**
     * Tests search by exact ID.
     */
    @Test
    public void testSearchById() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "search regulations by id '3'");
        assertEquals(1, result.size());
        assertEquals(3, result.get(0).getId());
    }

    /**
     * Tests partial match in name field.
     */
    @Test
    public void testSearchByNamePartial() {
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(regs, "search regulations by name data")
        );
        assertEquals(new HashSet<>(Arrays.asList(2)), ids);
    }

    /**
     * Tests exact match in name field using quoted string.
     */
    @Test
    public void testSearchByNameExact() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(
                regs, "search regulations by name 'privacy policy'"
        );
        assertEquals(1, result.size());
        assertEquals("Privacy Policy", result.get(0).getRegulationName());
    }

    /**
     * Tests keyword search in content field.
     */
    @Test
    public void testSearchByContent() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(
                regs, "search regulations by content 'finance'"
        );
        assertEquals(1, result.size());
        assertEquals(3, result.get(0).getId());
    }

    /**
     * Tests filtering by mapped category name.
     */
    @Test
    public void testSearchByCategory() {
        String cat1 = CategoryMapper.getCategoryName(1);
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(regs, "search regulations by category '" + cat1 + "'")
        );
        assertEquals(new HashSet<>(Arrays.asList(1,2)), ids);
    }

    /**
     * Tests that a free-text keyword can match name or content.
     */
    @Test
    public void testFreeTextSingle() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "employment");
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getId());
    }

    /**
     * Tests OR logic in free-text query.
     */
    @Test
    public void testFreeTextMultipleOr() {
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(regs, "tax or privacy")
        );
        assertEquals(new HashSet<>(Arrays.asList(1,2,3)), ids);
    }

    /**
     * Tests use of OR logic within a quoted ID field value.
     */
    @Test
    public void testOrWithinValue() {
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(regs, "search regulations by id '1 or 3'")
        );
        assertEquals(new HashSet<>(Arrays.asList(1,3)), ids);
    }

    /**
     * Tests AND logic across two fields (category and content).
     */
    @Test
    public void testAndAcrossFields() {
        String catName = CategoryMapper.getCategoryName(3);
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(
                regs,
                "search regulations by category = '" + catName + "' and by content 'providing'"
        );
        assertEquals(1, result.size());
        assertEquals(4, result.get(0).getId());
    }

    /**
     * Tests fallback to free-text when using an unsupported field name.
     */
    @Test
    public void testUnsupportedField() {
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(
                        regs,
                        "search regulations by foo 'bar'"
                )
        );
        // Fallback should match on content containing "regulations"
        assertEquals(
                "Fallback free‐text should return regs 3 and 5",
                new HashSet<>(Arrays.asList(3, 5)),
                ids
        );
    }

    /**
     * Tests empty query returns no results.
     */
    @Test
    public void tes1tEmptyQuery() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "");
        assertTrue(result.isEmpty());
    }

    /**
     * Helper to extract IDs from a list of RegulationData.
     *
     * @param list regulation data
     * @return set of regulation IDs
     */
    private Set<Integer> toIdSet(List<RegulationData> list) {
        Set<Integer> ids = new HashSet<>();
        for (RegulationData r : list) ids.add(r.getId());
        return ids;
    }
}