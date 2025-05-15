package com.example.myapp.unitTest.ServiceLayerTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.content.Context;

import com.example.myapp.LocalData;
import com.example.myapp.model.CommentData;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.service.CommentService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for CommentService, verifying its ability to perform
 * basic CRUD operations and delegation to the underlying DaoRepository.
 *
 * Author: Zhihao Li (u7985777)
 */
@RunWith(MockitoJUnitRunner.class)
public class CommentServiceTest {

    @Mock private Context mockContext;
    @Mock private LocalData mockLocalData;
    @Mock private DaoRepository<CommentData> mockRepo;

    private CommentService service;
    private CommentData c1, c2;

    /**
     * Sets up the mocked context, repository, and test data before each test.
     */
    @Before
    public void setUp() {
        // Mock context chain: Context → LocalData → DaoRepository
        when(mockContext.getApplicationContext()).thenReturn(mockLocalData);
        doReturn(mockRepo).when(mockLocalData).getRepo("comments");

        // Sample comments
        c1 = new CommentData();
        c1.setId(1);
        c1.setUserID(100);
        c1.setContent("First comment");

        c2 = new CommentData();
        c2.setId(2);
        c2.setUserID(200);
        c2.setContent("Second comment");

        service = new CommentService(mockContext);
        when(mockRepo.getAllInOrder()).thenReturn(Arrays.asList(c1, c2));
    }

    /**
     * Tests that getAllComments() returns all comment objects from the repository.
     */
    @Test
    public void testGetAllComments() {
        List<CommentData> list = service.getAllComments();
        assertEquals("Should return 2 comments", 2, list.size());
        assertSame("First comment should match", c1, list.get(0));
        assertSame("Second comment should match", c2, list.get(1));
        verify(mockRepo, times(1)).getAllInOrder();
    }

    /**
     * Tests that getCommentById() returns the correct comment when it exists.
     */
    @Test
    public void testGetCommentById_found() {
        CommentData found = service.getCommentById(2);
        assertNotNull("Comment with ID 2 should be found", found);
        assertEquals(2, found.getId());
        verify(mockRepo, times(1)).getAllInOrder();
    }

    /**
     * Tests that getCommentById() returns null when the comment ID is not found.
     */
    @Test
    public void testGetCommentById_notFound() {
        CommentData not = service.getCommentById(999);
        assertNull("Non-existent comment ID should return null", not);
    }

    /**
     * Tests that addComment() correctly delegates to the repository.
     */
    @Test
    public void testAddComment() {
        service.addComment(c1);
        verify(mockRepo, times(1)).add(c1);
    }
}