package com.example.myapp.util;

import com.example.myapp.model.DataItem;

/**
 * Basic structure using AVL tree structure
 */
public class AVLTree {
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

    // acquire height of the node - a null node has 0 height
    private int height(Node node) {
        return (node == null) ? 0 : node.height;
    }

    // acquire balance factor
    private int getBalance(Node node) {
        if (node == null) return 0;
        return height(node.left) - height(node.right);
    }

    // right rotation
    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        // rotate
        x.right = y;
        y.left = T2;
        // assign new height
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        // return new root
        return x;
    }

    // left rotation
    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        // rotate
        y.left = x;
        x.right = T2;
        // assign new height
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        // return new root
        return y;
    }

    // insert a data set (By ID) into AVL tree
    public void insert(DataItem item) {
        root = insertNode(root, item);
    }

    private Node insertNode(Node node, DataItem item) {
        if (node == null) {
            return new Node(item);
        }
        // compare ID by DataItem
        int key = item.getId();
        if (key < node.data.getId()) {
            node.left = insertNode(node.left, item);
        } else if (key > node.data.getId()) {
            node.right = insertNode(node.right, item);
        } else {
            // if ID same, do not insert
            return node;
        }
        // new node height
        node.height = Math.max(height(node.left), height(node.right)) + 1;
        // check the BF
        int balance = getBalance(node);
        // left side lost balance
        if (balance > 1) {
            if (key < node.left.data.getId()) {
                // left-left
                return rotateRight(node);
            } else if (key > node.left.data.getId()) {
                // left-right
                node.left = rotateLeft(node.left);
                return rotateRight(node);
            }
        }
        // right side lost balance
        if (balance < -1) {
            if (key > node.right.data.getId()) {
                // right-right
                return rotateLeft(node);
            } else if (key < node.right.data.getId()) {
                // right-left
                node.right = rotateRight(node.right);
                return rotateLeft(node);
            }
        }
        return node;
    }

    // search data set by ID
    public DataItem search(int id) {
        Node node = searchNode(root, id);
        return (node != null) ? node.data : null;
    }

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
}
