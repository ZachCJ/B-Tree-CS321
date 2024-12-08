package cs321.btree;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import cs321.common.Cache;

/**
 * BTree class that implements the BTreeInterface.
 * * @author Zach Johnston
 * * @author Cheikh Lame
 * * @author caleb-wells
 */
public class BTree implements BTreeInterface {

    // BTree variables

    private BTreeNode root;
    private int degree;
    private int height;
    private long size;
    private int nodeCount;
    private Cache<String, TreeObject> cache;
    private int cacheSize;
    // Disk variables

    private String filePath;
    private RandomAccessFile randomAccessFile;
    private FileChannel fileChannel;
    private ByteBuffer buffer;

    private static final int METADATA_SIZE = Integer.BYTES * 3 + Long.BYTES * 2; // degree, nodeCount, height, size,
                                                                                 // rootAddress
    private static final int KEY_SIZE = 32 * Character.BYTES + Long.BYTES; // key (32 chars) + count (long)
    private static final int NODE_HEADER_SIZE = Integer.BYTES + Byte.BYTES + 3 + Long.BYTES + Long.BYTES;
    private static final int MINIMUM_DEGREE = 2;
    private boolean fileInitialized = false;

    //////////////////////////////
    // Constructors //
    //////////////////////////////

    /**
     * Initializes a BTree using default values.
     * The BTree created will be empty.
     */
    public BTree() {
        degree = MINIMUM_DEGREE;
        root = null;
        size = 0;
        height = 0;
        nodeCount = 0;
        cacheSize = 0;
    }

    /**
     * Initializes an empty BTree with a set degree.
     *
     * @param degree the degree or t of a BTree that determines how many keys can be
     *               stored
     * @throws IllegalArgumentException if the degree given is not valid
     */
    public BTree(int degree) throws IllegalArgumentException {
        this();
        if (degree >= MINIMUM_DEGREE) {
            this.degree = degree;
        } else {
            throw new IllegalArgumentException("Degree must be at least " + MINIMUM_DEGREE);
        }
    }

    /**
     * Constructs a BTree with the minimum degree and specified file path.
     *
     * @param filePath the path to the file for storing the BTree
     */
    public BTree(String filePath) {
        this(MINIMUM_DEGREE, filePath);
    }

    /**
     * Constructs a BTree with the specified degree and file path.
     *
     * @param degree   the degree of the BTree
     * @param filePath the path to the file for storing the BTree
     */
    public BTree(int degree, String filePath) {
        this(degree);
        this.filePath = filePath;
        this.size = 0;
        this.nodeCount = 0;
        this.root = new BTreeNode(degree);
        root.setLeaf(true);
        root.setNumKeys(0);
        this.height = 0;
        try {
            ensureFileInitialized();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize BTree file", e);
        }
    }

    /**
     * Constructs a BTree with the specified degree and file path.
     *
     * @param degree   the degree of the BTree
     * @param filePath the path to the file for storing the BTree
     */
    public BTree(int degree, String filePath, int cacheSize) {
        this(degree);
        this.filePath = filePath;
        this.size = 0;
        this.nodeCount = 0;
        this.root = new BTreeNode(degree);
        root.setLeaf(true);
        root.setNumKeys(0);
        this.height = 0;
        this.cacheSize = cacheSize;
        try {
            ensureFileInitialized();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize BTree file", e);
        }
    }

    //////////////////////////////////
    // Get Methods //
    //////////////////////////////////

    /**
     * Returns the total number of unique keys in the BTree.
     *
     * @return the number of unique keys
     */
    @Override
    public long getSize() {
        try {
            ensureFileInitialized();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize BTree file", e);
        }
        return size;
    }

    /**
     * Returns the degree of the BTree.
     *
     * @return the degree of the BTree
     */
    @Override
    public int getDegree() {
        return degree;
    }

    /**
     * Returns the total number of nodes in the BTree.
     *
     * @return the number of nodes
     */
    @Override
    public int getNumberOfNodes() {
        try {
            ensureFileInitialized();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize BTree file", e);
        }
        return nodeCount;
    }

    /**
     * Returns the height of the BTree.
     *
     * @return the height of the BTree
     */
    @Override
    public int getHeight() {
        try {
            ensureFileInitialized();
            return height;
        } catch (IOException e) {
            throw new RuntimeException("Failed to get height", e);
        }
    }

    /**
     * Returns an array of all keys in the BTree in sorted order.
     *
     * @return an array of keys in sorted order.
     * @throws IOException if an I/O error occurs
     */
    public String[] getSortedKeyArray() throws IOException {
        ensureFileInitialized();
        List<String> sortedKeys = new ArrayList<>();
        if (root != null) {
            inOrderTraversalForKeys(root, sortedKeys);
        }
        return sortedKeys.toArray(new String[0]);
    }

    // Get the size of a node in bytes
    private int getNodeSize() {
        int keySize = KEY_SIZE;
        int maxKeys = 2 * degree - 1;
        int childPointerSize = Long.BYTES;
        int maxChildren = 2 * degree;
        return NODE_HEADER_SIZE + (maxKeys * keySize) + (maxChildren * childPointerSize);
    }

    private long getRootAddress() throws IOException {
        fileChannel.position(Integer.BYTES * 3 + Long.BYTES * 1); // Position after degree, nodeCount, height
        ByteBuffer addrBuffer = ByteBuffer.allocateDirect(Long.BYTES);
        fileChannel.read(addrBuffer);
        flipBuffer(addrBuffer);
        return addrBuffer.getLong();
    }

    /**
     * Searches for a sequence in the BTree.
     *
     * @param key the key value to search for
     * @return the TreeObject if found, otherwise null
     * @throws IOException if an I/O error occurs
     */
    @Override
    public TreeObject search(String key) throws IOException {
        ensureFileInitialized();
        if(cacheSize != 0) {
            TreeObject target = cache.get(key);
            if(target != null) {
                return target;
            }
        }
        return searchRecursive(root, key);
    }

    //////////////////////////////////
    // Set Methods //
    //////////////////////////////////

    /**
     * Inserts a new key into the BTree.
     *
     * @param obj the TreeObject to be inserted
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void insert(TreeObject obj) throws IOException {
        ensureFileInitialized();
        BTreeNode r = root;
        if (r.getNumKeys() == 2 * degree - 1) {
            // Root is full, need to split
            BTreeNode s = allocateNode();
            s.setLeaf(false);
            s.setNumKeys(0);
            s.setChildAddress(r.getAddress(), 0);
            root = s;
            height++;
            splitChild(s, 0);
            insertNonFull(s, obj);
        } else {
            insertNonFull(r, obj);
        }
        writeMetadata(); // Write metadata after insertion
    }

    private void insertNonFull(BTreeNode x, TreeObject k) throws IOException {
        int i = x.getNumKeys() - 1;

        // First check for duplicates in x
        for (int j = 0; j < x.getNumKeys(); j++) {
            if (k.compareTo(x.getKey(j)) == 0) {
                x.getKey(j).incCount();
                diskWrite(x);
                return;
            }
        }

        if (x.isLeaf()) {
            // Proceed to insert
            while (i >= 0 && k.compareTo(x.getKey(i)) < 0) {
                x.setKey(i + 1, x.getKey(i));
                i--;
            }
            x.setKey(i + 1, k);
            x.setNumKeys(x.getNumKeys() + 1);
            diskWrite(x);
            size++;
        } else {
            // Find the child to insert into
            while (i >= 0 && k.compareTo(x.getKey(i)) < 0) {
                i--;
            }
            i++;

            BTreeNode child = diskRead(x.getChildAddress(i));

            // Check for duplicates in child node
            for (int j = 0; j < child.getNumKeys(); j++) {
                if (k.compareTo(child.getKey(j)) == 0) {
                    child.getKey(j).incCount();
                    diskWrite(child);
                    return;
                }
            }

            if (child.getNumKeys() == 2 * degree - 1) {
                splitChild(x, i);
                if (k.compareTo(x.getKey(i)) > 0) {
                    i++;
                }
            }

            child = diskRead(x.getChildAddress(i));
            insertNonFull(child, k);
        }
    }

    private void splitChild(BTreeNode x, int i) throws IOException {
        BTreeNode y = diskRead(x.getChildAddress(i));
        BTreeNode z = allocateNode();
        z.setLeaf(y.isLeaf());
        z.setNumKeys(degree - 1);

        // Copy keys from y to z
        for (int j = 0; j < degree - 1; j++) {
            z.setKey(j, y.getKey(j + degree));
            y.setKey(j + degree, null);
        }

        // Copy children if not leaf
        if (!y.isLeaf()) {
            for (int j = 0; j < degree; j++) {
                long childAddr = y.getChildAddress(j + degree);
                z.setChildAddress(childAddr, j);
                y.setChildAddress(0L, j + degree);
            }
        }

        y.setNumKeys(degree - 1);

        // Shift children of x to make room for z
        for (int j = x.getNumKeys(); j >= i + 1; j--) {
            long childAddr = x.getChildAddress(j);
            x.setChildAddress(childAddr, j + 1);
        }
        x.setChildAddress(z.getAddress(), i + 1);

        // Shift keys of x to make room for middle key
        for (int j = x.getNumKeys() - 1; j >= i; j--) {
            x.setKey(j + 1, x.getKey(j));
        }
        x.setKey(i, y.getKey(degree - 1));
        y.setKey(degree - 1, null);

        x.setNumKeys(x.getNumKeys() + 1);

        diskWrite(y);
        diskWrite(z);
        diskWrite(x);
    }

    /**
     * Deletes a key from the BTree. Not implemented.
     *
     * @param key the key to be deleted
     */
    @Override
    public void delete(String key) {
        // Deletion is not required; not implemented
        throw new UnsupportedOperationException("Deletion is not supported.");
    }

    /////////////////////////////////////
    // Helper Methods //
    /////////////////////////////////////

    /**
     * Allocates a new node and assigns it a unique address.
     *
     * @return the allocated BTreeNode
     * @throws IOException if an I/O error occurs
     */
    private BTreeNode allocateNode() throws IOException {
        BTreeNode node = new BTreeNode(degree);
        node.setAddress(METADATA_SIZE + (long) nodeCount * getNodeSize());
        nodeCount++;
        return node;
    }

    private static void clearBuffer(Buffer buffer) {
        buffer.clear();
    }

    private static void flipBuffer(Buffer buffer) {
        buffer.flip();
    }

    private static void setBufferPosition(Buffer buffer, int newPosition) {
        buffer.position(newPosition);
    }

    private static int getBufferPosition(Buffer buffer) {
        return buffer.position();
    }

    // Ensure file is initialized
    private void ensureFileInitialized() throws IOException {
        if (fileInitialized) {
            return;
        }
        openFile();
        File file = new File(filePath);
        if (file.exists() && file.length() > 0) {
            // Read existing BTree from file
            readMetadata();
            root = diskRead(getRootAddress());
        } else {
            // Create new BTree
            root.setAddress(METADATA_SIZE);
            nodeCount = 1;
            diskWrite(root);
            writeMetadata();
        }
        fileInitialized = true;
    }

    // Open the file and initialize the buffer
    private void openFile() throws IOException {
        randomAccessFile = new RandomAccessFile(filePath, "rw");
        fileChannel = randomAccessFile.getChannel();
        buffer = ByteBuffer.allocateDirect(getNodeSize());
    }

    private TreeObject searchRecursive(BTreeNode x, String key) throws IOException {
        int i = 0;
        while (i < x.getNumKeys() && key.compareTo(x.getKey(i).getKey()) > 0) {
            i++;
        }
        if (i < x.getNumKeys() && key.equals(x.getKey(i).getKey())) {
            return x.getKey(i);
        } else if (x.isLeaf()) {
            return null;
        } else {
            BTreeNode child = diskRead(x.getChildAddress(i));
            return searchRecursive(child, key);
        }
    }

    /**
     * Performs an in-order traversal of the BTree and collects keys.
     *
     * @param node the current node to traverse
     * @param keys the list to store keys in sorted order
     * @throws IOException if an I/O error occurs
     */
    private void inOrderTraversalForKeys(BTreeNode node, List<String> keys) throws IOException {
        if (node.isLeaf()) {
            for (int i = 0; i < node.getNumKeys(); i++) {
                keys.add(node.getKey(i).getKey());
            }
        } else {
            for (int i = 0; i < node.getNumKeys(); i++) {
                // Visit the left child before the key
                long childAddress = node.getChildAddress(i);
                if (childAddress != 0) {
                    BTreeNode child = diskRead(childAddress);
                    inOrderTraversalForKeys(child, keys);
                }
                // Add the current key to the list
                keys.add(node.getKey(i).getKey());
            }
            // Visit the rightmost child
            long lastChildAddress = node.getChildAddress(node.getNumKeys());
            if (lastChildAddress != 0) {
                BTreeNode lastChild = diskRead(lastChildAddress);
                inOrderTraversalForKeys(lastChild, keys);
            }
        }
    }

    ///////////////////////////////////
    // Disk Methods //
    ///////////////////////////////////

    /**
     * Reads a node from the disk at the given address.
     *
     * @param address the address of the node on the disk
     * @return the BTreeNode read from the disk
     * @throws IOException if an I/O error occurs
     */
    private BTreeNode diskRead(long address) throws IOException {
        fileChannel.position(address);
        clearBuffer(buffer);
        fileChannel.read(buffer);
        flipBuffer(buffer);

        BTreeNode node = new BTreeNode(degree);
        node.setAddress(address);

        // Read node header
        int numKeys = buffer.getInt();
        boolean isLeaf = buffer.get() == 1;
        setBufferPosition(buffer, getBufferPosition(buffer) + 3);
        long nodeAddress = buffer.getLong();
        long parentAddress = buffer.getLong();

        node.setNumKeys(numKeys);
        node.setLeaf(isLeaf);
        node.setAddress(nodeAddress);
        node.setParentAddress(parentAddress);

        // Read all keys
        for (int i = 0; i < 2 * degree - 1; i++) {
            char[] keyChars = new char[32];
            for (int j = 0; j < 32; j++) {
                keyChars[j] = buffer.getChar();
            }
            String key = new String(keyChars).trim();
            long count = buffer.getLong();
            if (i < numKeys) {
                node.setKey(i, new TreeObject(key, count));
                if(cacheSize != 0) {
                    cache.add(node.getKey(i));
                }
            }
            // Unused keys are read but not stored
        }

        // Read all children addresses
        for (int i = 0; i < 2 * degree; i++) {
            long childAddr = buffer.getLong();
            if (i < numKeys + 1) {
                node.setChildAddress(childAddr, i);
            }
            // Unused child addresses are read but not stored
        }

        return node;
    }

    /**
     * Writes the node to the disk.
     *
     * @param node the node to be written to the disk
     * @throws IOException if an I/O error occurs
     */
    private void diskWrite(BTreeNode node) throws IOException {
        fileChannel.position(node.getAddress());
        clearBuffer(buffer);

        // Write node header
        buffer.putInt(node.getNumKeys());
        buffer.put((byte) (node.isLeaf() ? 1 : 0));
        buffer.put(new byte[3]);
        buffer.putLong(node.getAddress());
        buffer.putLong(node.getParentAddress());

        // Write all keys
        for (int i = 0; i < 2 * degree - 1; i++) {
            if (i < node.getNumKeys()) {
                TreeObject treeObject = node.getKey(i);
                String keyStr = treeObject.getKey();
                char[] keyChars = new char[32];
                Arrays.fill(keyChars, ' ');
                keyStr.getChars(0, Math.min(keyStr.length(), 32), keyChars, 0);
                for (char c : keyChars) {
                    buffer.putChar(c);
                }
                buffer.putLong(treeObject.getCount());
            } else {
                // Pad unused keys
                for (int j = 0; j < 32; j++) {
                    buffer.putChar(' ');
                }
                buffer.putLong(0L);
            }
        }

        // Write all children addresses
        for (int i = 0; i < 2 * degree; i++) {
            if (i < node.getNumKeys() + 1) {
                long childAddr = node.getChildAddress(i);
                buffer.putLong(childAddr);
            } else {
                // Pad unused child addresses
                buffer.putLong(0L);
            }
        }

        flipBuffer(buffer);
        fileChannel.write(buffer);
    }

    // Metadata methods
    private void writeMetadata() throws IOException {
        fileChannel.position(0);
        ByteBuffer metaBuffer = ByteBuffer.allocateDirect(METADATA_SIZE);
        metaBuffer.putInt(degree);
        metaBuffer.putInt(nodeCount);
        metaBuffer.putInt(height);
        metaBuffer.putLong(size);
        metaBuffer.putLong(root.getAddress());
        flipBuffer(metaBuffer);
        fileChannel.write(metaBuffer);
    }

    private void readMetadata() throws IOException {
        fileChannel.position(0);
        ByteBuffer metaBuffer = ByteBuffer.allocateDirect(METADATA_SIZE);
        fileChannel.read(metaBuffer);
        flipBuffer(metaBuffer);
        degree = metaBuffer.getInt();
        nodeCount = metaBuffer.getInt();
        height = metaBuffer.getInt();
        size = metaBuffer.getLong();
        long rootAddress = metaBuffer.getLong();
        if (degree != this.degree) {
            throw new IOException("Degree mismatch in BTree file.");
        }
        root = diskRead(rootAddress);
    }

    ////////////////////////////////////////////
    // Miscellaneous Methods //
    ////////////////////////////////////////////

    /**
     * Prints out all objects in the BTree in an inorder traversal to a file.
     *
     * @param out the PrintWriter object representing output
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void dumpToFile(PrintWriter out) throws IOException {
        ensureFileInitialized();
        List<TreeObject> allObjects = new ArrayList<>();
        inOrderTraversal(root, allObjects);
        for (TreeObject obj : allObjects) {
            out.println(obj.toString());
        }
    }

    public void inOrderTraversal(BTreeNode node, List<TreeObject> list) throws IOException {
        if (node.isLeaf()) {
            for (int i = 0; i < node.getNumKeys(); i++) {
                list.add(node.getKey(i));
            }
        } else {
            for (int i = 0; i < node.getNumKeys(); i++) {
                // Visit the left child before the key
                long childAddress = node.getChildAddress(i);
                if (childAddress != 0) {
                    BTreeNode child = diskRead(childAddress);
                    inOrderTraversal(child, list);
                }
                // Add the current key to the list
                list.add(node.getKey(i));
            }
            // Visit the rightmost child
            long lastChildAddress = node.getChildAddress(node.getNumKeys());
            if (lastChildAddress != 0) {
                BTreeNode lastChild = diskRead(lastChildAddress);
                inOrderTraversal(lastChild, list);
            }
        }
    }

    /**
     * Dumps out all objects in the BTree in an inorder traversal to a table in the
     * database.
     * Not implemented in this version.
     *
     * @param dbName    the name of the database
     * @param tableName the name of the table
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void dumpToDatabase(String dbName, String tableName) throws IOException {
        ensureFileInitialized();

        // Connect to the SQLite database
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbName)) {
            // Create the table if it doesn't exist
            String createTableSQL = "CREATE TABLE IF NOT EXISTS " + tableName +
                    " (key TEXT PRIMARY KEY, frequency INTEGER)";
            try (PreparedStatement stmt = conn.prepareStatement(createTableSQL)) {
                stmt.execute();
            }

            // Prepare the insertion or update statement
            String insertSQL = "INSERT OR REPLACE INTO " + tableName +
                    " (key, frequency) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                List<TreeObject> objects = new ArrayList<>();
                inOrderTraversal(root, objects);

                for (TreeObject obj : objects) {
                    String rawKey = obj.getKey();
                    long frequency = obj.getCount();

                    // Validate and format the key before inserting into the database
                    String formattedKey = formatKey(rawKey);
                    if (formattedKey != null) {
                        pstmt.setString(1, formattedKey);
                        pstmt.setLong(2, frequency);
                        pstmt.executeUpdate();
                    } else {
                        System.err.println("Invalid key skipped: " + rawKey);
                    }
                }
            }
        } catch (SQLException e) {
            throw new IOException("Error dumping to database", e);
        }
    }

    /**
     * Formats a raw key to ensure it is valid and consistent.
     *
     * @param rawKey The raw key to format.
     * @return The formatted key (e.g., "Failed-183.238.178.195") or null if invalid.
     */
    private static String formatKey(String rawKey) {
        if (rawKey == null || rawKey.trim().isEmpty()) {
            return null;
        }

        // Match the key format: Type-IP
        String keyRegex = "(Accepted|Failed|Invalid|reverse)-\\d{1,3}(\\.\\d{1,3}){3}";
        if (rawKey.matches(keyRegex)) {
            return rawKey; // Valid key, return as is
        }

        return null; // Invalid key
    }

    // Close resources when done
    public void close() throws IOException {
        if (randomAccessFile != null) {
            randomAccessFile.getFD().sync();
            randomAccessFile.close();
        }
    }

    public BTreeNode getRoot() {
        return root;
    }
}