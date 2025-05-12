package com.example.myapp;

import static org.mockito.Mockito.*;

import android.content.Context;

import com.example.myapp.model.UserData;
import com.example.myapp.repository.UserRepository;
import com.example.myapp.service.UserService;
import com.example.myapp.factory_observer.RepositoryFactory;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * Unit tests for UserService.
 * Verifies that calls are correctly delegated to UserRepository.
 */
public class UserServiceTest {

    @Mock private Context mockContext;
    @Mock private UserRepository mockUserRepo;

    private UserService userService;

    @Before public void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(mockUserRepo);
    }

    @Test
    public void findUserById_delegatesToRepository() {
        OnSuccessListener<UserData> onSuccess = data -> {};
        OnFailureListener onFailure = e -> {};

        userService.findUserById(123, onSuccess, onFailure);

        verify(mockUserRepo)
                .findUserById(eq(123), eq(onSuccess), eq(onFailure));
    }

    @Test
    public void addUser_delegatesToRepository() {
        // Now use the full constructor for UserData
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

        verify(mockUserRepo)
                .addUser(eq(user), eq(ok), eq(fail));
    }

    @Test
    public void updateUser_delegatesToRepository() {
        UserData user = new UserData(
                99, "Bob", "bob@example.com", "pw",
                9876543210L, "Intro", true
        );
        OnSuccessListener<Void> ok = v -> {};
        OnFailureListener fail = e -> {};

        userService.updateUser(user, ok, fail);

        verify(mockUserRepo)
                .updateUser(eq(user), eq(ok), eq(fail));
    }

    @Test
    public void deleteUser_delegatesToRepository() {
        OnSuccessListener<Void> ok = v -> {};
        OnFailureListener fail = e -> {};

        userService.deleteUser(321, ok, fail);

        verify(mockUserRepo)
                .deleteUser(eq(321), eq(ok), eq(fail));
    }

    @Test
    public void setUserPrivacy_delegatesToRepository() {
        OnSuccessListener<Void> ok = v -> {};
        OnFailureListener fail = e -> {};

        userService.setUserPrivacy(555, true, ok, fail);

        verify(mockUserRepo)
                .setUserPrivacy(eq(555), eq(true), eq(ok), eq(fail));
    }

    @Test
    public void getUserProfile_reusesFindUserById() {
        OnSuccessListener<UserData> onSuccess = data -> {};
        OnFailureListener onFailure = e -> {};

        userService.getUserProfile(777, onSuccess, onFailure);

        // Internally calls findUserById(...)
        verify(mockUserRepo)
                .findUserById(eq(777), eq(onSuccess), eq(onFailure));
    }

    @Test
    public void getAllUsers_delegatesToRepository() {
        OnSuccessListener<List<UserData>> onSuccess = list -> {};
        OnFailureListener onFailure = e -> {};

        userService.getAllUsers(onSuccess, onFailure);

        verify(mockUserRepo)
                .getAllUsers(eq(onSuccess), eq(onFailure));
    }
}
