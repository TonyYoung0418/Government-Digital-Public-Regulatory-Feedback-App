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
 * Unit tests for CategoryService, verifying getAllCategories().
 */
@RunWith(MockitoJUnitRunner.class)
public class CategoryServiceTest {

    @Mock private Context mockContext;
    @Mock private LocalData mockLocalData;
    @Mock private DaoRepository<CategoryData> mockRepo;

    private CategoryService service;
    private CategoryData cat1, cat2;

    @Before
    public void setUp() {
        // Context→LocalData→DaoRepository
        when(mockContext.getApplicationContext()).thenReturn(mockLocalData);
        doReturn(mockRepo).when(mockLocalData).getRepo("categories");

        cat1 = new CategoryData();
        cat1.setId(1);
        cat1.setCategoryName("C1");
        cat2 = new CategoryData();
        cat2.setId(2);
        cat2.setCategoryName("C2");

        service = new CategoryService(mockContext);

        when(mockRepo.getAllInOrder()).thenReturn(Arrays.asList(cat1, cat2));
    }

    @Test
    public void testGetAllCategories() {
        List<CategoryData> list = service.getAllCategories();

        assertEquals(2, list.size());
        assertSame(cat1, list.get(0));
        assertSame(cat2, list.get(1));

        verify(mockRepo, times(1)).getAllInOrder();
    }
}
