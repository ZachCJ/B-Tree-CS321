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
    private BTreeNode root;
    private int degree;
    private int size = 0;
    private int nodeCount = 0;
    private int height = 0;
    private String bTreeFile;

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
        bTreeFile = filepathStr;
    }

    public BTree(int degree, String filepathStr) {
        this(degree);
        bTreeFile = filepathStr;
        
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
        int maxKeys = 2 * degree - 1;
        int childPointerSize = 8;   // Size of each child address as a long
        int maxChildren = 2 * degree;

        return Integer.BYTES + (maxKeys * keySize) + (maxChildren * childPointerSize) + 1; // 1 byte for leaf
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


        //////////////////////////////////
        //          Set Methods         //
        //////////////////////////////////
    
    /**
     * Inserts a new key into the B-tree.
     * @param k key to be inserted.
     */
    public void insert(TreeObject k) throws IOException {
        BTreeNode root = this.root;

        if(root.getNumberOfKeys() == (2*degree - 1)) {
            BTreeNode s = splitRoot();
            
            insertNonFull(s, k);
        } else {
            insertNonFull(root, k);
        }
    }

    /**
     * Deletes a key from the BTree. Not Implemented.
     *
     * @param key the key to be deleted
     */
    @Override
    public void delete(String key) {

    }

    /**
     * Deletes a key from the BTree. Not Implemented.
     *
     * @param key the key to be deleted
     */
    @Override
    public void delete(String key) {

    }

        /////////////////////////////////////
        //          Helper Methods         //
        /////////////////////////////////////

    /**
     * Generates a file path for a node based on its address.
     * @param x the node for which to get the file path
     * @return the file path as a string
     */
    private String getFilePathForNode(BTreeNode x) {
        return "btree_nodes/node_" + x.getAddress() + ".dat";
    }

    private void splitRoot() throws IOException{
        
        BTreeNode s = allocateNode();
        s.setRootStatus(true);


        root = s;

        splitChild(s, 0);
    }

    private void splitChild(BTreeNode x, int i) throws IOException {
        BTreeNode y = x.getChild(i);

        BTreeNode z = allocateNode();
        z.setNumberOfKeys(t-1); 

        if (t - 2 >= 0) {
            System.arraycopy(y.getKeys(), t, z.getKeys(), 0, t - 2);
        }

        if(!y.isLeaf() && t >= 0) {
            System.arraycopy(y.getChildren(), t, z.getChildren(), 0, t);
        }

        y.setNumberOfKeys(t-1);;

        for (int j = x.getNumberOfKeys() - 1; j >=1; j--){
            x.setKey(j+1, x.getKey(j));
        }

        x.setKey(i, y.getKey(t-1)); // = y.keys[t-1];

        x.setNumberOfKeys(x.getNumberOfKeys() + 1);
    }

    private void insertNonFull(BTreeNode x, TreeObject k) throws IOException {
        int i = x.getNumberOfKeys() - 1;

        if(x.isLeaf()) {

            while(i >= 0 && k.compareTo(x.getKey(i)) < 0){
                x.setKey(i+1, x.getKey(i));
                i--;
            }

            x.setKey(i+1, k);

            diskWrite(x);
        } else {
            // noticed an error here, is this what you meant?
            while(i >= 0 && k.compareTo(x.getKey(i)) < 0){
                i--;
            }
            i++;

            diskRead(x.getChild(i));

            if(x.getChild(i).getNumberOfKeys() == 2*t -1) {
                splitChild(x,i);

                if(k.compareTo(x.getKey(i)) > 0){
                    i++;
                }

                diskRead(x.getChild(i));
                insertNonFull(x.getChild(i), k);
            }
        } 
    }

        ///////////////////////////////////
        //          Disk Methods         //
        ///////////////////////////////////

    /**
     * Reads the data from the TreeObject array on the disk and builds the BTree
     * @param x - the TreeObject array to be read from the disk
     */
    private void diskRead(BTreeNode x) throws IOException {
        String filePath = getFilePathForNode(x);

        try (RandomAccessFile file = new RandomAccessFile(filePath, "r")) {
            // Read the number of keys
            //x.setNumberOfKeys(file.readInt());

            for (int i = 0; i < x.getNumberOfKeys(); i++) {
                byte[] keyBytes = new byte[TreeObject.getDiskSize()];
                file.readFully(keyBytes);
                String key = new String(keyBytes).trim();
                long count = file.readLong();
                x.setKey(i, new TreeObject(key, count)); 
            }

            // Read the children if the node is not a leaf
            if (!x.isLeaf()) {
                for (int i = 0; i <= x.getNumberOfKeys(); i++) {
                    BTreeNode child = new BTreeNode(x.getDegree());
                    x.setChild(i, child);
                    diskRead(child);
                }
            }
        }
    }

    /**
     * Writes the node to the disk
     * @param x - the node to be written to the disk
     */
    private void diskWrite(BTreeNode x) throws IOException {
        String filePath = getFilePathForNode(x);
        try (RandomAccessFile file = new RandomAccessFile(filePath, "rw")) {
            file.seek(x.getAddress());  // Move to the node's address

            // Write the number of keys
            file.writeInt(x.getNumberOfKeys());

            // Write each key (assuming TreeObject provides a method to get key bytes)
            for (int i = 0; i < x.getNumberOfKeys(); i++) {
                file.write(x.getKey(i).getKey().getBytes()); // Assuming getKey() returns a String
            }

            // Write whether the node is a leaf
            file.writeBoolean(x.isLeaf());

            // Write children addresses
            for (int i = 0; i < x.getNumberOfKeys() + 1; i++) {
                if (x.getChild(i) != null) {
                   
                    file.writeLong(x.getChild(i).getAddress());  // Write address of each child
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

    public BTreeNode splitRoot() throws IOException{
        
        BTreeNode s = allocateNode();

        s.setLeaf(false);

        s.setChild(0, root);

        root = s;

        splitChild(s, 0);

        return s;
    }

    public void splitChild(BTreeNode x, int i) throws IOException {
        BTreeNode y = x.getChild(i);

        BTreeNode z = allocateNode();
        z.setLeaf(y.isLeaf());
        z.setNumberOfKeys(degree-1); 

        for(int j = 0; j <= degree - 1; j++){
            z.setKey(j, y.getKey(j+degree));
        }

        y.setNumberOfKeys(degree-1);

        for (int j = x.getNumberOfKeys() - 1; j >=i + 1; j--){
            x.setChild(j+1, x.getChild(j));
        }

        x.setChild(i, z);

        for (int j = x.getNumberOfKeys() - 1; j >=i; j--){
            x.setKey(j+1, x.getKey(j));
        }

        x.setKey(i, y.getKey(degree-1));

        x.setNumberOfKeys(x.getNumberOfKeys() + 1);

        diskWrite(y);
        diskWrite(z);
        diskWrite(x);
    }

    public void insertNonFull(BTreeNode x, TreeObject k) throws IOException {
        int i = x.getNumberOfKeys() - 1;

        if(x.isLeaf()) {

            while(i >= 0 && k.compareTo(x.getKey(i)) < 0){
                x.setKey(i+1, x.getKey(i));
                i--;
            }

            x.setKey(i+1, k);

            diskWrite(x);
        } else {
            // noticed an error here, is this what you meant?
            while(i >= 0 && k.compareTo(x.getKey(i)) < 0){
                i--;
            }
            i++;

            diskRead(x.getChild(i));

            if(x.getChild(i).getNumberOfKeys() == 2*degree -1) {
                splitChild(x,i);

                if(k.compareTo(x.getKey(i)) > 0){
                    i++;
                }

                diskRead(x.getChild(i));
                insertNonFull(x.getChild(i), k);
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
    private void inOrderTraversal(BTreeNode node, List<String> keys) throws IOException {
        for (int i = 0; i < node.getNumberOfKeys(); i++) {
            // Visit the left child before the key
            if (!node.isLeaf()) {
                diskRead(node.getChild(i));
                inOrderTraversal(node.getChild(i), keys);
            }
            // Add the current key to the list
            keys.add(node.getKey(i).getKey());
        }
        // Visit the rightmost child
        if (!node.isLeaf()) {
            diskRead(node.getChild(node.getNumberOfKeys()));
            inOrderTraversal(node.getChild(node.getNumberOfKeys()), keys);
        }
    }

    /**
         * Creates and properly initializes a new Node
         * 
         * @return - newNode
         */
        private BTreeNode allocateNode(){
            BTreeNode newNode = new BTreeNode(degree);

            nodeCount++;

            return newNode;
        }
}
