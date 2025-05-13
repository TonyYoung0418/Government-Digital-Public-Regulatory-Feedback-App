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
 * Unit tests for RegulationService.
 */
@RunWith(MockitoJUnitRunner.class)
public class RegulationServiceTest {

    @Mock Context mockContext;
    @Mock LocalData mockLocalData;
    @Mock DaoRepository<RegulationData> mockRepo;

    private RegulationService service;
    private RegulationData r1, r2, r3;

    @Before
    public void setUp() {
        // 1) Wire up Context → LocalData → DaoRepository chain
        when(mockContext.getApplicationContext()).thenReturn(mockLocalData);
        doReturn(mockRepo).when(mockLocalData).getRepo("regulations");

        // 2) Create example RegulationData instances
        r1 = new RegulationData(1, "Rule A", /* categoryId */10, "Text A");
        r2 = new RegulationData(2, "Rule B", /* categoryId */20, "Text B");
        r3 = new RegulationData(3, "Rule C", /* categoryId */10, "Text C");

        // 3) Initialize the service under test
        service = new RegulationService(mockContext);
    }

    @Test
    public void testGetAllRegulations() {
        // Given the repository returns a list of three items
        List<RegulationData> all = Arrays.asList(r1, r2, r3);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        // When we call getAllRegulations()
        List<RegulationData> result = service.getAllRegulations();

        // Then the service returns the same list in order
        assertEquals(3, result.size());
        assertSame(r1, result.get(0));
        assertSame(r2, result.get(1));
        assertSame(r3, result.get(2));

        // And it delegates to the repository exactly once
        verify(mockRepo, times(1)).getAllInOrder();
    }

    @Test
    public void testGetRegulationById_found() {
        // Given two items in the repository
        when(mockRepo.getAllInOrder()).thenReturn(Arrays.asList(r1, r2));

        // When we search for ID = 2
        RegulationData found = service.getRegulationById(2);

        // Then we get the matching object
        assertNotNull(found);
        assertEquals(2, found.getId());
    }

    @Test
    public void testGetRegulationById_notFound() {
        // Given two items in the repository
        when(mockRepo.getAllInOrder()).thenReturn(Arrays.asList(r1, r2));

        // When we search for a missing ID
        RegulationData missing = service.getRegulationById(999);

        // Then the result should be null
        assertNull(missing);
    }

    @Test
    public void testGetRegulationsByCategories_emptyOrNull_returnsAll() {
        // Given repository returns two items
        List<RegulationData> all = Arrays.asList(r1, r2);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        // When passing an empty set
        List<RegulationData> a = service.getRegulationsByCategories(new HashSet<>());
        assertEquals(all, a);

        // When passing null
        List<RegulationData> b = service.getRegulationsByCategories(null);
        assertEquals(all, b);
    }

    @Test
    public void testGetRegulationsByCategories_filtersCorrectly() {
        // Given repository returns three items, two of which share category 10
        List<RegulationData> all = Arrays.asList(r1, r2, r3);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        // When filtering by categoryId = 10
        Set<Integer> cats = new HashSet<>(Arrays.asList(10));
        List<RegulationData> filtered = service.getRegulationsByCategories(cats);

        // Then only the two matching items remain
        assertEquals(2, filtered.size());
        assertTrue(filtered.contains(r1));
        assertTrue(filtered.contains(r3));
    }

    @Test
    public void testSearchRegulations_matchesCategoryAndText() {
        // Given repository returns three items
        List<RegulationData> all = Arrays.asList(r1, r2, r3);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        // When searching for keyword "Rule" within category 10
        Set<Integer> cats = new HashSet<>(Arrays.asList(10));
        List<RegulationData> found = service.searchRegulations(cats, "Rule");

        // Then the two items with category 10 and "Rule" are returned
        assertEquals(2, found.size());
        assertTrue(found.contains(r1));
        assertTrue(found.contains(r3));
    }

    @Test
    public void testSearchRegulations_noMatches_returnsEmpty() {
        // Given repository returns two items
        List<RegulationData> all = Arrays.asList(r1, r2);
        when(mockRepo.getAllInOrder()).thenReturn(all);

        // When filtering by non-matching category
        Set<Integer> cats = new HashSet<>(Arrays.asList(999));
        List<RegulationData> none = service.searchRegulations(cats, "Rule");
        assertTrue(none.isEmpty());

        // When searching a non-matching keyword
        List<RegulationData> none2 = service.searchRegulations(new HashSet<>(), "XYZ");
        assertTrue(none2.isEmpty());
    }

    @Test
    public void testAddRegulation_delegatesToRepo() {
        // When adding a new regulation
        service.addRegulation(r1);

        // Then the repository.add() is called once
        verify(mockRepo, times(1)).add(r1);
    }

    @Test
    public void testUpdateRegulation_delegatesToRepo() {
        // When updating an existing regulation
        service.updateRegulation(r2);

        // Then the repository.update() is called once
        verify(mockRepo, times(1)).update(r2);
    }

    @Test
    public void testDeleteRegulation_delegatesToRepo() {
        // When deleting a regulation
        service.deleteRegulation(r3);

        // Then the repository.delete() is called once
        verify(mockRepo, times(1)).delete(r3);
    }
}
