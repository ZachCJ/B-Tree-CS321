package cs321.btree;

import java.util.Arrays;
import java.util.Objects;

/**
 * A class that represents a node in a BTree. A node can be a leaf or an internal node.
 * @author Zach Johnston
 * @author Cheikh Lame
 * @author caleb-wells
 */
public class BTreeNode {

    private final int degree;
    private final TreeObject[] keys;
    private final BTreeNode[] children;
    private int numKeys;
    private boolean isLeaf;
    private long address;
    private long parentAddress;
    private final long[] childrenAddresses;

    public BTreeNode(int degree) {
        this.degree = degree;
        this.keys = new TreeObject[2 * degree - 1];
        this.children = new BTreeNode[2 * degree];
        this.childrenAddresses = new long[2 * degree];
        this.numKeys = 0;
        this.isLeaf = true;
    }

    public BTreeNode(int degree, TreeObject[] keys) {
        this(degree);
        int lengthToCopy = Math.min(keys.length, this.keys.length);
        System.arraycopy(keys, 0, this.keys, 0, lengthToCopy);
        this.numKeys = (int) Arrays.stream(this.keys).filter(Objects::nonNull).count();
        this.isLeaf = true;
    }

    public BTreeNode(int degree, BTreeNode[] children) {
        this(degree);
        int lengthToCopy = Math.min(children.length, this.children.length);
        System.arraycopy(children, 0, this.children, 0, lengthToCopy);
        this.isLeaf = false; // A node with children is not a leaf
    }

    public BTreeNode(int degree, TreeObject[] keys, BTreeNode[] children) {
        this(degree);
        // Copy keys
        int keysLengthToCopy = Math.min(keys.length, this.keys.length);
        System.arraycopy(keys, 0, this.keys, 0, keysLengthToCopy);

        // Copy children
        int childrenLengthToCopy = Math.min(children.length, this.children.length);
        System.arraycopy(children, 0, this.children, 0, childrenLengthToCopy);

        // Update numKeys
        this.numKeys = (int) Arrays.stream(this.keys).filter(Objects::nonNull).count();
        this.isLeaf = false; // A node with children is not a leaf
    }

    // Getters and setters for keys
    public TreeObject getTreeObject(int index) {
        if (index < 0 || index >= this.keys.length) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + this.keys.length + ".");
        }

        return keys[index];
    }

    public void setTreeObject(int index, TreeObject obj) {
        if (index < 0 || index >= this.keys.length) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + this.keys.length + ".");
        }

        keys[index] = obj;

        if (obj != null) {
            numKeys = Math.max(numKeys, index + 1);
        } else {
            // Recalculate numKeys
            numKeys = (int) Arrays.stream(this.keys).filter(Objects::nonNull).count();
        }
    }

    public void setTreeObjects(TreeObject[] treeObjects) {
        int lengthToCopy = Math.min(treeObjects.length, this.keys.length);
        System.arraycopy(treeObjects, 0, this.keys, 0, lengthToCopy);

        // Clear remaining slots if any
        for (int i = lengthToCopy; i < this.keys.length; i++) {
            this.keys[i] = null;
        }

        this.numKeys = (int) Arrays.stream(this.keys).filter(Objects::nonNull).count();
    }

    public int getNumberOfTreeObjects() {
        return numKeys;
    }

    public void setNumberOfTreeObjects(int numKeys) {
        this.numKeys = numKeys;
    }

    // Getters and setters for children
    public BTreeNode getChild(int index) {
        if (index < 0 || index >= this.children.length) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + this.children.length + ".");
        }

        return children[index];
    }

    public void setChild(int index, BTreeNode child) {
        if (index < 0 || index >= this.children.length) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + this.children.length + ".");
        }

        children[index] = child;

        if (child != null) {
            childrenAddresses[index] = child.getAddress();
            child.setParentAddress(this.address);
            this.isLeaf = false; // If we have children, this node is not a leaf
        }
    }

    public long getChildAddress(int index) {
        if (index < 0 || index >= this.childrenAddresses.length) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + this.childrenAddresses.length + ".");
        }

        return childrenAddresses[index];
    }

    public void setChildAddress(long address, int index) {
        if (index < 0 || index >= this.childrenAddresses.length) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + this.childrenAddresses.length + ".");
        }

        childrenAddresses[index] = address;
    }

    public BTreeNode[] getChildren() {
        return children;
    }

    public TreeObject[] getTreeObjects() {
        return keys;
    }

    public boolean isLeaf() {
        return isLeaf;
    }

    public void setLeaf(boolean isLeaf) {
        this.isLeaf = isLeaf;
    }

    public int getDegree() {
        return degree;
    }

    public boolean isTreeObjectsEmpty() {
        return numKeys == 0;
    }

    public long getAddress() {
        return address;
    }

    public void setAddress(long address) {
        this.address = address;
    }

    public long getParentAddress() {
        return parentAddress;
    }

    public void setParentAddress(long parentAddress) {
        this.parentAddress = parentAddress;
    }

    public int getBYTES() {
        int keySize = (32 * Character.BYTES) + Long.BYTES;
        int maxKeys = 2 * degree - 1;
        int childPointerSize = Long.BYTES;
        int maxChildren = 2 * degree;
        int leafFlagSize = 1;
        int parentAddressSize = Long.BYTES;

        return Integer.BYTES + (maxKeys * keySize) + leafFlagSize + parentAddressSize + (maxChildren * childPointerSize);
    }

    public int getNumKeys() {
        return numKeys;
    }

    public void setNumKeys(int numKeys) {
        this.numKeys = numKeys;
    }

    public void setKey(int index, TreeObject key) {
        keys[index] = key;
    }

    public TreeObject getKey(int index) {
        return keys[index];
    }
}