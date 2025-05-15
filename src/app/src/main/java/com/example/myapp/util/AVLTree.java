package com.example.myapp.util;

import com.example.myapp.model.DataItem;
import java.util.ArrayList;
import java.util.List;

/**
 * A self-balancing binary search tree (AVL Tree) implementation for storing DataItem objects.
 * Supports insert, delete, search, and in-order traversal with height balancing.
 *
 * Author: Yijia Wang (u7952272)
 */
public class AVLTree {
    private class Node {
        DataItem data;
        Node left, right;
        int height;

        Node(DataItem item) {
            this.data = item;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    /**
     * Gets the total number of nodes currently in the AVL tree.
     * @return The number of elements stored.
     */
    public int getSize() { return size; }

    /**
     * Checks whether the AVL tree contains any elements.
     * @return true if the tree is empty, false otherwise.
     */
    public boolean isEmpty() { return size == 0; }

    /**
     * Inserts a new DataItem into the AVL tree based on its ID.
     * Balances the tree after insertion if needed.
     * Duplicate IDs are ignored.
     * @param item The data item to be inserted.
     */
    public void insert(DataItem item) {
        if (search(item.getId()) == null) {
            root = insertNode(root, item);
            size++;
        }
    }

    /**
     * Deletes the DataItem from the tree with the specified ID.
     * Rebalances the tree after deletion.
     * @param id The unique identifier of the DataItem to delete.
     */
    public void delete(int id) {
        if (search(id) != null) {
            root = deleteNode(root, id);
            size--;
        }
    }

    /**
     * Searches the AVL tree for a DataItem by its ID.
     * @param id The unique identifier to search for.
     * @return The matching DataItem, or null if not found.
     */
    public DataItem search(int id) {
        Node node = searchNode(root, id);
        return (node != null) ? node.data : null;
    }

    /**
     * Returns a list of all DataItems in ascending order of IDs.
     * Uses in-order traversal.
     * @return List of sorted DataItems.
     */
    public List<DataItem> inOrder() {
        List<DataItem> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    // --- Internal helpers below this line ---

    /**
     * Recursively inserts a new node into the subtree rooted at the given node.
     * Balances the subtree if needed.
     * @param node The root of the subtree.
     * @param item The DataItem to insert.
     * @return The new root of the subtree.
     */
    private Node insertNode(Node node, DataItem item) {
        if (node == null) return new Node(item);
        int key = item.getId();

        if (key < node.data.getId()) {
            node.left = insertNode(node.left, item);
        } else if (key > node.data.getId()) {
            node.right = insertNode(node.right, item);
        } else {
            return node; // duplicate
        }

        node.height = Math.max(height(node.left), height(node.right)) + 1;
        return balance(node, key);
    }

    /**
     * Recursively deletes a node with the given ID from the subtree rooted at the given node.
     * Ensures the AVL property is maintained.
     * @param node The root of the subtree.
     * @param id The ID to delete.
     * @return The new root of the subtree.
     */
    private Node deleteNode(Node node, int id) {
        if (node == null) return null;

        if (id < node.data.getId()) {
            node.left = deleteNode(node.left, id);
        } else if (id > node.data.getId()) {
            node.right = deleteNode(node.right, id);
        } else {
            if (node.left == null) return node.right;
            else if (node.right == null) return node.left;

            Node successor = findMin(node.right);
            node.data = successor.data;
            node.right = deleteNode(node.right, successor.data.getId());
        }

        node.height = Math.max(height(node.left), height(node.right)) + 1;
        return balance(node, id);
    }

    /**
     * Rebalances the subtree rooted at the given node after an insertion.
     * Applies AVL tree rotations based on the balance factor and the inserted key.
     *
     * Cases handled:
     * - Left Left (LL): Single right rotation
     * - Left Right (LR): Left rotation on left child, then right rotation
     * - Right Right (RR): Single left rotation
     * - Right Left (RL): Right rotation on right child, then left rotation
     *
     * @param node The current root of the subtree to balance.
     * @param key  The ID of the newly inserted item, used to determine rotation direction.
     * @return The new root node of the balanced subtree.
     */
    private Node balance(Node node, int key) {
        int balance = getBalance(node);
        if (balance > 1 && key < node.left.data.getId()) return rotateRight(node);
        if (balance > 1 && key > node.left.data.getId()) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1 && key > node.right.data.getId()) return rotateLeft(node);
        if (balance < -1 && key < node.right.data.getId()) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    /**
     * Performs a right rotation on the given node.
     * Used for balancing left-heavy subtrees.
     * @param y The unbalanced node.
     * @return The new root after rotation.
     */
    private Node rotateRight(Node y) {
        Node x = y.left, T2 = x.right;
        x.right = y; y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    /**
     * Performs a left rotation on the given node.
     * Used for balancing right-heavy subtrees.
     * @param x The unbalanced node.
     * @return The new root after rotation.
     */
    private Node rotateLeft(Node x) {
        Node y = x.right, T2 = y.left;
        y.left = x; x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    /**
     * Finds the node with the minimum key (ID) in the given subtree.
     * This is always the left-most node in a binary search tree.
     *
     * @param node The root of the subtree to search.
     * @return The node with the smallest key in the subtree.
     */
    private Node findMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    /**
     * Recursively searches for a node with the given ID starting from the given node.
     * @param node The root of the subtree.
     * @param id The ID to find.
     * @return The matching node, or null if not found.
     */
    private Node searchNode(Node node, int id) {
        if (node == null || node.data.getId() == id) return node;
        return (id < node.data.getId())
                ? searchNode(node.left, id)
                : searchNode(node.right, id);
    }

    /**
     * Gets the height of the given node.
     * @param node The node to check.
     * @return The height, or 0 if node is null.
     */
    private int height(Node node) { return node == null ? 0 : node.height; }

    /**
     * Calculates the balance factor of the given node.
     * Balance = height(left) - height(right).
     * @param node The node to evaluate.
     * @return The balance factor.
     */
    private int getBalance(Node node) {
        return (node == null) ? 0 : height(node.left) - height(node.right);
    }

    /**
     * Performs an in-order traversal on the subtree rooted at the given node.
     * Visits nodes in ascending order of IDs and adds each DataItem to the list.
     *
     * @param node The root node of the current subtree.
     * @param list The list to collect the traversed DataItems.
     */
    private void inOrder(Node node, List<DataItem> list) {
        if (node == null) return;
        inOrder(node.left, list);
        list.add(node.data);
        inOrder(node.right, list);
    }
}