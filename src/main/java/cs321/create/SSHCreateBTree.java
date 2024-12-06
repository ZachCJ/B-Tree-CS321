package cs321.create;

import cs321.btree.BTree;
import cs321.btree.TreeObject;
import cs321.common.ParseArgumentException;
import cs321.common.SSHParseKeys;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * The driver class for building a BTree representation of an SSH Log file.
 */
public class SSHCreateBTree {

    private static BTree SSHLogTree;

    /**
     * Main driver of the program.
     *
     * @param args Command-line arguments
     */
    public static void main(String[] args) {
        try {
            // Parse command-line arguments
            SSHCreateBTreeArguments myArgs = SSHCreateBTreeArguments.parseArguments(args);

            // Extract arguments
            boolean useCache = myArgs.isUseCache();
            int cacheSize = myArgs.getCacheSize();
            int degree = myArgs.getDegree();
            String sshFileName = myArgs.getSSHFileName();
            String treeType = myArgs.getTreeType();
            int debugLevel = myArgs.getDebugLevel();
            boolean outputToDatabase = myArgs.isOutputToDatabase();

            SSHParseKeys.setTreeType(treeType);

            // Generate BTree file name
            String btreeFileName = sshFileName + ".ssh.btree." + treeType + "." + degree;

            // Create a BTree with the specified degree and file
            SSHLogTree = new BTree(degree, btreeFileName);

            // Process the SSH log file and insert entries into the BTree
            processSSHLogFile(sshFileName);

            // Close the BTree to ensure all data is written to the file
            SSHLogTree.close();

            System.out.println("BTree created successfully.");
            System.out.println("BTree file: " + btreeFileName);

            // If debug level is 1, output dump file
            if (debugLevel == 1) {
                String dumpFileName = "dump-" + treeType + "." + degree + ".txt";
                PrintWriter dumpWriter = new PrintWriter(new FileWriter(dumpFileName));
                SSHLogTree.dumpToFile(dumpWriter);
                dumpWriter.close();
                System.out.println("Dump file created: " + dumpFileName);
            }

            // If output to database is specified
            if (outputToDatabase) {
                insertIntoDatabase(SSHLogTree, treeType, degree);
                System.out.println("Data inserted into SSHLogDB.db successfully.");
            }

        } catch (ParseArgumentException e) {
            printUsageAndExit(e.getMessage());
        } catch (IOException e) {
            System.err.println("Error processing SSH log file: " + e.getMessage());
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("Error inserting data into database: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Processes the SSH log file and inserts entries into the BTree.
     *
     * @param inputFile The SSH log file to process
     * @throws IOException If an I/O error occurs
     */
    private static void processSSHLogFile(String inputFile) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        String line;

        while ((line = reader.readLine()) != null) {
            // Parse the line to extract relevant data (e.g., IP addresses)
            String key = SSHParseKeys.parseSSHLogLine(line);
            if (key != null) {
                // Insert the key into the BTree
                SSHLogTree.insert(new TreeObject(key));
            }
        }

        reader.close();
    }

    /**
     * Inserts unique values from the BTree into the SSHLogDB.db database.
     *
     * @param btree    The BTree containing the unique values
     * @param treeType The type of the tree (used for table naming)
     * @param degree   The degree of the BTree (used for table naming)
     * @throws SQLException If a database error occurs
     * @throws IOException  If an I/O error occurs during traversal
     */
    private static void insertIntoDatabase(BTree btree, String treeType, int degree) throws SQLException, IOException {
        // Establish database connection
        Connection conn = DriverManager.getConnection("jdbc:sqlite:SSHLogDB.db");
        Statement stmt = conn.createStatement();

        // Create table name based on treeType and degree
        String tableName = "UniqueValues_" + treeType + "_" + degree;

        // Create table if it doesn't exist
        String createTableSQL = "CREATE TABLE IF NOT EXISTS " + tableName + " (" +
                "key TEXT PRIMARY KEY, " +
                "count INTEGER" +
                ")";
        stmt.executeUpdate(createTableSQL);

        // Prepare insert statement
        String insertSQL = "INSERT OR IGNORE INTO " + tableName + " (key, count) VALUES (?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(insertSQL);

        // Perform inorder traversal and insert keys
        List<TreeObject> objects = new ArrayList<>();
        btree.inOrderTraversal(btree.getRoot(), objects);
        for (TreeObject obj : objects) {
            pstmt.setString(1, obj.getKey());
            pstmt.setLong(2, obj.getCount());
            pstmt.executeUpdate();
        }

        // Close resources
        pstmt.close();
        stmt.close();
        conn.close();
    }

    /**
     * Prints usage message and exits.
     * <p>
     * @param errorMessage The error message for proper usage
     */
    private static void printUsageAndExit(String errorMessage) {
        System.err.println("Error: " + errorMessage);
        System.err.println("Usage: java SSHCreateBTree [options] <SSH log file>");
        System.err.println("Options:");
        System.err.println("  -d <degree>               : Degree of the B-Tree (minimum 2)");
        System.err.println("  -c                        : Use cache");
        System.err.println("  -cs <cacheSize>           : Size of the cache (if cache is used)");
        System.err.println("  -t <treeType>             : Type of the tree (e.g., BTree)");
        System.err.println("  -debug <debugLevel>       : Debug level (0 or 1)");
        System.err.println("  -db                       : Output unique values to SSHLogDB.db");
        System.exit(1);
    }
}
