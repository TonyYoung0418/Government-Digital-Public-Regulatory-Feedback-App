package com.example.myapp.util;

import com.example.myapp.model.DataItem;
import java.util.ArrayList;
import java.util.List;

/**
 * A self-balancing binary search tree (AVL Tree) implementation for storing DataItem objects.
 * Supports insert, delete, search, and in-order traversal with height balancing.
 *
 * Author:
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

    /** Returns the number of elements in the tree. */
    public int getSize() { return size; }

    /** Returns true if the tree is empty. */
    public boolean isEmpty() { return size == 0; }

    /** Inserts a DataItem by ID if it doesn't already exist. */
    public void insert(DataItem item) {
        if (search(item.getId()) == null) {
            root = insertNode(root, item);
            size++;
        }
    }

    /** Deletes the DataItem with the given ID if it exists. */
    public void delete(int id) {
        if (search(id) != null) {
            root = deleteNode(root, id);
            size--;
        }
    }

    /** Searches for a DataItem by ID. */
    public DataItem search(int id) {
        Node node = searchNode(root, id);
        return (node != null) ? node.data : null;
    }

    /** Returns all DataItems in sorted order by ID. */
    public List<DataItem> inOrder() {
        List<DataItem> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    // --- Internal helpers below this line ---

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

    private Node rotateRight(Node y) {
        Node x = y.left, T2 = x.right;
        x.right = y; y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right, T2 = y.left;
        y.left = x; x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    private Node findMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    private Node searchNode(Node node, int id) {
        if (node == null || node.data.getId() == id) return node;
        return (id < node.data.getId())
                ? searchNode(node.left, id)
                : searchNode(node.right, id);
    }

    private int height(Node node) { return node == null ? 0 : node.height; }

    private int getBalance(Node node) {
        return (node == null) ? 0 : height(node.left) - height(node.right);
    }

    private void inOrder(Node node, List<DataItem> list) {
        if (node == null) return;
        inOrder(node.left, list);
        list.add(node.data);
        inOrder(node.right, list);
    }
}