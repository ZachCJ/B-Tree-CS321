package cs321.btree;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

/**
 * BTree class that implements the BTreeInterface
 * @author Zach Johnston
 * @author Cheikh Lame
 * @author caleb-wells
 */
public class BTree implements BTreeInterface {
    private int t;
    private Node root;
    private long nextDiskAddress = 0;
    private int degree;
    private BTreeNode bTreeRoot; // TODO: Create a BTreeNode class to simplify the implementation of the BTree
    private int size = 0;
    private int nodeCount = 0;
    private int height = 0;

    private static final int MINIMAL_DEGREE = 2;

        //////////////////////////////
        //      Constructors        //
        //////////////////////////////

    /**
     * Initializes a Btree using default values
     *      degree - MINIMAL_DEGREE will be the default
     *      bTreeRoot - has a default of null
     *      size = 0, as the tree is empty
     *      height = -1, as the tree is empty
     * <p>
     * The BTree created will be empty.
     */
    public BTree() 
    {
        degree = MINIMAL_DEGREE;
        //bTreeRoot = null;
        root = null;
        size = 0;
        height = -1;
        nodeCount = 0;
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

    public BTree(String filepathStr) {
        this();
        TreeObject newRoot = new TreeObject(filepathStr);
        root = new Node(newRoot);
        height = 0;
        nodeCount = 1;
    }

    public BTree(int degree, String filepathStr) throws IllegalArgumentException{
        this(degree);
        TreeObject newRoot = new TreeObject(filepathStr);
        root = new Node(newRoot);
        height = 0;
        nodeCount = 1;
    }

    /**
     * Initializes and creates a BTree with a given degree and dataset
     * 
     * @param degree - the degree or t of a BTree that determines how many keys can be stored
     * @param data - An array of TreeObjects to be store in the BTree
     * @throws IllegalArgumentException - is thrown in the case that degree given is not valid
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

        //////////////////////////////////
        //          Get Methods         //
        //////////////////////////////////

    /**
     * Returns the total number of keys in the BTree.
     * @return the number of keys
     */
    @Override
    public long getSize() {
        return size;
    }

    /**
     * Returns the degree of the BTree.
     */
    @Override
    public int getDegree() {
        return this.degree;
    }

    /**
     * Returns the total number of nodes in the BTree.
     */
    @Override
    public int getNumberOfNodes() {
        return this.nodeCount;
    }

    /**
     * Returns the height of the BTree.
     */
    @Override
    public int getHeight() {
        return this.height;
    }

    /**
     * Returns the size of a node in bytes for calculating addresses.
     */
    private int getNodeSize() {
        // Calculate node size based on number of keys and children
        // Example: size in bytes of int (for n) + size of each key + children + boolean leaf

        int keySize = 8 + 8;
        int maxKeys = 2 * t - 1;
        int childPointerSize = 8;   // Size of each child address as a long
        int maxChildren = 2 * t;

        return Integer.BYTES + (maxKeys * keySize) + (maxChildren * childPointerSize) + 1; // 1 byte for leaf
    }

        //////////////////////////////////
        //          Set Methods         //
        //////////////////////////////////

    /**
     * Allocates a new node with a unique address on disk.
     * @param leaf indicates whether the node is a leaf
     * @return the newly allocated node with an assigned address
     */
    private Node allocateNode(boolean leaf) {
        Node newNode = new Node(leaf);
        newNode.address = nextDiskAddress;  // Assign the current free address
        nextDiskAddress += getNodeSize();   // Move to the next address
        nodeCount++;
        return newNode;
    }
    
    /**
     * Inserts a new key into the B-tree.
     * @param k key to be inserted.
     */
    public void insert(TreeObject k) throws IOException {
        if(root.n == (2*t - 1)) {
            splitRoot();
            height++;
            nodeCount++;
            int i = 0;
            if(root.keys[0].compareTo(k) < 0) {
                i++;
            }
            insertNonFull(root.children[i], k);
        } else {
            insertNonFull(root, k);
        }
        size++;
    }

        /////////////////////////////////////
        //          Helper Methods         //
        /////////////////////////////////////

    /**
     * Generates a file path for a node based on its address.
     * @param x the node for which to get the file path
     * @return the file path as a string
     */
    private String getFilePathForNode(Node x) {
        return "btree_nodes/node_" + x.address + ".dat";
    }

    //TODO: Implement the buildTree method
    private void buildTree(TreeObject[] data) {
        // Need to write
    }

        ///////////////////////////////////
        //          Disk Methods         //
        ///////////////////////////////////

    /**
     * Reads the data from the TreeObject array on the disk and builds the BTree
     * @param x - the TreeObject array to be read from the disk
     */
    private void diskRead(Node x) throws IOException {
        String filePath = getFilePathForNode(x);

        try (RandomAccessFile file = new RandomAccessFile(filePath, "r")) {
            // Read the number of keys
            x.n = file.readInt();

            for (int i = 0; i < x.n; i++) {
                byte[] keyBytes = new byte[TreeObject.getDiskSize()];
                file.readFully(keyBytes);
                String key = new String(keyBytes).trim();
                long count = file.readLong();
                x.keys[i] = new TreeObject(key, count);
            }

            // Read the children if the node is not a leaf
            if (!x.leaf) {
                for (int i = 0; i <= x.n; i++) {
                    x.children[i] = new Node(false);
                    diskRead(x.children[i]);
                }
            }
        }
    }

    /**
     * Writes the node to the disk
     * @param x - the node to be written to the disk
     */
    private void diskWrite(Node x) throws IOException {
        String filePath = getFilePathForNode(x);
        try (RandomAccessFile file = new RandomAccessFile(filePath, "rw")) {
            file.seek(x.address);  // Move to the node's address

            // Write the number of keys
            file.writeInt(x.n);

            // Write each key (assuming TreeObject provides a method to get key bytes)
            for (int i = 0; i < x.n; i++) {
                file.write(x.keys[i].getKey().getBytes()); // Assuming getKey() returns a String
            }

            // Write whether the node is a leaf
            file.writeBoolean(x.leaf);

            // Write children addresses
            for (int i = 0; i < x.n + 1; i++) {
                if (x.children[i] != null) {
                   
                    file.writeLong(x.children[i].address);  // Write address of each child
                } else {
                    file.writeLong(0); // Use 0 for null children
                }
            }
        } catch (IOException e) {
            System.out.println("Error writing to disk: " + e.getMessage());
            e.printStackTrace();
        }
    }

        ////////////////////////////////////////////
        //          Miscellaneous Methods         //
        ////////////////////////////////////////////

    /**
     * Print out all objects in the given BTree in an inorder traversal to a file.
     *
     * @param out PrintWriter object representing output.
     */
    @Override
    public void dumpToFile(PrintWriter out) throws IOException {

    }

    /**
     * Dump out all objects in the given BTree in an inorder traversal to a table in the database.
     * <p>
     * If the database does not exist, then it is created and the table is added.
     * <p>
     * If the provided database already exists, then the table is added. If the table already exists,
     * then the table is replaced.
     *
     * @param dbName    String referring to the name of the database.
     * @param tableName String referring to the table of the database.
     */
    @Override
    public void dumpToDatabase(String dbName, String tableName) throws IOException {

    }

    /**
     * Searches for a sequence in the given BTree.
     *
     * @param key The key value to search for.
     */
    @Override
    public TreeObject search(String key) throws IOException {
        return null;
    }

    /**
     * Deletes a key from the BTree. Not Implemented.
     *
     * @param key the key to be deleted
     */
    @Override
    public void delete(String key) {

    }

    public void splitRoot() throws IOException{
        
        Node s = allocateNode(false);

        s.leaf = false;

        s.children[0] = root;

        root = s;

        splitChild(s, 0);
    }

    public void splitChild(Node x, int i) throws IOException {
        Node y = x.children[i];

        Node z = allocateNode(y.leaf);
        z.n = t - 1;

        if (t - 2 >= 0) {
            System.arraycopy(y.keys, t, z.keys, 0, t - 2);
        }

        if(!y.leaf && t >= 0) {
            System.arraycopy(y.children, t, z.children, 0, t);
        }

        y.n = t-1;

        for (int j = x.n - 1; j>=1; j--){
            x.keys[j+1] = x.keys[j];
        }

        x.keys[i] = y.keys[t-1];

        x.n = x.n + 1;
    }

    public void insertNonFull(Node x, TreeObject k) throws IOException {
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
            // noticed an error here, is this what you meant?
            while(i >= 0 && k.compareTo(x.keys[i]) < 0){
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

       

     /**
     * Inner BTreeNode class  TODO: Remove Node class
     */
    private class Node {
        private long address;
        int n;
        TreeObject[] keys;
        Node[] children;
        boolean leaf;

        Node(boolean leaf) {
            this.leaf = leaf;
            this.keys = new TreeObject[2*t - 1];    // Max keys is 2t - 1
            this.children = new Node[2*t];          // Max children is 2t
            this.n = 0;
        }

        Node(TreeObject key) {
            this(false);
            keys[keys.length/2] = key;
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

    /**
     * Returns an array of all keys in the BTree in sorted order.
     * @return an array of keys in sorted order.
     */
    public String[] getSortedKeyArray() throws IOException {
        List<String> sortedKeys = new ArrayList<>();
        if (root != null) {
            inOrderTraversal(root, sortedKeys);
        }
        return sortedKeys.toArray(new String[0]);
    }

    /**
     * Performs an in-order traversal of the BTree and collects keys.
     * @param node the current node to traverse.
     * @param keys the list to store keys in sorted order.
     */
    private void inOrderTraversal(Node node, List<String> keys) throws IOException {
        for (int i = 0; i < node.n; i++) {
            // Visit the left child before the key
            if (!node.leaf) {
                diskRead(node.children[i]);
                inOrderTraversal(node.children[i], keys);
            }
            // Add the current key to the list
            keys.add(node.keys[i].getKey());
        }
        // Visit the rightmost child
        if (!node.leaf) {
            diskRead(node.children[node.n]);
            inOrderTraversal(node.children[node.n], keys);
        }
    }
}
