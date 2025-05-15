package com.example.myapp.unitTest.ServiceLayerTest;

import static org.mockito.Mockito.*;

import android.content.Context;

import com.example.myapp.model.UserData;
import com.example.myapp.repository.UserRepository;
import com.example.myapp.service.UserService;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * Unit tests for the UserService class.
 *
 * Verifies that UserService correctly delegates all calls
 * to its underlying UserRepository.
 *
 * Author: Zhihao Li (u7985777)
 */
public class UserServiceTest {

    @Mock private Context mockContext;
    @Mock private UserRepository mockUserRepo;

    private UserService userService;

    /**
     * Initializes mocks and sets up the service before each test.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(mockUserRepo);
    }

    /**
     * Verifies that findUserById() is delegated to the repository.
     */
    @Test
    public void findUserById_delegatesToRepository() {
        OnSuccessListener<UserData> onSuccess = data -> {};
        OnFailureListener onFailure = e -> {};

        userService.findUserById(123, onSuccess, onFailure);

        verify(mockUserRepo).findUserById(eq(123), eq(onSuccess), eq(onFailure));
    }

    /**
     * Verifies that addUser() passes parameters to the repository.
     */
    @Test
    public void addUser_delegatesToRepository() {
        UserData user = new UserData(
                42,                     // accountID
                "Alice",                // name
                "alice@example.com",    // email
                "secret",               // password
                1234567890L,            // phoneNum
                "Hello world",          // introduction
                false                   // profileIsPrivate
        );
        OnSuccessListener<Void> ok = v -> {};
        OnFailureListener fail = e -> {};

        userService.addUser(user, ok, fail);

        verify(mockUserRepo).addUser(eq(user), eq(ok), eq(fail));
    }

    /**
     * Verifies that updateUser() is delegated correctly.
     */
    @Test
    public void updateUser_delegatesToRepository() {
        UserData user = new UserData(
                99, "Bob", "bob@example.com", "pw",
                9876543210L, "Intro", true
        );
        OnSuccessListener<Void> ok = v -> {};
        OnFailureListener fail = e -> {};

        userService.updateUser(user, ok, fail);

        verify(mockUserRepo).updateUser(eq(user), eq(ok), eq(fail));
    }

    /**
     * Verifies that deleteUser() is delegated to the repository.
     */
    @Test
    public void deleteUser_delegatesToRepository() {
        OnSuccessListener<Void> ok = v -> {};
        OnFailureListener fail = e -> {};

        userService.deleteUser(321, ok, fail);

        verify(mockUserRepo).deleteUser(eq(321), eq(ok), eq(fail));
    }

    /**
     * Verifies that setUserPrivacy() is delegated to the repository.
     */
    @Test
    public void setUserPrivacy_delegatesToRepository() {
        OnSuccessListener<Void> ok = v -> {};
        OnFailureListener fail = e -> {};

        userService.setUserPrivacy(555, true, ok, fail);

        verify(mockUserRepo).setUserPrivacy(eq(555), eq(true), eq(ok), eq(fail));
    }

    /**
     * Verifies that getUserProfile() reuses findUserById().
     */
    @Test
    public void getUserProfile_reusesFindUserById() {
        OnSuccessListener<UserData> onSuccess = data -> {};
        OnFailureListener onFailure = e -> {};

        userService.getUserProfile(777, onSuccess, onFailure);

        verify(mockUserRepo).findUserById(eq(777), eq(onSuccess), eq(onFailure));
    }

    /**
     * Verifies that getAllUsers() is passed through to the repository.
     */
    @Test
    public void getAllUsers_delegatesToRepository() {
        OnSuccessListener<List<UserData>> onSuccess = list -> {};
        OnFailureListener onFailure = e -> {};

        userService.getAllUsers(onSuccess, onFailure);

        verify(mockUserRepo).getAllUsers(eq(onSuccess), eq(onFailure));
    }
}