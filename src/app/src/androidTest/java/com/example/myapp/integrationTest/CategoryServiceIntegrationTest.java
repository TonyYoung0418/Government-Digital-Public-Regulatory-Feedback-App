package com.example.myapp.integrationTest;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.myapp.LocalData;
import com.example.myapp.factory_observer.RepositoryFactory;
import com.example.myapp.model.CategoryData;
import com.example.myapp.repository.DaoRepository;
import com.example.myapp.service.CategoryService;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import static org.junit.Assert.*;

import org.junit.*;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

/**
 * Integration test for CategoryService.
 * - Validates retrieval of all predefined categories.
 * - Ensures test isolation by backing up and restoring FireStore 'categories' collection.
 *
 * Author: Chengxu Yang u7954427
 */
@RunWith(AndroidJUnit4.class)
public class CategoryServiceIntegrationTest {
    private static final String COLLECTION = "categories";
    private static FirebaseFirestore db;
    private static List<CategoryData> backupList;

    private CategoryService service;

    @BeforeClass
    public static void globalSetUp() throws Exception {
        db = FirebaseFirestore.getInstance();
        // Backup existing docs
        List<DocumentSnapshot> docs = Tasks.await(db.collection(COLLECTION).get()).getDocuments();
        backupList = new ArrayList<>();
        for (DocumentSnapshot doc : docs) {
            backupList.add(doc.toObject(CategoryData.class));
        }
    }

    @AfterClass
    public static void globalTearDown() throws Exception {
        // Clear test data
        for (DocumentSnapshot doc : Tasks.await(db.collection(COLLECTION).get()).getDocuments()) {
            Tasks.await(db.collection(COLLECTION).document(doc.getId()).delete());
        }
        // Restore backup
        for (CategoryData item : backupList) {
            Tasks.await(db.collection(COLLECTION)
                    .document(String.valueOf(item.getId()))
                    .set(item));
        }
    }

    @Before
    public void setUp() throws Exception {

        DaoRepository<CategoryData> repo =
                RepositoryFactory.getDaoRepository("categories", CategoryData.class);
        Tasks.await(
                FirebaseFirestore.getInstance()
                        .collection("categories")
                        .get()
        );
        service = new CategoryService(repo);
    }

    @Test
    public void testGetAllCategories() throws Exception {
        List<CategoryData> list = service.getAllCategories();
        assertEquals("Should retrieve 6 categories", 6, list.size());
        int[] expectedIds = {1, 2, 3, 4, 5, 6};
        String[] expectedNames = {
                "Raising kids",
                "Living Arrangement",
                "Ageing",
                "Work",
                "Education",
                "Health"
        };
        for (int i = 0; i < expectedIds.length; i++) {
            CategoryData cd = list.get(i);
            assertEquals("ID mismatch at index " + i, expectedIds[i], cd.getId());
            assertEquals("Name mismatch at index " + i,
                    expectedNames[i], cd.getCategoryName());
        }
    }


}