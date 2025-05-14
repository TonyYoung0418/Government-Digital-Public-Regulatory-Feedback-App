package com.example.myapp.unitTest;

import com.example.myapp.model.RegulationData;
import com.example.myapp.search.RegulationDataSearcher;
import com.example.myapp.util.CategoryMapper;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Tests for RegulationDataSearcher
 */
public class RegulationSearcherTest {

    private List<RegulationData> regs;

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

    @Test
    public void testShowAll() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "show all");
        assertEquals(5, result.size());
    }

    @Test
    public void testShowAllCaseInsensitive() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "  SHOW   ALL ");
        assertEquals(5, result.size());
    }

    @Test
    public void testSearchById() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "search regulations by id '3'");
        assertEquals(1, result.size());
        assertEquals(3, result.get(0).getId());
    }

    @Test
    public void testSearchByNamePartial() {
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(regs, "search regulations by name data")
        );
        assertEquals(new HashSet<>(Arrays.asList(2)), ids);
    }

    @Test
    public void testSearchByNameExact() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(
                regs, "search regulations by name 'privacy policy'"
        );
        assertEquals(1, result.size());
        assertEquals("Privacy Policy", result.get(0).getRegulationName());
    }

    @Test
    public void testSearchByContent() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(
                regs, "search regulations by content 'finance'"
        );
        assertEquals(1, result.size());
        assertEquals(3, result.get(0).getId());
    }

    @Test
    public void testSearchByCategory() {
        String cat1 = CategoryMapper.getCategoryName(1);
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(regs, "search regulations by category '" + cat1 + "'")
        );
        assertEquals(new HashSet<>(Arrays.asList(1,2)), ids);
    }

    @Test
    public void testFreeTextSingle() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "employment");
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getId());
    }

    @Test
    public void testFreeTextMultipleOr() {
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(regs, "tax or privacy")
        );
        assertEquals(new HashSet<>(Arrays.asList(1,2,3)), ids);
    }

    @Test
    public void testOrWithinValue() {
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(regs, "search regulations by id '1 or 3'")
        );
        assertEquals(new HashSet<>(Arrays.asList(1,3)), ids);
    }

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
     * An unsupported field should trigger free‐text fallback,
     * matching any regulation containing the word "regulations".
     */
    @Test
    public void testUnsupportedField() {
        Set<Integer> ids = toIdSet(
                RegulationDataSearcher.searchRegulations(
                        regs,
                        "search regulations by foo 'bar'"
                )
        );
        // include "Regulations" in their content.
        assertEquals(
                "Fallback free‐text should return regs 3 and 5",
                new HashSet<>(Arrays.asList(3, 5)),
                ids
        );
    }

    @Test
    public void tes1tEmptyQuery() {
        List<RegulationData> result = RegulationDataSearcher.searchRegulations(regs, "");
        assertTrue(result.isEmpty());
    }

    // helper to extract IDs
    private Set<Integer> toIdSet(List<RegulationData> list) {
        Set<Integer> ids = new HashSet<>();
        for (RegulationData r : list) ids.add(r.getId());
        return ids;
    }
}