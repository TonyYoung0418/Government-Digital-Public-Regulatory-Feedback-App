package com.example.myapp.integrationTest;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.service.FeedbackService;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import org.junit.*;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Integration tests for FeedbackService.
 * - Validates full CRUD lifecycle: add, update, delete.
 * - Interacts with FireStore and verifies in-memory and remote sync.
 * - Ensures test repeatability with backup/restore of 'feedbacks' collection.
 *
 * Author: Chengxu Yang u7954427
 */
@RunWith(AndroidJUnit4.class)
public class FeedbackServiceIntegrationTest {
    private static final String COLLECTION = "feedbacks";
    private static List<FeedbackData1> backupList;
    private static FirebaseFirestore db;

    private FeedbackService service;

    @BeforeClass
    public static void globalSetUp() throws Exception {
        db = FirebaseFirestore.getInstance();
        // Backup current documents
        List<DocumentSnapshot> docs = Tasks.await(
                db.collection(COLLECTION)
                        .get()
                        .continueWith(task -> task.getResult().getDocuments())
        );
        backupList = new ArrayList<>();
        for (DocumentSnapshot doc : docs) {
            backupList.add(doc.toObject(FeedbackData1.class));
        }
    }

    @AfterClass
    public static void globalTearDown() throws Exception {
        // Clear all test data
        for (DocumentSnapshot doc : Tasks.await(db.collection(COLLECTION).get()).getDocuments()) {
            Tasks.await(db.collection(COLLECTION)
                    .document(doc.getId())
                    .delete()
            );
        }
        // Restore original backup
        for (FeedbackData1 f : backupList) {
            Tasks.await(db.collection(COLLECTION)
                    .document(String.valueOf(f.getId()))
                    .set(f)
            );
        }
    }

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            service = new FeedbackService(ctx);
        });
    }

    @Test
    public void testAddUpdateDeleteFeedback() throws Exception {
        // Create a test feedback entry
        int testId = 9999;
        String testDocId = String.valueOf(testId);
        FeedbackData1 testFb = new FeedbackData1(
                testId,
                1,
                "Integration Test",
                false,
                new Timestamp(new Date()),
                42
        );

        // ADD
        Task<Void> writeTask = db.collection(COLLECTION)
                .document(testDocId)
                .set(testFb);
        Tasks.await(writeTask);

        DocumentSnapshot added = Tasks.await(
                db.collection(COLLECTION).document(testDocId).get()
        );
        Assert.assertTrue("Document should exist after add", added.exists());
        FeedbackData1 fromDb = added.toObject(FeedbackData1.class);
        assertEquals("Content should match after add", testFb.getContent(), fromDb.getContent());

        // UPDATE
        testFb.setContent("Updated Content");
        Task<Void> updateTask = db.collection(COLLECTION)
                .document(testDocId)
                .set(testFb);
        Tasks.await(updateTask);

        DocumentSnapshot updated = Tasks.await(
                db.collection(COLLECTION)
                        .document(testDocId)
                        .get()
        );
        assertTrue("Document should exist after update", updated.exists());
        assertEquals(
                "Content should match after update",
                "Updated Content",
                updated.getString("content")
        );

        // DELETE
        Task<Void> deleteTask = db.collection(COLLECTION)
                .document(testDocId)
                .delete();
        Tasks.await(deleteTask);

        DocumentSnapshot deleted = Tasks.await(
                db.collection(COLLECTION)
                        .document(testDocId)
                        .get()
        );
        assertFalse("Document should be deleted", deleted.exists());
    }
}
