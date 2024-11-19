package cs321.btree;

public class BTreeNode {

    private TreeObject[] keys;
    private BTreeNode[] children;

    private final int degree;
    private final int maxKeys;
    private final int maxChildren;

    //Internally maintained variables
    private boolean leaf;
    private int numberOfKeys;
    private long address;


        //////////////////////////////
        //      Constructors        //
        //////////////////////////////
    
    public BTreeNode(int degree) {
        leaf = true; //Default
        this.degree = degree;
        maxKeys = (2 * degree) - 1;
        maxChildren = (2 * degree);
        numberOfKeys = 0;
        address = -1;
        keys = new TreeObject[maxKeys];
        children = new BTreeNode[maxChildren];
    }

    public BTreeNode(int degree, TreeObject[] keys) throws BTreeException {
        this(degree);
        if ( maxKeys >= keys.length) {
            System.arraycopy(keys, 0, this.keys, 0, keys.length);
        } else {
            throw new BTreeException("Too many keys");
        }
        countKeys();
    }

    public BTreeNode(int degree, BTreeNode[] children) throws BTreeException {
        this(degree);

        if ( maxChildren >= children.length) {
            System.arraycopy(children, 0, this.children, 0, children.length);
        } else {
            throw new BTreeException("Too many children");
        }

        if(isChildrenEmpty()) {
            leaf = true;
        } else {
            leaf = false;
        }
    }

    public BTreeNode(int degree, TreeObject[] keys, BTreeNode[] children) throws BTreeException {
        this(degree, keys); 

        if ( maxChildren >= children.length) {
            System.arraycopy(children, 0, this.children, 0, children.length);
        } else {
            throw new BTreeException("Too many children");
        }

        if(isChildrenEmpty()) {
            leaf = true;
        } else {
            leaf = false;
        }
    }

        //////////////////////////////////
        //          Get Methods         //
        //////////////////////////////////

    /**
     * Gives the keys array for the node
     * 
     * @return - The key array
     */
    public TreeObject[] getKeys() {
        return keys;
    }

    /**
     * Gives a target key for the index enterred
     * 
     * @param index - the index of the target key in the keys array
     * @return - the key at the specified index, it can be null
     * @throws IllegalArgumentException - thrown when the index is not in proper range
     */
    public TreeObject getKey(int index) throws IllegalArgumentException{
        if(index < 0 || index >= maxKeys) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + maxKeys +".");
        }
        return keys[index];
    }

    /**
     * Gives the children array
     * 
     * @return the children array
     */
    public BTreeNode[] getChildren() {
        return children;
    }

    /**
     * Gives a target child for the index enterred
     * 
     * @param index - the index of the target key in the keys array
     * @return - the child at the specified index, it can be null
     * @throws IllegalArgumentException - thrown when the index is not in proper range
     */
    public BTreeNode getChild(int index) throws IllegalArgumentException{
        if(index < 0 || index >= maxChildren) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + maxChildren +".");
        }
        return children[index]; 
    }

    /**
     * Tells whether the node is a leaf or not
     * 
     * @return - the leaf value
     */
    public boolean isLeaf() {
        return leaf;
    }

    /**
     * Gives the degree enterred for the node
     * 
     * @return - the degree value
     */
    public int getDegree() {
        return degree;
    }

    /**
     * Tells whether keys is all null
     * 
     * @return - true is keys is all null, false if not.
     */
    public boolean isKeysEmpty() {
        if(numberOfKeys == 0) {
            return true;
        }
        return false;
    }

    public int getNumberOfKeys() {
        return numberOfKeys;
    }

    public long getAddress() {
        return address;
    }


        //////////////////////////////////
        //          Set Methods         //
        //////////////////////////////////

    /**
     * Sets the keys array to newKeys as long as newKeys doesn't violate the max allowed keys
     *          The methods returns the previous keys array
     * 
     * @param newKeys - a TreeObject array that contains a new array of keys
     * @return - the old array of keys
     * @throws BTreeException - thrown if the newKeys array exceeds the max allowed keys
     */
    public TreeObject[] setKeys(TreeObject[] newKeys) throws BTreeException{
        TreeObject[] oldKeys = keys;
        if ( maxKeys >= newKeys.length) {
            System.arraycopy(newKeys, 0, keys, 0, newKeys.length);
        } else {
            throw new BTreeException("Too many keys");
        }
        countKeys();
        return oldKeys;
    }

    /**
     * Sets an index of keys to a new Key
     *      Returns the key that was in the index before
     *      index must be within bounds
     * 
     * @param index - an int that represents the index of the target key in keys
     * @param newKey - a TreeObject that will replace the key at index in keys
     * @return - the old key at the specified index in keys
     * @throws IllegalArgumentException - thrown if the index is not within bounds
     */
    public TreeObject setKey(int index, TreeObject newKey) throws IllegalArgumentException{
        if(index < 0 || index >= maxKeys) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + ((2 * degree) - 1) +".");
        }
        TreeObject oldKey = keys[index];
        keys[index] = newKey;

        if(oldKey == null && newKey != null) {
            numberOfKeys++;
        } else if (oldKey != null && newKey == null) {
            numberOfKeys--;
        }

        return oldKey;
    }

    /**
     * Sets the children array to newChildren as long as newChildren doesn't violate the max allowed children
     *          The methods returns the previous children array
     * 
     * @param newKeys - a BTreeNode array that contains a new array of children
     * @return - the old array of children
     * @throws BTreeException - thrown if the newChildren array exceeds the max allowed children
     */
    public BTreeNode[] setChildren(BTreeNode[] newChildren) throws BTreeException {
        BTreeNode[] oldChildren = children;
        if ( maxChildren >= newChildren.length) {
            System.arraycopy(newChildren, 0, children, 0, newChildren.length);
        } else {
            throw new BTreeException("Too many children");
        }

        if(isChildrenEmpty()) {
            leaf = true;
        } else {
            leaf = false;
        }
        return oldChildren;
    }

    /**
     * Sets an index of children to a new child
     *      Returns the child that was in the index before
     *      index must be within bounds
     * 
     * @param index - an int that represents the index of the target child in children
     * @param newChild - a BTreeNode that will replace the child at index in children
     * @return - the old child at the specified index in children
     * @throws IllegalArgumentException - thrown if the index is not within bounds
     */
    public BTreeNode setChild(int index, BTreeNode newChild) throws IllegalArgumentException {
        if(index < 0 || index >= maxChildren) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + (2 * degree) +".");
        }
        BTreeNode oldChild = children[index];
        children[index] = newChild;
        if(isChildrenEmpty()) {
            leaf = true;
        } else {
            leaf = false;
        }
        return oldChild;
    }

    /**
     * Sets the number of keys per node
     * 
     * @param n - an int that represents how many keys can be inserted per node
     */
    public void setNumberOfKeys(int n){
        numberOfKeys = n;
    }

    /**
     * Sets the leaf of a node
     * @param isLeaf - sets if the node is a leaf or not
     */
    public void setLeaf(boolean isLeaf) {
        this.leaf = isLeaf;
    }

    public void setAddress(long address){
        this.address = address;
    }
    

        //////////////////////////////////////
        //          Helper Methods          //
        //////////////////////////////////////

    /**
     * Tells whether children is all null
     *      A helper method to maintaining the status of leaf
     * 
     * @return - true is children is all null, false if not.
     */
    private boolean isChildrenEmpty() {
        for(int i = 0 ; i < maxChildren; i++) {
            if(children[i] != null) {
                return false;
            }
        }
        return true;
    }

    /**
     * 
     * @return
     */
    private void countKeys() {
        numberOfKeys = 0;
        for(int i = 0 ; i < maxKeys; i++) {
            if(keys[i] != null) {
                numberOfKeys++;
            }
        }
    }

       
        
}
