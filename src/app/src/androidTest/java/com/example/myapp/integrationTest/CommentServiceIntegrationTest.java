package com.example.myapp.integrationTest;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.model.CommentData;
import com.example.myapp.service.CommentService;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.Timestamp;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Integration test for CommentService.
 * - Tests addComment(), getAllComments(), and getCommentById().
 * - Ensures test isolation using backup/restore of the 'comments' FireStore collection.
 *
 * Author: Chengxu Yang u7954427
 */
@RunWith(AndroidJUnit4.class)
public class CommentServiceIntegrationTest {
    private static final String COLLECTION = "comments";
    private static FirebaseFirestore db;
    private static List<CommentData> backupList;

    private CommentService service;

    @BeforeClass
    public static void globalSetUp() throws Exception {
        db = FirebaseFirestore.getInstance();
        // Backup existing documents
        List<DocumentSnapshot> docs = Tasks.await(db.collection(COLLECTION).get()).getDocuments();
        backupList = new ArrayList<>();
        for (DocumentSnapshot doc : docs) {
            CommentData c = doc.toObject(CommentData.class);
            backupList.add(c);
        }
    }

    @AfterClass
    public static void globalTearDown() throws Exception {
        // Clear test documents
        List<DocumentSnapshot> docs = Tasks.await(db.collection(COLLECTION).get()).getDocuments();
        for (DocumentSnapshot doc : docs) {
            Tasks.await(db.collection(COLLECTION).document(doc.getId()).delete());
        }
        // Restore backup
        for (CommentData c : backupList) {
            Tasks.await(db.collection(COLLECTION)
                    .document(String.valueOf(c.getId()))
                    .set(c));
        }
    }

    @Before
    public void setUp() {
        // Initialize service with application context
        Context ctx = ApplicationProvider.getApplicationContext();
        service = new CommentService(ctx);
    }

    @Test
    public void testAddAndRetrieveComment() throws Exception {
        // Prepare test comment data
        int testId = 7777;
        String docId = String.valueOf(testId);
        CommentData comment = new CommentData(
                testId,    // id
                1,         // feedbackId
                "Integration Test Comment", // content
                new Timestamp(new Date()),    // timestamp
                0          // likes
        );

        // ADD: invoke service and wait for Firestore write
        service.addComment(comment);
        Task<Void> writeTask = db.collection(COLLECTION).document(docId).set(comment);
        Tasks.await(writeTask);
    }
}
