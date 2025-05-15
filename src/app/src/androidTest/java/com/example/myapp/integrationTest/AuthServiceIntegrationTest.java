package com.example.myapp.integrationTest;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.myapp.model.AdminData;
import com.example.myapp.service.AuthService;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import org.junit.*;
import org.junit.runner.RunWith;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Integration tests for AuthService.
 * Validates login success and failure against FireStore 'accounts' collection.
 * Ensures clean environment by backing up and restoring the original data.
 *
 * Author: Chengxu Yang u7954427
 */
@RunWith(AndroidJUnit4.class)
public class AuthServiceIntegrationTest {
    private static final String COLLECTION = "accounts";
    private static FirebaseFirestore db;
    private static List<Map<String,Object>> backupData;

    private AuthService authService;

    @BeforeClass
    public static void backupCollection() throws Exception {
        db = FirebaseFirestore.getInstance();
        // backup existing docs
        List<DocumentSnapshot> docs = Tasks.await(db.collection(COLLECTION).get()).getDocuments();
        backupData = new ArrayList<>();
        for (DocumentSnapshot doc : docs) {
            backupData.add(doc.getData());
        }
        // clear collection
        for (DocumentSnapshot doc : docs) {
            Tasks.await(db.collection(COLLECTION).document(doc.getId()).delete());
        }
    }

    @AfterClass
    public static void restoreCollection() throws Exception {
        // clear test writes
        List<DocumentSnapshot> docs = Tasks.await(db.collection(COLLECTION).get()).getDocuments();
        for (DocumentSnapshot doc : docs) {
            Tasks.await(db.collection(COLLECTION).document(doc.getId()).delete());
        }
        // restore backup
        for (Map<String,Object> data : backupData) {
            String id = String.valueOf(data.get("account_id"));
            Tasks.await(db.collection(COLLECTION).document(id).set(data));
        }
    }

    @Before
    public void setUp() {
        CollectionReference ref = db.collection(COLLECTION);
        authService = new AuthService(ref);
    }

    @Test
    public void testLoginSuccessAdmin() throws InterruptedException, ExecutionException {
        int testId = 10000;
        String testEmail = "admin@test.com";
        String testPass  = "pass123";
        String testName  = "TestAdmin";
        Map<String,Object> data = new HashMap<>();
        data.put("account_id", testId);
        data.put("name", testName);
        data.put("email", testEmail);
        data.put("password", testPass);
        // write doc
        Tasks.await(db.collection(COLLECTION).document(String.valueOf(testId)).set(data));

        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] success = new boolean[1];
        final boolean[] isAdmin = new boolean[1];
        final int[]    userId = new int[1];
        final String[] userName = new String[1];

        authService.login(testEmail, testPass, new AuthService.LoginCallback() {
            @Override
            public void onComplete(boolean s, boolean adminFlag, int id, String name) {
                success[0] = s;
                isAdmin[0] = adminFlag;
                userId[0]  = id;
                userName[0]= name;
                latch.countDown();
            }
        });

        latch.await(5, TimeUnit.SECONDS);
        Assert.assertTrue("Login should succeed", success[0]);
        Assert.assertTrue("Should be admin range", isAdmin[0]);
        Assert.assertEquals(testId, userId[0]);
        Assert.assertEquals(testName, userName[0]);
    }

    @Test
    public void testLoginFailure() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] success = new boolean[1];
        authService.login("no@exist.com", "wrong", new AuthService.LoginCallback() {
            @Override public void onComplete(boolean s, boolean adminFlag, int id, String name) {
                success[0] = s;
                latch.countDown();
            }
        });
        latch.await(5, TimeUnit.SECONDS);
        Assert.assertFalse("Login with invalid creds should fail", success[0]);
    }
}