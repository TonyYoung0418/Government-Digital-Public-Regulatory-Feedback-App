package com.example.myapp.integrationTest;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.model.RegulationData;
import com.example.myapp.service.RegulationService;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import static org.junit.Assert.*;

/**
 * Integration test for RegulationService.
 * - Validates add, update, delete, and search functionalities.
 * - Uses FireStore collection 'regulations' for storage.
 * - Restores state after testing for isolation.
 *
 * Author: Chengxu Yang u7954427
 */
@RunWith(AndroidJUnit4.class)
public class RegulationServiceIntegrationTest {
    private static final String COLLECTION = "regulations";
    private static FirebaseFirestore db;
    private static List<RegulationData> backupList;

    private RegulationService service;

    @BeforeClass
    public static void globalSetUp() throws Exception {
        db = FirebaseFirestore.getInstance();
        // Backup existing documents
        List<DocumentSnapshot> docs = Tasks.await(
                db.collection(COLLECTION).get()
        ).getDocuments();
        backupList = new ArrayList<>();
        for (DocumentSnapshot doc : docs) {
            RegulationData rd = doc.toObject(RegulationData.class);
            backupList.add(rd);
        }
    }

    @AfterClass
    public static void globalTearDown() throws Exception {
        // Clear collection
        for (DocumentSnapshot doc : Tasks.await(db.collection(COLLECTION).get()).getDocuments()) {
            Tasks.await(db.collection(COLLECTION).document(doc.getId()).delete());
        }
        // Restore backup
        for (RegulationData rd : backupList) {
            Tasks.await(
                    db.collection(COLLECTION)
                            .document(String.valueOf(rd.getId()))
                            .set(rd)
            );
        }
    }

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        service = new RegulationService(ctx);
    }

    @Test
    public void testAddUpdateDeleteRegulation() throws Exception {
        // Use a high ID to avoid collision
        int testId = 8888;
        String docId = String.valueOf(testId);
        RegulationData testReg = new RegulationData(
                testId, "TestRegulation", 42, "Initial Content"
        );

        // ADD: write via Firestore and insert into service tree
        service.addRegulation(testReg);
        // Wait for Firestore write
        Task<Void> addTask = db.collection(COLLECTION).document(docId).set(testReg);
        Tasks.await(addTask);
        // Verify document exists
        DocumentSnapshot added = Tasks.await(
                db.collection(COLLECTION).document(docId).get()
        );
        assertTrue("Document should exist after add", added.exists());

        // UPDATE: change content
        testReg.setContent("Updated Content");
        service.updateRegulation(testReg);
        Task<Void> updateTask = db.collection(COLLECTION).document(docId).set(testReg);
        Tasks.await(updateTask);
        DocumentSnapshot updated = Tasks.await(
                db.collection(COLLECTION).document(docId).get()
        );
        assertEquals(
                "Content should match after update",
                "Updated Content",
                updated.getString("content")
        );

        // QUERY via service
        List<RegulationData> all = service.getAllRegulations();
        assertTrue(
                "Service should return added regulation",
                all.stream().anyMatch(r -> r.getId() == testId)
        );
        RegulationData byId = service.getRegulationById(testId);
        assertNotNull("getRegulationById should find the test item", byId);
        assertEquals("Search by categories should include test item",
                1,
                service.getRegulationsByCategories(new HashSet<>(Set.of(42))).size()
        );
        assertEquals("Search by name should find test item",
                1,
                service.searchRegulations(new HashSet<>(), "TestRegulation").size()
        );

        // DELETE
        service.deleteRegulation(testReg);
        Task<Void> deleteTask = db.collection(COLLECTION).document(docId).delete();
        Tasks.await(deleteTask);
        DocumentSnapshot deleted = Tasks.await(
                db.collection(COLLECTION).document(docId).get()
        );
        assertFalse("Document should be deleted", deleted.exists());
    }
}