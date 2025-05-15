package com.example.myapp.unitTest.ServiceLayerTest;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.*;
import com.example.myapp.service.AuthService;

import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.util.Arrays;

/**
 * Unit tests for the AuthService class, specifically testing the login(...) method.
 *
 * These tests use Mockito to mock FireStore interactions, simulating various success
 * and failure scenarios for user login, including admin recognition and failure callbacks.
 *
 * Author: Zhihao Li (u7985777)
 */
public class AuthServiceTest {

    @Mock CollectionReference         mockUsersCollection;
    @Mock Query                       mockQueryEmail;
    @Mock Query                       mockQueryPassword;
    @Mock Task<QuerySnapshot>        mockGetTask;
    @Mock QuerySnapshot               mockSnapshot;
    @Mock DocumentSnapshot            mockDocument;
    @Mock AuthService.LoginCallback  mockCallback;

    private AuthService authService;

    /**
     * Sets up mock FireStore query chains and task behavior before each test.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(mockUsersCollection);

        when(mockUsersCollection.whereEqualTo(eq("email"), any()))
                .thenReturn(mockQueryEmail);
        when(mockQueryEmail.whereEqualTo(eq("password"), any()))
                .thenReturn(mockQueryPassword);
        when(mockQueryPassword.get()).thenReturn(mockGetTask);

        when(mockGetTask.addOnSuccessListener(any()))
                .thenReturn(mockGetTask);
        when(mockGetTask.addOnFailureListener(any()))
                .thenReturn(mockGetTask);
    }

    /**
     * Simulates a successful login with an admin user (account_id in admin range).
     * Expects the callback to report success with isAdmin = true.
     */
    @Test
    public void login_success_admin() {
        when(mockSnapshot.isEmpty()).thenReturn(false);
        when(mockSnapshot.getDocuments()).thenReturn(Arrays.asList(mockDocument));
        when(mockDocument.getLong("account_id")).thenReturn(10000L);
        when(mockDocument.getString("name")).thenReturn("Alice Admin");

        doAnswer(invocation -> {
            OnSuccessListener<QuerySnapshot> listener = invocation.getArgument(0);
            listener.onSuccess(mockSnapshot);
            return mockGetTask;
        }).when(mockGetTask).addOnSuccessListener(any());

        authService.login("a@b.com", "pw", mockCallback);

        verify(mockCallback).onComplete(true, true, 10000, "Alice Admin");
    }

    /**
     * Simulates a successful login with a regular user (non-admin).
     * Expects the callback to report success with isAdmin = false.
     */
    @Test
    public void login_success_nonAdmin() {
        when(mockSnapshot.isEmpty()).thenReturn(false);
        when(mockSnapshot.getDocuments()).thenReturn(Arrays.asList(mockDocument));
        when(mockDocument.getLong("account_id")).thenReturn(20000L);
        when(mockDocument.getString("name")).thenReturn("Bob User");

        doAnswer(inv -> {
            OnSuccessListener<QuerySnapshot> cb = inv.getArgument(0);
            cb.onSuccess(mockSnapshot);
            return mockGetTask;
        }).when(mockGetTask).addOnSuccessListener(any());

        authService.login("x@y.com", "pw", mockCallback);

        verify(mockCallback).onComplete(true, false, 20000, "Bob User");
    }

    /**
     * Simulates a scenario where no matching user is found in FireStore.
     * Expects callback to report login failure.
     */
    @Test
    public void login_noMatches() {
        when(mockSnapshot.isEmpty()).thenReturn(true);

        doAnswer(invocation -> {
            OnSuccessListener<QuerySnapshot> listener = invocation.getArgument(0);
            listener.onSuccess(mockSnapshot);
            return mockGetTask;
        }).when(mockGetTask).addOnSuccessListener(any());

        authService.login("none", "none", mockCallback);

        verify(mockCallback).onComplete(false, false, 0, null);
    }

    /**
     * Simulates a FireStore query failure during login attempt.
     * Verifies the callback is still invoked with failure parameters.
     */
    @Test
    public void login_failure_triggersOnCompleteFalse() {
        doAnswer(inv -> {
            OnFailureListener cb = inv.getArgument(0);
            cb.onFailure(new RuntimeException("network error"));
            return mockGetTask;
        }).when(mockGetTask).addOnFailureListener(any());

        authService.login("err", "err", mockCallback);

        verify(mockCallback).onComplete(false, false, 0, null);
    }
}