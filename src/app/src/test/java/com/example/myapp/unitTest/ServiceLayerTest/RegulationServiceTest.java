package com.example.myapp.unitTest.ServiceLayerTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.content.Context;

import com.example.myapp.LocalData;
import com.example.myapp.model.RegulationData;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.service.RegulationService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Unit tests for the RegulationService class.
 *
 * These tests verify that RegulationService correctly:
 * - Retrieves and filters regulations
 * - Searches by category and keyword
 * - Delegates CRUD operations to the underlying DaoRepository
 *
 * Author: Zhihao Li (u7985777)
 */
@RunWith(MockitoJUnitRunner.class)
public class RegulationServiceTest {

    @Mock Context mockContext;
    @Mock LocalData mockLocalData;
    @Mock DaoRepository<RegulationData> mockRepo;

    private RegulationService service;
    private RegulationData r1, r2, r3;

    /**
     * Sets up test dependencies and sample regulation data before each test.
     */
    @Before
    public void setUp() {
        when(mockContext.getApplicationContext()).thenReturn(mockLocalData);
        doReturn(mockRepo).when(mockLocalData).getRepo("regulations");

        r1 = new RegulationData(1, "Rule A", 10, "Text A");
        r2 = new RegulationData(2, "Rule B", 20, "Text B");
        r3 = new RegulationData(3, "Rule C", 10, "Text C");

        service = new RegulationService(mockContext);
    }

    /**
     * Tests that getAllRegulations() returns all entries from the repository in correct order.
     */
    @Test
    public void testGetAllRegulations() {
        List<RegulationData> all = Arrays.asList(r1, r2, r3);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        List<RegulationData> result = service.getAllRegulations();

        assertEquals(3, result.size());
        assertSame(r1, result.get(0));
        assertSame(r2, result.get(1));
        assertSame(r3, result.get(2));

        verify(mockRepo, times(1)).getAllInOrder();
    }

    /**
     * Tests that getRegulationById returns the correct regulation when it exists.
     */
    @Test
    public void testGetRegulationById_found() {
        when(mockRepo.getAllInOrder()).thenReturn(Arrays.asList(r1, r2));
        RegulationData found = service.getRegulationById(2);

        assertNotNull(found);
        assertEquals(2, found.getId());
    }

    /**
     * Tests that getRegulationById returns null for non-existent IDs.
     */
    @Test
    public void testGetRegulationById_notFound() {
        when(mockRepo.getAllInOrder()).thenReturn(Arrays.asList(r1, r2));
        RegulationData missing = service.getRegulationById(999);

        assertNull(missing);
    }

    /**
     * Tests that getRegulationsByCategories returns all regulations when input set is empty or null.
     */
    @Test
    public void testGetRegulationsByCategories_emptyOrNull_returnsAll() {
        List<RegulationData> all = Arrays.asList(r1, r2);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        List<RegulationData> a = service.getRegulationsByCategories(new HashSet<>());
        assertEquals(all, a);

        List<RegulationData> b = service.getRegulationsByCategories(null);
        assertEquals(all, b);
    }

    /**
     * Tests filtering regulations by a single category ID.
     */
    @Test
    public void testGetRegulationsByCategories_filtersCorrectly() {
        List<RegulationData> all = Arrays.asList(r1, r2, r3);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        Set<Integer> cats = new HashSet<>(Arrays.asList(10));
        List<RegulationData> filtered = service.getRegulationsByCategories(cats);

        assertEquals(2, filtered.size());
        assertTrue(filtered.contains(r1));
        assertTrue(filtered.contains(r3));
    }

    /**
     * Tests that searchRegulations filters correctly based on both category and keyword.
     */
    @Test
    public void testSearchRegulations_matchesCategoryAndText() {
        List<RegulationData> all = Arrays.asList(r1, r2, r3);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        Set<Integer> cats = new HashSet<>(Arrays.asList(10));
        List<RegulationData> found = service.searchRegulations(cats, "Rule");

        assertEquals(2, found.size());
        assertTrue(found.contains(r1));
        assertTrue(found.contains(r3));
    }

    /**
     * Tests that searchRegulations returns an empty list when there are no matches.
     */
    @Test
    public void testSearchRegulations_noMatches_returnsEmpty() {
        List<RegulationData> all = Arrays.asList(r1, r2);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        Set<Integer> cats = new HashSet<>(Arrays.asList(999));
        List<RegulationData> none = service.searchRegulations(cats, "Rule");
        assertTrue(none.isEmpty());

        List<RegulationData> none2 = service.searchRegulations(new HashSet<>(), "XYZ");
        assertTrue(none2.isEmpty());
    }

    /**
     * Tests that addRegulation() delegates to the repository correctly.
     */
    @Test
    public void testAddRegulation_delegatesToRepo() {
        service.addRegulation(r1);
        verify(mockRepo, times(1)).add(r1);
    }

    /**
     * Tests that updateRegulation() calls the repository's update method.
     */
    @Test
    public void testUpdateRegulation_delegatesToRepo() {
        service.updateRegulation(r2);
        verify(mockRepo, times(1)).update(r2);
    }

    /**
     * Tests that deleteRegulation() calls the repository's delete method.
     */
    @Test
    public void testDeleteRegulation_delegatesToRepo() {
        service.deleteRegulation(r3);
        verify(mockRepo, times(1)).delete(r3);
    }
}