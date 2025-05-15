package com.example.myapp.unitTest.ServiceLayerTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.content.Context;

import com.example.myapp.LocalData;
import com.example.myapp.model.CategoryData;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.service.CategoryService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for the CategoryService class.
 * Verifies that the service correctly interacts with the DaoRepository
 * to return all categories in sorted order.
 *
 * Author: Zhihao Li (u7985777)
 */
@RunWith(MockitoJUnitRunner.class)
public class CategoryServiceTest {

    @Mock private Context mockContext;
    @Mock private LocalData mockLocalData;
    @Mock private DaoRepository<CategoryData> mockRepo;

    private CategoryService service;
    private CategoryData cat1, cat2;

    /**
     * Sets up the mock context, repository, and sample category data
     * before each test. Mocks the dependency chain:
     * Context → LocalData → DaoRepository.
     */
    @Before
    public void setUp() {
        // Mock application context resolution
        when(mockContext.getApplicationContext()).thenReturn(mockLocalData);
        doReturn(mockRepo).when(mockLocalData).getRepo("categories");

        // Sample category data
        cat1 = new CategoryData();
        cat1.setId(1);
        cat1.setCategoryName("C1");

        cat2 = new CategoryData();
        cat2.setId(2);
        cat2.setCategoryName("C2");

        // Initialize service and stub return value
        service = new CategoryService(mockContext);
        when(mockRepo.getAllInOrder()).thenReturn(Arrays.asList(cat1, cat2));
    }

    /**
     * Verifies that getAllCategories() returns the expected data
     * and delegates exactly once to the repository's getAllInOrder().
     */
    @Test
    public void testGetAllCategories() {
        List<CategoryData> list = service.getAllCategories();

        assertEquals("Expected two categories returned", 2, list.size());
        assertSame("First category should be cat1", cat1, list.get(0));
        assertSame("Second category should be cat2", cat2, list.get(1));

        verify(mockRepo, times(1)).getAllInOrder();
    }
}