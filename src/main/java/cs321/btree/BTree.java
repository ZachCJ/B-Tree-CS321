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
        BTreeNode newRoot = allocateNode();
        root = newRoot;
        root.setAddress(1);
        bTreeFile = filepathStr;
        height = 0;
        nodeCount = 1;
    }

    public BTree(int degree, String filepathStr) {
        this(degree);
        BTreeNode newRoot = allocateNode();
        newRoot.setAddress(1);
        root = newRoot;
        bTreeFile = filepathStr;
        height = 0;
        nodeCount = 1;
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


        //////////////////////////////////
        //          Set Methods         //
        //////////////////////////////////
    
    /**
     * Inserts a new key into the B-tree.
     * @param k key to be inserted.
     */
    public void insert(TreeObject k) throws IOException {
        BTreeNode root = this.root;

        if(root.getNumberOfTreeObjects() == (2*degree - 1)) {
            BTreeNode s = splitRoot();
            
            insertNonFull(s, k);
        } else {
            insertNonFull(root, k);
        }
        size++;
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

    public BTreeNode splitRoot() throws IOException{
        
        BTreeNode s = allocateNode();

        s.setChild(0, root); //makes root no longer a leaf

        root = s;

        splitChild(s, 0);

        return s;
    }

    public void splitChild(BTreeNode x, int i) throws IOException {
        BTreeNode y = x.getChild(i);

        BTreeNode z = allocateNode();
        //z.setLeaf(y.isLeaf());
        //z.setNumberOfKeys(degree-1); 

        for(int j = 0; j < degree - 1; j++){
            z.setTreeObject(j, y.getTreeObject(j + degree));  // What's done here shoud set the num of keys and leaf status automatically. 
            y.setTreeObject(j + degree, null); // Clear duplicates that shouldn't be there
        }
        if(!y.isLeaf()) {
            for(int j = 0; j < degree; j++) {
                z.setChild(j, y.getChild(j + degree));
                y.setChild(j + degree, null);
            }
        }

        //y.setNumberOfKeys(degree-1);

        for (int j = x.getNumberOfTreeObjects() - 1; j >= i; j--) {
            x.setChild(j+1, x.getChild(j));
        }

        x.setChild(i + 1, z);

        for (int j = x.getNumberOfTreeObjects() - 1; j >= i; j--){
            x.setTreeObject(j+1, x.getTreeObject(j));
        }

        x.setTreeObject(i, y.getTreeObject(degree-1));
        y.setTreeObject(degree - 1, null); //Clear duplicates that shouldn't be there

        //x.setNumberOfKeys(x.getNumberOfKeys() + 1);

        diskWrite(y);
        diskWrite(z);
        diskWrite(x);
    }

    public void insertNonFull(BTreeNode x, TreeObject k) throws IOException {
        int i = x.getNumberOfTreeObjects() - 1;

        if(x.isLeaf()) {

            while(i >= 0 && k.compareTo(x.getTreeObject(i)) < 0){
                x.setTreeObject(i+1, x.getTreeObject(i));
                i--;
            }

            x.setTreeObject(i+1, k);

            diskWrite(x);
        } else {
            // noticed an error here, is this what you meant?
            while(i >= 0 && k.compareTo(x.getTreeObject(i)) < 0){
                i--;
            }
            i++;
            
            diskRead(x.getChild(i).getAddress());

            if(x.getChild(i).getNumberOfTreeObjects() == (2*degree) -1) {
                splitChild(x,i);

                if(k.compareTo(x.getTreeObject(i)) > 0){
                    i++;
                }

                diskRead(x.getChild(i).getAddress());
                insertNonFull(x.getChild(i), k);
            }
        } 
    }

        ///////////////////////////////////
        //          Disk Methods         //
        ///////////////////////////////////

    /**
     * Reads the data from the TreeObject array on the disk and builds the BTree.
     * @param diskAddress- the address of the node on the disk
     * @return the BTreeNode read from the disk
     */
    private BTreeNode diskRead(long diskAddress) throws IOException {
        if (diskAddress == 0) {
            return null;
        }

        try (RandomAccessFile file = new RandomAccessFile("btree_nodes.dat", "r")) {
            file.seek(diskAddress);

            int numberOfKeys = file.readInt();

            boolean isLeaf = file.readBoolean();

            TreeObject[] keys = new TreeObject[numberOfKeys];

            for (int i = 0; i < numberOfKeys; i++) {
                byte[] keyBytes = new byte[32];
                file.readFully(keyBytes);
                String key = new String(keyBytes).trim();
                long count = file.readLong();
                keys[i] = new TreeObject(key, count);
            }

            long[] childrenAddresses = null;
            if (!isLeaf) {
                childrenAddresses = new long[numberOfKeys + 1];
                for (int i = 0; i <= numberOfKeys; i++) {
                    childrenAddresses[i] = file.readLong();
                }
            }

            BTreeNode node = new BTreeNode(degree);
            //node.setNumberOfKeys(numberOfKeys);
            //node.setLeaf(isLeaf);

            for (int i = 0; i < numberOfKeys; i++) {
                node.setTreeObject(i, keys[i]);
            }

            if (childrenAddresses != null) {
                for (int i = 0; i <= numberOfKeys; i++) {
                    if (childrenAddresses[i] != 0) {
                        node.setChild(i, diskRead(childrenAddresses[i]));
                    }
                }
            }

            return node;
        }
    }

    /**
     * Writes the node to a file on the disk containing other nodes.
     * @param x - the node to be written to the disk
     */
    private void diskWrite(BTreeNode x) throws IOException {
        try (RandomAccessFile file = new RandomAccessFile("btree_nodes.dat", "rw")) {
            file.seek(x.getAddress());

            file.writeInt(x.getNumberOfTreeObjects());

            file.writeBoolean(x.isLeaf());

            for (int i = 0; i < x.getNumberOfTreeObjects(); i++) {
                String key = x.getTreeObject(i).getKey();
                long count = x.getTreeObject(i).getCount();

                byte[] keyBytes = key.getBytes();
                byte[] paddedKey = new byte[32];
                System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 32));
                file.write(paddedKey);

                file.writeLong(count);
            }

            for (int i = 0; i <= x.getNumberOfTreeObjects(); i++) {
                if (!x.isLeaf() && x.getChild(i) != null) {
                    file.writeLong(x.getChild(i).getAddress());
                } else {
                    file.writeLong(0);
                }
            }
        } catch (IOException e) {
            System.err.println("Error writing node to disk: " + e.getMessage());
            throw e;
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
        BTreeNode currentNode = root;

        while (currentNode != null) {
            int i = 0;

            // Finds the smallest index where currentNode.keys[i] >= key
            while (i < currentNode.getNumberOfTreeObjects() && key.compareTo(currentNode.getTreeObject(i).getKey()) > 0) {
                i++;
            }

            // If the key matches the current key it returns the corresponding TreeObject
            if (i < currentNode.getNumberOfTreeObjects() && key.equals(currentNode.getTreeObject(i).getKey())) {
                return currentNode.getTreeObject(i);
            }

            if (currentNode.isLeaf()) {
                return null;
            }

            currentNode = diskRead(currentNode.getChild(i).getAddress());
        }

        return null;
    }

    /**
     * Performs an in-order traversal of the BTree and collects keys.
     * @param node the current node to traverse.
     * @param keys the list to store keys in sorted order.
     */
    private void inOrderTraversal(BTreeNode node, List<String> keys) throws IOException {
        for (int i = 0; i < node.getNumberOfTreeObjects(); i++) {
            // Visit the left child before the key
            if (!node.isLeaf()) {
                diskRead(node.getChild(i).getAddress());
                inOrderTraversal(node.getChild(i), keys);
            }
            // Add the current key to the list
            keys.add(node.getTreeObject(i).getKey());
        }
        // Visit the rightmost child
        if (!node.isLeaf()) {
            diskRead(node.getChild(node.getNumberOfTreeObjects()).getAddress());
            inOrderTraversal(node.getChild(node.getNumberOfTreeObjects()), keys);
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
            newNode.setAddress(nodeCount);

            return newNode;
        }
}
