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
 * Unit tests for the FeedbackService class, verifying its core functionality
 * including feedback retrieval, addition, update, deletion, and LiveData updates.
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
     * Sets up the test environment before each test.
     * Configures mocks for Context, LocalData, and DaoRepository,
     * initializes test feedback data, and creates a FeedbackService instance.
     */
    @Before
    public void setUp() {
        when(mockContext.getApplicationContext()).thenReturn(mockLocalData);
        doReturn(mockRepo).when(mockLocalData).getRepo("feedbacks");

        // Initialize test feedback data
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
     * Tests that getAllFeedback returns all feedback entries in sorted order.
     * Verifies the size and content of the returned list, and checks repository interaction.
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
     * Tests that getFeedbackById retrieves the correct feedback by ID.
     * Verifies both successful retrieval and the case of a non-existent ID.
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
     * Tests that addFeedback correctly adds a new feedback entry.
     * Verifies that the repository's add method is called and checks repository interaction.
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
     * Tests that updateFeedback correctly updates an existing feedback entry.
     * Verifies that the repository's update method is called with the modified feedback.
     */
    @Test
    public void testUpdateFeedback() {
        feedback1.setContent("Updated feedback");
        feedbackService.updateFeedback(feedback1);
        verify(mockRepo).update(feedback1);
        verify(mockRepo, times(1)).getAllInOrder();
    }

    /**
     * Tests that deleteFeedback correctly removes a feedback entry.
     * Verifies that the repository's delete method is called and checks repository interaction.
     */
    @Test
    public void testDeleteFeedback() {
        feedbackService.deleteFeedback(feedback1);
        verify(mockRepo).delete(feedback1);
        verify(mockRepo, times(2)).getAllInOrder();
    }

    /**
     * Tests that getAllFeedbackByOneUser filters feedback by user ID.
     * Verifies that only feedback from the specified user is returned.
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
     * Tests that FeedbackLiveData correctly updates when feedback is added.
     * Verifies that observers receive the updated feedback list.
     */
    @Test
    public void testFeedbackLiveData() {
        @SuppressWarnings("unchecked")
        Observer<List<FeedbackData1>> observer = mock(Observer.class);
        ArgumentCaptor<List<FeedbackData1>> captor = ArgumentCaptor.forClass((Class) List.class);

        LiveData<List<FeedbackData1>> liveData = feedbackService.getFeedbackLiveData();
        liveData.observeForever(observer);
        // Reset initial callback to focus on subsequent updates
        reset(observer);

        // Trigger a second update by adding feedback
        feedbackService.addFeedback(feedback1);

        verify(observer).onChanged(captor.capture());
        List<FeedbackData1> captured = captor.getValue();
        assertNotNull(captured);
        assertTrue(captured.contains(feedback1));
        assertTrue(captured.contains(feedback2));

        liveData.removeObserver(observer);
    }

    /**
     * Tests that registering and unregistering a FeedbackListener works as expected.
     * Verifies that listeners do not receive callbacks after registration or unregistration.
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