package cs321.btree;

import java.io.IOException;

public class BTreeNode {

    private TreeObject[] keys;
    private BTreeNode[] children;
    private boolean leaf;
    private int degree;

    //////////////////////////////
    //      Constructors        //
    //////////////////////////////
    
    //To simplify the other constructors
    
    public BTreeNode(int degree) {
        leaf = false; //Default
        this.degree = degree;
        keys = new TreeObject[(2 * degree) - 2];
        children = new BTreeNode[(2 * degree) - 1];
    }

    public BTreeNode(int degree, TreeObject[] keys) throws BTreeException {
        this(degree);

        if ( (2 * degree) - 1 <= keys.length) {
            System.arraycopy(keys, 0, this.keys, 0, keys.length);
        } else {
            throw new BTreeException("Too many keys");
        }
    }

    public BTreeNode(int degree, BTreeNode[] children) throws BTreeException {
        this(degree);

        if ( (2 * degree) <= children.length) {
            System.arraycopy(children, 0, this.children, 0, children.length);
        } else {
            throw new BTreeException("Too many children");
        }
    }

    public BTreeNode(int degree, TreeObject[] keys, BTreeNode[] children) throws BTreeException {
        this(degree, keys); //Can't use two constructors in one

        if ( (2 * degree) <= children.length) {
            System.arraycopy(children, 0, this.children, 0, children.length);
        } else {
            throw new BTreeException("Too many children");
        }
    }

    //////////////////////////
    //      Get Methods     //
    //////////////////////////

    public TreeObject[] getKeys() {
        return keys;
    }

    public TreeObject getKey(int index) throws IllegalArgumentException{
        if(index <= 0 || index > (2 * degree) - 2) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + ((2 * degree) - 1) +".");
        }
        return keys[index];
    }

    public BTreeNode[] getChildren() {
        return children;
    }

    public BTreeNode getChild(int index) {
        if(index <= 0 || index > (2 * degree) - 1) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + (2 * degree) +".");
        }
        return children[index]; 
    }

    public boolean isLeaf() {
        return leaf;
    }

    public int getDegree() {
        return degree;
    }

    //////////////////////////
    //      Set Methods     //
    //////////////////////////

    public TreeObject[] setKeys(TreeObject[] newKeys) {
        TreeObject[] oldKeys = keys;

        return oldKeys;
    }

    public TreeObject setKey(int index, TreeObject newKey) {
        TreeObject oldKey = keys[index];

        return oldKey;
    }

    public BTreeNode[] setChildren(BTreeNode[] newChildren) {
        BTreeNode[] oldChildren = children;
        
        return oldChildren;
    }

    public BTreeNode setChild(int index, BTreeNode newChild) {
        BTreeNode oldChild = children[index];

        return oldChild;
    }

    public void changeLeafStatus() {
        leaf = !leaf;
    }

}
