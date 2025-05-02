package com.example.myapp.util;

import com.example.myapp.model.DataItem;

import java.util.ArrayList;
import java.util.List;

/**
 * AVLTree implementation that tracks the number of nodes (size).
 */
public class AVLTree {
    /**
     * Internal node structure for AVL tree
     */
    private class Node {
        DataItem data;
        Node left;
        Node right;
        int height;

        Node(DataItem item) {
            this.data = item;
            this.height = 1;
        }
    }

    private Node root;
    private int size;  // Total number of nodes in the tree

    /**
     * Constructs an empty AVLTree.
     */
    public AVLTree() {
        this.root = null;
        this.size = 0;
    }

    /**
     * Returns the number of elements in the tree.
     */
    public int getSize() {
        return size;
    }

    /**
     * Checks if the tree is empty.
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the height of a node (0 if null).
     */
    private int height(Node node) {
        return (node == null) ? 0 : node.height;
    }

    /**
     * Computes the balance factor of a node.
     * Positive if left-heavy, negative if right-heavy.
     */
    private int getBalance(Node node) {
        if (node == null) return 0;
        return height(node.left) - height(node.right);
    }

    /**
     * Performs right rotation around the given node.
     * Returns the new root after rotation.
     */
    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        // Update heights
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        return x;
    }

    /**
     * Performs left rotation around the given node.
     * Returns the new root after rotation.
     */
    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        // Update heights
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;

        return y;
    }

    /**
     * Inserts an item into the AVL tree. If the item ID already exists, no insertion is performed.
     */
    public void insert(DataItem item) {
        if (search(item.getId()) == null) {
            root = insertNode(root, item);
            size++;
        }
    }

    /**
     * Helper method to recursively insert a node and balance the tree.
     */
    private Node insertNode(Node node, DataItem item) {
        if (node == null) {
            return new Node(item);
        }

        int key = item.getId();
        if (key < node.data.getId()) {
            node.left = insertNode(node.left, item);
        } else if (key > node.data.getId()) {
            node.right = insertNode(node.right, item);
        } else {
            // Duplicate key, do not insert
            return node;
        }

        // Update height
        node.height = Math.max(height(node.left), height(node.right)) + 1;

        // Check balance factor
        int balance = getBalance(node);

        // Left-Left case
        if (balance > 1 && key < node.left.data.getId()) {
            return rotateRight(node);
        }

        // Left-Right case
        if (balance > 1 && key > node.left.data.getId()) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Right-Right case
        if (balance < -1 && key > node.right.data.getId()) {
            return rotateLeft(node);
        }

        // Right-Left case
        if (balance < -1 && key < node.right.data.getId()) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    /**
     * Deletes a node with the specified ID from the AVL tree. Updates size if deletion occurs.
     */
    public void delete(int id) {
        if (search(id) != null) {
            root = deleteNode(root, id);
            size--;
        }
    }

    /**
     * Helper method to recursively delete a node and balance the tree.
     */
    private Node deleteNode(Node node, int id) {
        if (node == null) {
            return null;
        }

        if (id < node.data.getId()) {
            node.left = deleteNode(node.left, id);
        } else if (id > node.data.getId()) {
            node.right = deleteNode(node.right, id);
        } else {
            // Node with only one child or no child
            if (node.left == null) {
                return node.right;
            } else if (node.right == null) {
                return node.left;
            }

            // Node with two children: get inorder successor (smallest in right subtree)
            Node successor = findMin(node.right);
            node.data = successor.data;
            node.right = deleteNode(node.right, successor.data.getId());
        }

        // Update height
        node.height = Math.max(height(node.left), height(node.right)) + 1;

        // Balance the node
        int balance = getBalance(node);

        // Left-Left case
        if (balance > 1 && getBalance(node.left) >= 0) {
            return rotateRight(node);
        }

        // Left-Right case
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Right-Right case
        if (balance < -1 && getBalance(node.right) <= 0) {
            return rotateLeft(node);
        }

        // Right-Left case
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    /**
     * Finds the node with the minimum key in a subtree.
     */
    private Node findMin(Node node) {
        Node current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    /**
     * Searches for a DataItem by ID. Returns the DataItem if found, otherwise null.
     */
    public DataItem search(int id) {
        Node node = searchNode(root, id);
        return (node != null) ? node.data : null;
    }

    /**
     * Helper method to search recursively in the BST structure.
     */
    private Node searchNode(Node node, int id) {
        if (node == null || node.data.getId() == id) {
            return node;
        }
        if (id < node.data.getId()) {
            return searchNode(node.left, id);
        } else {
            return searchNode(node.right, id);
        }
    }

    public List<DataItem> inOrder() {
        List<DataItem> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    // helper
    private void inOrder(Node node, List<DataItem> list) {
        if (node == null) return;
        inOrder(node.left, list);    // traverse left subtree
        list.add(node.data);         // visit this node
        inOrder(node.right, list);   // traverse right subtree
    }
}
