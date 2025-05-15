package com.example.myapp.unitTest;

import com.example.myapp.model.*;
import com.example.myapp.util.AVLTree;
import com.google.firebase.Timestamp;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for the AVLTree utility class.
 *
 * Tests cover:
 * - Basic tree initialization and emptiness checks
 * - Insertion and retrieval of various DataItem subclasses
 * - In-order traversal correctness
 * - Deletion and structural integrity of the tree after removal
 *
 * Author: Yijia Wang (u7952272)
 */
public class AVLTreeTest {

    private AVLTree tree;
    private CategoryData cat;
    private RegulationData reg;
    private FeedbackData1 fb;
    private CommentData comment;
    private AccountData account;
    private AdminData admin;
    private UserData user;

    /**
     * Initializes a new AVLTree instance and various DataItem types for reuse across tests.
     */
    @Before
    public void setUp() {
        tree = new AVLTree();

        cat = new CategoryData(3, "CategoryName", "img.png", "Category description");
        reg = new RegulationData(1, "RegulationName", 3, "Regulation content");
        Timestamp ts = new Timestamp(0, 0);
        fb = new FeedbackData1(2, 1, "Feedback content", true, ts, 100);
        comment = new CommentData(4, 2, "Comment content", ts, 200);
        account = new AccountData(5, "User Five", "five@example.com", "pass5");
        admin = new AdminData(6, "Admin Six", "six@example.com", "pass6");
        user = new UserData(7, "User Seven", "seven@example.com", "pass7", 1234567890L, "Intro Seven", false);
    }

    /**
     * Verifies the tree is initially empty and size is zero.
     */
    @Test
    public void testEmptyTree() {
        assertTrue("Tree should be empty initially", tree.isEmpty());
        assertEquals("Size should be 0 for empty tree", 0, tree.getSize());
    }

    /**
     * Inserts various DataItem subclasses into the tree,
     * and verifies they can all be searched by ID correctly.
     */
    @Test
    public void testInsertAndSearchAllTypes() {
        tree.insert(cat);
        tree.insert(reg);
        tree.insert(fb);
        tree.insert(comment);
        tree.insert(account);
        tree.insert(admin);
        tree.insert(user);

        assertFalse("Tree should not be empty after insertions", tree.isEmpty());
        assertEquals("Size should reflect number of inserted items", 7, tree.getSize());

        assertEquals(reg, tree.search(1));
        assertEquals(fb, tree.search(2));
        assertEquals(cat, tree.search(3));
        assertEquals(comment, tree.search(4));
        assertEquals(account, tree.search(5));
        assertEquals(admin, tree.search(6));
        assertEquals(user, tree.search(7));
        assertNull("Searching for non-existing ID should return null", tree.search(8));
    }

    /**
     * Tests the in-order traversal of the tree returns
     * all inserted elements in ascending ID order.
     */
    @Test
    public void testInOrderTraversalAllTypes() {
        tree.insert(cat);
        tree.insert(reg);
        tree.insert(fb);
        tree.insert(comment);
        tree.insert(account);
        tree.insert(admin);
        tree.insert(user);

        List<DataItem> expected = Arrays.asList(reg, fb, cat, comment, account, admin, user);
        List<DataItem> result = tree.inOrder();

        assertEquals("In-order traversal should return items sorted by ID", expected, result);
    }

    /**
     * Tests deletion of selected elements, verifies size and content are updated correctly.
     */
    @Test
    public void testDeleteVariousTypes() {
        tree.insert(reg);
        tree.insert(fb);
        tree.insert(cat);
        tree.insert(comment);
        tree.insert(account);
        tree.insert(admin);
        tree.insert(user);

        tree.delete(2); // Delete FeedbackData1
        tree.delete(5); // Delete AccountData

        assertEquals("Size should decrease after deletions", 5, tree.getSize());
        assertNull("Deleted feedback should no longer be found", tree.search(2));
        assertNull("Deleted account should no longer be found", tree.search(5));

        List<DataItem> expected = Arrays.asList(reg, cat, comment, admin, user);
        assertEquals("In-order traversal should exclude deleted items", expected, tree.inOrder());
    }
}