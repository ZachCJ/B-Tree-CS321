package cs321.btree;

public class BTreeNode {

    private TreeObject[] keys;
    private BTreeNode[] children;
    private boolean leaf;
    private int degree;

    //////////////////////////////
    //      Constructors        //
    //////////////////////////////
    
    //To simplify the other constructors
    private BTreeNode() {
        leaf = false; //Default
    }
    
    public BTreeNode(int degree) {
        this();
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



}
