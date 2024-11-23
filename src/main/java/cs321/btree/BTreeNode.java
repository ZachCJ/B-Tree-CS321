package cs321.btree;

//TODO: Finish JavaDoc comments for the file
public class BTreeNode {

    private TreeObject[] treeObjects;
    private BTreeNode[] children;
    private long address;
    private long parent;
    private long[] childrenAddresses;

    private final int degree;
    private final int maxTreeObjects;
    private final int maxChildren;
    private final int BYTES; 

    //Internally maintained variables (means it won't have a set method)
    private boolean leaf;
    private int numberOfTreeObjects;


        //////////////////////////////
        //      Constructors        //
        //////////////////////////////
    
    public BTreeNode(int degree) {
        leaf = true;
        this.degree = degree;
        maxTreeObjects = (2 * degree) - 1;
        maxChildren = (2 * degree);
        numberOfTreeObjects = 0;
        address = -1;
        treeObjects = new TreeObject[maxTreeObjects];
        children = new BTreeNode[maxChildren];
        BYTES = Integer.BYTES + (TreeObject.getDiskSize() * maxTreeObjects)  + 1 + ((1 + maxChildren) * Long.BYTES);
    }

    public BTreeNode(int degree, TreeObject[] treeObjects, boolean onDisk, long nextDiskAddress) throws BTreeException{
        leaf = true;
        this.degree = degree;
        maxTreeObjects = (2 * degree) - 1;
        maxChildren = (2 * degree);
        numberOfTreeObjects = 0;
        this.treeObjects = new TreeObject[maxTreeObjects];
        children = new BTreeNode[maxChildren];

        if ( maxTreeObjects >= treeObjects.length) {
            System.arraycopy(treeObjects, 0, this.treeObjects, 0, treeObjects.length);
        } else {
            throw new BTreeException("Too many keys");
        }
        countTreeObjects();

        address = -1;
        parent = 0;
        childrenAddresses = new long[maxChildren];
        if(onDisk) {
            address = nextDiskAddress;
        }
        BYTES = Integer.BYTES + (TreeObject.getDiskSize() * maxTreeObjects)  + 1 + (2 * Long.BYTES) + (maxChildren * Long.BYTES);
    }

    public BTreeNode(int degree, TreeObject[] keys) throws BTreeException {
        this(degree);
        if ( maxTreeObjects >= keys.length) {
            System.arraycopy(keys, 0, this.treeObjects, 0, keys.length);
        } else {
            throw new BTreeException("Too many keys");
        }
        countTreeObjects();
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
    public TreeObject[] getTreeObjects() {
        return treeObjects;
    }

    /**
     * Gives a target key for the index enterred
     * 
     * @param index - the index of the target key in the keys array
     * @return - the key at the specified index, it can be null
     * @throws IllegalArgumentException - thrown when the index is not in proper range
     */
    public TreeObject getTreeObject(int index) throws IllegalArgumentException{
        if(index < 0 || index >= maxTreeObjects) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + maxTreeObjects +".");
        }
        return treeObjects[index];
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
    public boolean isTreeObjectsEmpty() {
        if(numberOfTreeObjects == 0) {
            return true;
        }
        return false;
    }

    public int getNumberOfTreeObjects() {
        return numberOfTreeObjects;
    }

    public long getAddress() {
        return address;
    }
    
    public int getBYTES() {
        return BYTES;
    }

    public long getParentAddress() {
        return parent;
    }

    public long getChildAddress(int index) {
        return childrenAddresses[index];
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
    public TreeObject[] setTreeObjects(TreeObject[] newKeys) throws BTreeException{
        TreeObject[] oldKeys = treeObjects;
        if ( maxTreeObjects >= newKeys.length) {
            System.arraycopy(newKeys, 0, treeObjects, 0, newKeys.length);
        } else {
            throw new BTreeException("Too many keys");
        }
        countTreeObjects();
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
    public TreeObject setTreeObject(int index, TreeObject newKey) throws IllegalArgumentException{
        if(index < 0 || index >= maxTreeObjects) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + ((2 * degree) - 1) +".");
        }
        TreeObject oldKey = treeObjects[index];
        treeObjects[index] = newKey;

        if(oldKey == null && newKey != null) {
            numberOfTreeObjects++;
        } else if (oldKey != null && newKey == null) {
            numberOfTreeObjects--;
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

    public void setAddress(long address) {
        this.address = address;
    }

    public void setParentAddress(long address) {
        parent = address;
    }

    public void setChildAddress(long address, int index) throws IllegalArgumentException {
        if(index < 0 || index >= maxChildren) {
            throw new IllegalArgumentException("Improper index: \n\tindex must be greater than -1 and less than " + (2 * degree) +".");
        }
        childrenAddresses[index] = address;
    }

    public void setLeaf(boolean newStatus) {  //For use in the diskMethods only
        leaf = newStatus;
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
    private void countTreeObjects() {
        numberOfTreeObjects = 0;
        for(int i = 0 ; i < maxTreeObjects; i++) {
            if(treeObjects[i] != null) {
                numberOfTreeObjects++;
            }
        }
    }       
        
}
