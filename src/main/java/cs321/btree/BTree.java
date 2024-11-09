package cs321.btree;

public class BTree implements BTreeInterface
{
    private int t;
    private Node root;

   

    /**
     * Inner BTreeNode class
     */
    private class Node {
        int n;
        TreeObject[] keys;
        Node[] children;
        boolean leaf;

        Node(boolean leaf) {
            this.leaf = leaf;
            this.keys = new TreeObject[2*t - 1]; //Max keys is 2t - 1
            this.children = new Node[2*t]; //Max children is 2t
            this.n = 0;
        }

        void move() {
            int i;
            for (i = 0; i < n; i++) {
                if (!leaf) {
                    children[i].move();
                }
            }
            if (!leaf) {
                children[i].move();
            }
        }
    }

    private Node allocateNode(boolean leaf) {
        return new Node(leaf);
    }
    
    /**
     * Inserts a new key into the B-tree.
     * @param k key to be inserted.
     */
    public void insert(TreeObject k) throws IOException{
        if(root.n == (2*t - 1)){
            splitRoot();
            int i = 0;
            if(root.keys[0].compareTo(k) < 0)
            i++;
            insertNonFull(root.children[i], k);
        } else {
            insertNonFull(root, k);
        }
    }

    public void splitRoot() throws IOException{
        
        Node s = allocateNode();

        s.leaf = false;

        s.children[0] = root;

        root = s;

        splitChild(s, 0);
    }

    public void splitChild(Node x, int i) throws IOException{
        Node y = x.children[i];

        Node z = allocateNode(y.leaf);
        z.n = t-1;

        for(int j = 0; j < t - 2; j++){
            z.keys[j] = y.keys[j+t];
        }

        if(!y.leaf){
            for(int j = 0; j < t; j++){
                z.children[j] = y.children[j+t];
            }
        }

        y.n = t-1;

        for(int j = x.n - 1; j>=1; j--){
            x.keys[j+1] = x.keys[j];
        }

        x.keys[i] = y.keys[t-1];

        x.n = x.n + 1;
    }

    public void insertNonFull(Node x, TreeObject k) throws IOException{
        int i = x.n - 1;

        if(x.leaf) {

            while(i >= 0 && k.compareTo(x.keys[i]) < 0){
                x.keys[i+1] = x.keys[i];
                i--;
            }

            x.keys[i+1] = k;
            x.n++;

            diskWrite(x);
        } else {
            while(i >= 0 && k.compareTo(x.keys[i] < 0)){
                i--;
            }
            i++;

            diskRead(x.children[i]);

            if(x.children[i].n == 2*t -1) {
                splitChild(x,i);

                if(k.compareTo(x.keys[i]) > 0){
                    i++;
                }

                diskRead(x.children[i]);
                insertNonFull(x.children[i], k);
            }
        } 
    }


    private int degree;
    private BTreeNode bTreeRoot; // TODO: Create a BTreeNode class to simplify the implementation of the BTree
    private int size;
    private int height;

    final private int MINIMAL_DEGREE = 2;

    //////////////////////////////
    //      Constructors        //
    //////////////////////////////

    /**
     * Initializes a Btree using default values
     *      degree - MINIMAL_DEGREE will be the default
     *      bTreeRoot - has a default of null
     *      size = 0, as the tree is empty
     *      height = -1, as the tree is empty
     * 
     * The BTree created will be empty.
     */
    public BTree() 
    {
        degree = MINIMAL_DEGREE;
        bTreeRoot = null;
        size = 0;
        height = -1;
    }

    /**
     * Initializes an empty BTree with a set degree
     * 
     * @param degree the degree or t of a BTree that determines how many keys can be stored 
     * @throws IllegalArgumentException - is thrown in the case that degree given is not valid
     */
    public BTree(int degree) throws IllegalArgumentException
    {   
        this();
        if(degree >= MINIMAL_DEGREE) 
        {
            this.degree = degree;
        } 
        else
        {
            throw new IllegalArgumentException("degree is less than 2"); 
        }
    }

    /**
     * Initializes and creates a BTree with a given degree and dataset
     * 
     * @param degree - the degree or t of a BTree that determines how many keys can be stored
     * @param data - An array of TreeObjects to be store in the BTree
     * @throws IllegalArguementException - is thrown in the case that degree given is not valid
     * @throws NullPointerException - is thrown in the case that data is null
     */
    public BTree(int degree, TreeObject[] data) throws IllegalArgumentException, NullPointerException
    {
        this(degree);
        if( data != null) 
        {
            buildTree(data); //TODO: Create a method that builds the BTree off a TreeObject array.
        } 
        else 
        {
            throw new NullPointerException("data cannot be \"null\" ");
        }
    }



}
