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
 * Unit tests for AuthService.login(...)
 */
public class AuthServiceTest {
    @Mock CollectionReference    mockUsersCollection;
    @Mock Query                  mockQueryEmail;
    @Mock Query                  mockQueryPassword;
    @Mock Task<QuerySnapshot>    mockGetTask;
    @Mock QuerySnapshot          mockSnapshot;
    @Mock DocumentSnapshot       mockDocument;
    @Mock AuthService.LoginCallback mockCallback;

    private AuthService authService;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(mockUsersCollection);

        when(mockUsersCollection.whereEqualTo(eq("email"), any()))
                .thenReturn(mockQueryEmail);
        when(mockQueryEmail.whereEqualTo(eq("password"), any()))
                .thenReturn(mockQueryPassword);
        when(mockQueryPassword.get()).thenReturn(mockGetTask);

        // **Always** chainable: return the same mockGetTask instance
        when(mockGetTask.addOnSuccessListener(any()))
                .thenReturn(mockGetTask);
        when(mockGetTask.addOnFailureListener(any()))
                .thenReturn(mockGetTask);
    }


    @Test
    public void login_success_admin() {
        // Prepare a non‐empty snapshot with one admin document
        when(mockSnapshot.isEmpty()).thenReturn(false);
        when(mockSnapshot.getDocuments())
                .thenReturn(Arrays.asList(mockDocument));
        when(mockDocument.getLong("account_id")).thenReturn(10000L);
        when(mockDocument.getString("name")).thenReturn("Alice Admin");

        // Simulate addOnSuccessListener(...) invoking immediately
        doAnswer(invocation -> {
            OnSuccessListener<QuerySnapshot> listener = invocation.getArgument(0);
            listener.onSuccess(mockSnapshot);
            return mockGetTask;
        }).when(mockGetTask).addOnSuccessListener(any());

        // Execute login
        authService.login("a@b.com", "pw", mockCallback);

        // Verify callback with (success=true, isAdmin=true, id=10000, name="Alice Admin")
        verify(mockCallback).onComplete(true, true, 10000, "Alice Admin");
    }

    @Test
    public void login_success_nonAdmin() {
        // Prepare a non‐empty snapshot with one non‐admin document
        when(mockSnapshot.isEmpty()).thenReturn(false);
        when(mockSnapshot.getDocuments())
                .thenReturn(Arrays.asList(mockDocument));
        when(mockDocument.getLong("account_id")).thenReturn(20000L);
        when(mockDocument.getString("name")).thenReturn("Bob User");

        // Simulate addOnSuccessListener(...) invoking immediately
        doAnswer(inv -> {
            OnSuccessListener<QuerySnapshot> cb = inv.getArgument(0);
            cb.onSuccess(mockSnapshot);
            return mockGetTask;
        }).when(mockGetTask).addOnSuccessListener(any());

        // Execute login
        authService.login("x@y.com", "pw", mockCallback);

        // Verify callback with (success=true, isAdmin=false, id=20000, name="Bob User")
        verify(mockCallback).onComplete(true, false, 20000, "Bob User");
    }

    @Test
    public void login_noMatches() {
        // Prepare an empty snapshot (no documents)
        when(mockSnapshot.isEmpty()).thenReturn(true);

        // Simulate addOnSuccessListener(...) invoking immediately
        doAnswer(invocation -> {
            OnSuccessListener<QuerySnapshot> listener = invocation.getArgument(0);
            listener.onSuccess(mockSnapshot);
            return mockGetTask;
        }).when(mockGetTask).addOnSuccessListener(any());

        // Execute login
        authService.login("none", "none", mockCallback);

        // Verify callback with (success=false, isAdmin=false, id=0, name=null)
        verify(mockCallback).onComplete(false, false, 0, null);
    }

    @Test
    public void login_failure_triggersOnCompleteFalse() {
        // Simulate Firestore query failure
        doAnswer(inv -> {
            OnFailureListener cb = inv.getArgument(0);
            cb.onFailure(new RuntimeException("network error"));
            return mockGetTask;
        }).when(mockGetTask).addOnFailureListener(any());

        // Execute login
        authService.login("err", "err", mockCallback);

        // Verify callback with (success=false, isAdmin=false, id=0, name=null)
        verify(mockCallback).onComplete(false, false, 0, null);
    }
}
