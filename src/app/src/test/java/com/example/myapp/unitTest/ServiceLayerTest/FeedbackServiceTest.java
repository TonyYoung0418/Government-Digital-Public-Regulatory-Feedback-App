package com.example.myapp.unitTest.ServiceLayerTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.content.Context;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.example.myapp.LocalData;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.service.FeedbackService;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for the FeedbackService class.
 *
 * This test suite verifies FeedbackService's core responsibilities:
 * - CRUD operations for FeedbackData1
 * - Filtering feedback by user
 * - Reactive LiveData updates
 * - Listener registration and behavior
 *
 * Author: Zhihao Li (u7985777)
 */
@RunWith(MockitoJUnitRunner.class)
public class FeedbackServiceTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock private Context mockContext;
    @Mock private LocalData mockLocalData;
    @Mock private DaoRepository<FeedbackData1> mockRepo;

    private FeedbackService feedbackService;
    private FeedbackData1 feedback1;
    private FeedbackData1 feedback2;

    /**
     * Sets up mocks and test data before each test.
     * Mocks the repository chain and injects sample feedback entries.
     */
    @Before
    public void setUp() {
        when(mockContext.getApplicationContext()).thenReturn(mockLocalData);
        doReturn(mockRepo).when(mockLocalData).getRepo("feedbacks");

        feedback1 = new FeedbackData1();
        feedback1.setId(1);
        feedback1.setUserID(100);
        feedback1.setContent("Feedback content 1");

        feedback2 = new FeedbackData1();
        feedback2.setId(2);
        feedback2.setUserID(100);
        feedback2.setContent("Feedback content 2");

        feedbackService = new FeedbackService(mockContext);
        when(mockRepo.getAllInOrder()).thenReturn(Arrays.asList(feedback1, feedback2));
    }

    /**
     * Verifies that getAllFeedback returns all feedback entries from the repository.
     */
    @Test
    public void testGetAllFeedback() {
        List<FeedbackData1> result = feedbackService.getAllFeedback();
        assertEquals(2, result.size());
        assertEquals(feedback1, result.get(0));
        assertEquals(feedback2, result.get(1));
        verify(mockRepo, times(2)).getAllInOrder();
    }

    /**
     * Verifies that getFeedbackById returns the correct feedback and null for non-existent ID.
     */
    @Test
    public void testGetFeedbackById() {
        FeedbackData1 found = feedbackService.getFeedbackById(1);
        assertNotNull(found);
        assertEquals(feedback1.getId(), found.getId());
        verify(mockRepo, times(2)).getAllInOrder();

        FeedbackData1 notFound = feedbackService.getFeedbackById(999);
        assertNull(notFound);
    }

    /**
     * Verifies that addFeedback inserts a new entry and updates LiveData.
     */
    @Test
    public void testAddFeedback() {
        FeedbackData1 newFb = new FeedbackData1();
        newFb.setId(3);
        newFb.setUserID(101);
        newFb.setContent("New feedback");

        feedbackService.addFeedback(newFb);
        verify(mockRepo).add(newFb);
        verify(mockRepo, times(2)).getAllInOrder();
    }

    /**
     * Verifies that updateFeedback updates the feedback content in the repository.
     */
    @Test
    public void testUpdateFeedback() {
        feedback1.setContent("Updated feedback");
        feedbackService.updateFeedback(feedback1);
        verify(mockRepo).update(feedback1);
        verify(mockRepo, times(2)).getAllInOrder();
    }

    /**
     * Verifies that deleteFeedback removes the specified feedback entry.
     */
    @Test
    public void testDeleteFeedback() {
        feedbackService.deleteFeedback(feedback1);
        verify(mockRepo).delete(feedback1);
        verify(mockRepo, times(2)).getAllInOrder();
    }

    /**
     * Verifies that getAllFeedbackByOneUser filters feedback entries by user ID.
     */
    @Test
    public void testGetAllFeedbackByOneUser() {
        FeedbackData1 feedback3 = new FeedbackData1();
        feedback3.setId(3);
        feedback3.setUserID(200);
        feedback3.setContent("Other user's feedback");

        when(mockRepo.getAllInOrder()).thenReturn(Arrays.asList(feedback1, feedback2, feedback3));

        List<FeedbackData1> list = feedbackService.getAllFeedbackByOneUser(100);
        assertEquals(2, list.size());
        assertTrue(list.contains(feedback1));
        assertTrue(list.contains(feedback2));
        assertFalse(list.contains(feedback3));
        verify(mockRepo, times(2)).getAllInOrder();
    }

    /**
     * Tests that the LiveData correctly notifies observers when feedback changes.
     */
    @Test
    public void testFeedbackLiveData() {
        @SuppressWarnings("unchecked")
        Observer<List<FeedbackData1>> observer = mock(Observer.class);
        ArgumentCaptor<List<FeedbackData1>> captor = ArgumentCaptor.forClass((Class) List.class);

        LiveData<List<FeedbackData1>> liveData = feedbackService.getFeedbackLiveData();
        liveData.observeForever(observer);

        // Reset after initial emit
        reset(observer);

        // Trigger LiveData update
        feedbackService.addFeedback(feedback1);

        verify(observer).onChanged(captor.capture());
        List<FeedbackData1> captured = captor.getValue();
        assertNotNull(captured);
        assertTrue(captured.contains(feedback1));
        assertTrue(captured.contains(feedback2));

        liveData.removeObserver(observer);
    }

    /**
     * Tests listener registration and that no callback is fired in test mode.
     */
    @Test
    public void testRegisterAndUnregisterListener() {
        FeedbackService.FeedbackListener listener = mock(FeedbackService.FeedbackListener.class);

        feedbackService.registerListener(listener);
        feedbackService.addFeedback(feedback1);
        verify(listener, never()).onFeedbackAdded(feedback1);

        feedbackService.unregisterListener(listener);
        feedbackService.deleteFeedback(feedback2);
        verify(listener, never()).onFeedbackDeleted(feedback2);
    }
}