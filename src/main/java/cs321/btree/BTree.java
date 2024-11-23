package cs321.btree;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.Buffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

/**
 * BTree class that implements the BTreeInterface
 * @author Zach Johnston
 * @author Cheikh Lame
 * @author caleb-wells
 */
public class BTree implements BTreeInterface {

    //BTree variables

    private BTreeNode root;
    private int degree;
    private int size = 0;
    private int nodeCount = 0;
    private int height = 0;

    //Disk variables

    private int METADATA_SIZE = Long.BYTES;
    private long nextDiskAddress = METADATA_SIZE;
    private FileChannel file;
    private File fileName;
    private ByteBuffer buffer;
    private int nodeSize;
    private long rootAddress = METADATA_SIZE;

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
        height = 0;
        nodeCount = 1;

        nodeSize = root.getBYTES();
        buffer = ByteBuffer.allocateDirect(nodeSize);

        fileName = new File(filepathStr);
        try {
            if(!fileName.exists()) {
                fileName.createNewFile();
                RandomAccessFile dataFile = new RandomAccessFile(fileName, "rw");
                file = dataFile.getChannel();
                writeMetaData();
            } else {
                RandomAccessFile dataFile = new RandomAccessFile(fileName, "rw");
                file = dataFile.getChannel();
                readMetaData();
                root = diskRead(rootAddress);
            }
        } catch (Exception e) {
            System.err.println(e);
        }
    }

    public BTree(int degree, String filepathStr) {
        this(degree);
        BTreeNode newRoot = allocateNode();
        newRoot.setAddress(1);
        root = newRoot;
        height = 0;
        nodeCount = 1;

        nodeSize = root.getBYTES();
        buffer = ByteBuffer.allocateDirect(nodeSize);

        fileName = new File(filepathStr);
        try {
            if(!fileName.exists()) {
                fileName.createNewFile();
                RandomAccessFile dataFile = new RandomAccessFile(fileName, "rw");
                file = dataFile.getChannel();
                writeMetaData();
            } else {
                RandomAccessFile dataFile = new RandomAccessFile(fileName, "rw");
                file = dataFile.getChannel();
                readMetaData();
                root = diskRead(rootAddress);
            }
        } catch (Exception e) {
            System.err.println(e);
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
    @Deprecated
    private String getFilePathForNode(BTreeNode x) {
        return "btree_nodes/node_" + x.getAddress() + ".dat";
    }

    private static void clear(Buffer buffer) {
        buffer.clear();
    }

    private static void flip(Buffer buffer) {
        buffer.flip();
    }

    public BTreeNode splitRoot() throws IOException{
        
        BTreeNode s = allocateNode();

        s.setChild(0, root); //makes root no longer a leaf

        root = s;

        splitChild(s, 0);

        height++;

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

        file.position(diskAddress);
        clear(buffer);

        file.read(buffer);
        flip(buffer);

        int n = buffer.getInt();//Will tell us the number of keys and children

        TreeObject[] treeObjects = new TreeObject[(degree * 2) -1];
        for (int i = 0; i < n; i++) {
            String key = "";
            boolean endOfString = false;
            int count = 0;
            while (!endOfString) {
                char character = buffer.getChar();
                if(character == ' ') {
                    count++;
                    if(count == 3) {
                        endOfString = true;
                    }
                } else {
                    key += character;
                }
            }
            long frequency = buffer.getLong();
            TreeObject treeObject = new TreeObject(key, frequency);
            treeObjects[i] = treeObject;
        }

        byte flag = buffer.get();
        boolean leaf = false; //For the purpose of parsing given files.
        if (flag == 1) {
            leaf = true;
        }

        long parent = buffer.getLong();
        long[] children = new long[degree * 2];
        for(int i = 0; i < n + 1 && !leaf; i++) {
            long child = buffer.getLong();
            children[i] = child;
        }
        BTreeNode x = null;
        try {
            x = new BTreeNode(degree, treeObjects, false, nextDiskAddress);
        } catch (Exception e) {
            System.err.println(e);
        }
        x.setParentAddress(parent);
        for(int i = 0; i < n + 1; i++) {
            x.setChildAddress(children[i], i);
        }
        x.setAddress(diskAddress);
        x.setLeaf(leaf); //This method should only be used for the diskMethods

        return x;
    }

    /**
     * Writes the node to a file on the disk containing other nodes.
     * @param x - the node to be written to the disk
     */
    private void diskWrite(BTreeNode x) throws IOException {
        file.position(x.getAddress());
        clear(buffer);

        buffer.putInt(x.getNumberOfTreeObjects());
        for(int i = 0; i < x.getNumberOfTreeObjects(); i++) {
            String currentKey = x.getTreeObject(i).getKey();
            for(int j = 0; j < currentKey.length(); j++) {
                buffer.putChar(currentKey.charAt(j));
            }
            for(int c = 0; c < 3; c++) {
                buffer.putChar(' ');
            }
            buffer.putLong(x.getTreeObject(i).getCount());
        }

        if (x.isLeaf()) {
            buffer.put((byte) 1); 
        } else {
            buffer.put((byte) 0);
        }
        buffer.putLong(x.getParentAddress());
        int i = 0;
        while (x.getChild(i) != null) {
            buffer.putLong(x.getChild(i).getAddress());
            i++;
        }

        flip(buffer);
        file.write(buffer);
    }

    public void readMetaData() throws IOException {
        file.position(0);

        ByteBuffer tmpbuffer = ByteBuffer.allocateDirect(METADATA_SIZE);

        clear(tmpbuffer);
        file.read(tmpbuffer);

        flip(tmpbuffer);
        rootAddress = tmpbuffer.getLong();
    }

    public void writeMetaData() throws IOException {
        file.position(0);

        ByteBuffer tmpbuffer = ByteBuffer.allocateDirect(METADATA_SIZE);

        clear(tmpbuffer);
        tmpbuffer.putLong(rootAddress);

        flip(tmpbuffer);
        file.write(tmpbuffer);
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
            newNode.setAddress(nextDiskAddress);
            nextDiskAddress += nodeSize;
            return newNode;
        }
}
