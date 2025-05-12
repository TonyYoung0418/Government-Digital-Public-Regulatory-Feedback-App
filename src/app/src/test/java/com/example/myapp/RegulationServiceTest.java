package com.example.myapp;

import android.content.Context;

import com.example.myapp.LocalData;
import com.example.myapp.model.RegulationData;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.service.RegulationService;
import com.example.myapp.util.CategoryMapper;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class RegulationServiceTest {

    @Mock
    private Context mockContext;

    @Mock
    private DaoRepository<RegulationData> mockRepo;

    private RegulationService regulationService;

    @Before
    public void setUp() {
        // 1) Mock LocalData and bind it to the application context
        LocalData mockLocalData = mock(LocalData.class);
        when(mockContext.getApplicationContext()).thenReturn(mockLocalData);

        // 2) Use doReturn to stub the generic getRepo("regulations") → mockRepo
        doReturn(mockRepo)
                .when(mockLocalData)
                .getRepo("regulations");

        // 3) Initialize the service under test
        regulationService = new RegulationService(mockContext);
    }

    @Test
    public void searchRegulations_validCategoryAndKeyword_returnsMatches() {
        // Prepare two test entries, both in Education category, titles containing "Privacy"
        RegulationData reg1 = new RegulationData(
                1,
                "Privacy Policy",
                CategoryMapper.getCategoryId("Education"),
                "Privacy content A"
        );
        RegulationData reg2 = new RegulationData(
                2,
                "Privacy Notice",
                CategoryMapper.getCategoryId("Education"),
                "Privacy content B"
        );
        List<RegulationData> allRegs = Arrays.asList(reg1, reg2);

        // Stub repo.getAllInOrder()
        doReturn(allRegs).when(mockRepo).getAllInOrder();

        // Call searchRegulations
        Set<Integer> categoryIds = new HashSet<>(
                Arrays.asList(CategoryMapper.getCategoryId("Education"))
        );
        List<RegulationData> result = regulationService.searchRegulations(categoryIds, "Privacy");

        // Verify results
        assertEquals(2, result.size());
        verify(mockRepo, times(1)).getAllInOrder();
    }

    @Test
    public void searchRegulations_invalidCategory_returnsEmpty() {
        // Prepare one entry in Education category
        RegulationData reg1 = new RegulationData(
                1,
                "Privacy Policy",
                CategoryMapper.getCategoryId("Education"),
                "Privacy content"
        );
        List<RegulationData> allRegs = Arrays.asList(reg1);

        doReturn(allRegs).when(mockRepo).getAllInOrder();

        // Use a non-existent category ID
        Set<Integer> categoryIds = new HashSet<>(Arrays.asList(999));
        List<RegulationData> result = regulationService.searchRegulations(categoryIds, "Privacy");

        assertTrue(result.isEmpty());
        verify(mockRepo, times(1)).getAllInOrder();
    }
}
