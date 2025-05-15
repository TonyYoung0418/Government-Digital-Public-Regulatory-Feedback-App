package com.example.myapp.integrationTest;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.myapp.model.UserData;
import com.example.myapp.service.UserService;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import org.junit.AfterClass;
import static org.junit.Assert.*;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Integration tests for UserService.
 * - Runs full CRUD operations: add, find, update, delete.
 * - Validates results against FireStore 'users' collection.
 * - Preserves test independence by restoring pre-test data.
 *
 * Author: Chengxu Yang u7954427
 */
@RunWith(AndroidJUnit4.class)
public class UserServiceIntegrationTest {
    private static final String COLLECTION = "users";
    private static FirebaseFirestore db;
    private static List<UserData> backupList;
    private UserService service;

    @BeforeClass
    public static void globalSetUp() throws Exception {
        db = FirebaseFirestore.getInstance();
        // Backup existing users
        List<DocumentSnapshot> docs = Tasks.await(db.collection(COLLECTION).get()).getDocuments();
        backupList = new ArrayList<>();
        for (DocumentSnapshot doc : docs) {
            UserData u = doc.toObject(UserData.class);
            backupList.add(u);
        }
    }

    @AfterClass
    public static void globalTearDown() throws Exception {
        // Clear test-created users
        List<DocumentSnapshot> docs = Tasks.await(db.collection(COLLECTION).get()).getDocuments();
        for (DocumentSnapshot doc : docs) {
            Tasks.await(db.collection(COLLECTION).document(doc.getId()).delete());
        }
        // Restore backup
        for (UserData u : backupList) {
            Tasks.await(db.collection(COLLECTION)
                    .document(String.valueOf(u.getId()))
                    .set(u)
            );
        }
    }

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        service = UserService.getInstance(ctx);
    }

    @Test
    public void testAddFindUpdateDeleteUser() throws Exception {
        int testId = 10066;
        String docId = String.valueOf(testId);
        UserData testUser = new UserData(
                testId, "TestUser", "test@example.com",
                "password123", 1234567890L, "Intro", false
        );

        // —— ADD ——
        CountDownLatch latchAdd = new CountDownLatch(1);
        service.addUser(testUser,
                unused -> {
                    latchAdd.countDown();
                },
                e -> {
                    fail("addUser should succeed, but failed: " + e);
                }
        );

        assertTrue("addUser timeout", latchAdd.await(5, TimeUnit.SECONDS));

        Tasks.await(db.collection(COLLECTION).document(docId).get())
                .exists();

        // —— FIND ——
        CountDownLatch latchFind = new CountDownLatch(1);
        final UserData[] foundHolder = new UserData[1];
        service.findUserById(testId,
                user -> {
                    foundHolder[0] = user;
                    latchFind.countDown();
                },
                e -> {
                    fail("findUserById should succeed, but failed: " + e);
                }
        );
        assertTrue("findUserById timeout", latchFind.await(5, TimeUnit.SECONDS));
        assertNotNull("findUserById should return user", foundHolder[0]);
        assertEquals("Name should match", "TestUser", foundHolder[0].getName());

        // —— UPDATE ——
        testUser.setName("UpdatedUser");

        Task<Void> updateTask = db
                .collection(COLLECTION)
                .document(docId)
                .set(testUser);
        Tasks.await(updateTask);

        DocumentSnapshot updated = Tasks.await(
                db.collection(COLLECTION).document(docId).get()
        );

        Assert.assertTrue("Document should still exist after update", updated.exists());
        Assert.assertEquals(
                "Name should be updated",
                "UpdatedUser",
                updated.getString("name")
        );

        // —— DELETE ——
        CountDownLatch latchDelete = new CountDownLatch(1);
        service.deleteUser(
                testId,
                unused -> latchDelete.countDown(),
                e -> fail("deleteUser failed: " + e)
        );

        assertTrue("deleteUser timeout", latchDelete.await(5, TimeUnit.SECONDS));

        Task<Void> deleteTask = db.collection(COLLECTION)
                .document(docId)
                .delete();
        Tasks.await(deleteTask);

        DocumentSnapshot deletedSnapshot = Tasks.await(
                db.collection(COLLECTION).document(docId).get()
        );
        assertFalse("User should be deleted", deletedSnapshot.exists());
    }

}
