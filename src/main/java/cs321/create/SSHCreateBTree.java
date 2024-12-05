package cs321.create;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import cs321.btree.BTree;
import cs321.btree.TreeObject;
import cs321.common.ParseArgumentException;

/**
 * The driver class for building a BTree representation of an SSH Log file.
 */
public class SSHCreateBTree {

    public static void main(String[] args) {
        boolean useCache = false;
        int cacheSize = 1000; // default if not specified
        int degree = 0;
        String sshFileName = null;
        String treeType = null;
        int debugLevel = 0;
        boolean outputToDatabase = false; // optional parameter

        // Parse command-line arguments based on the script's parameters
        // Example call:
        // java -jar build/libs/SSHCreateBTree.jar --cache=1 --degree=0
        // --sshFile=data/SSH_Files/SSH_log.txt --type=accepted-ip --cacheSize=10000
        // --debug=1
        for (String arg : args) {
            if (arg.startsWith("--cache=")) {
                useCache = arg.split("=")[1].equals("1");
            } else if (arg.startsWith("--degree=")) {
                degree = Integer.parseInt(arg.split("=")[1]);
            } else if (arg.startsWith("--sshFile=")) {
                sshFileName = arg.split("=")[1];
            } else if (arg.startsWith("--type=")) {
                treeType = arg.split("=")[1];
            } else if (arg.startsWith("--cacheSize=")) {
                cacheSize = Integer.parseInt(arg.split("=")[1]);
            } else if (arg.startsWith("--debug=")) {
                debugLevel = Integer.parseInt(arg.split("=")[1]);
            } else if (arg.startsWith("--db=")) {
                outputToDatabase = arg.split("=")[1].equals("1");
            } else {
                System.err.println("Invalid argument: " + arg);
                printUsageAndExit();
            }
        }

        // Validate required parameters
        if (sshFileName == null || treeType == null) {
            System.err.println("Missing required arguments: --sshFile and --type must be specified.");
            printUsageAndExit();
        }

        // At this point, we have all parameters needed
        // Generate BTree file name
        String btreeFileName = sshFileName + ".ssh.btree." + treeType + "." + degree;

        try {
            // Create a BTree with the specified degree and file
            BTree btree = new BTree(degree, btreeFileName);

            // Process the SSH log file and insert entries into the BTree
            processSSHLogFile(btree, sshFileName);

            // Close the BTree to ensure all data is written to the file
            btree.close();

            System.out.println("BTree created successfully.");
            System.out.println("BTree file: " + btreeFileName);

            // If debug level is 1, output dump file
            if (debugLevel == 1) {
                String dumpFileName = "dump-" + treeType + "." + degree + ".txt";
                PrintWriter dumpWriter = new PrintWriter(new FileWriter(dumpFileName));
                btree.dumpToFile(dumpWriter);
                dumpWriter.close();
                System.out.println("Dump file created: " + dumpFileName);
            }

            // If output to database is specified
            if (outputToDatabase) {
                insertIntoDatabase(btree, treeType, degree);
                System.out.println("Data inserted into SSHLogDB.db successfully.");
            }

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
     * @param btree     The BTree to insert entries into
     * @param inputFile The SSH log file to process
     * @throws IOException If an I/O error occurs
     */
    private static void processSSHLogFile(BTree btree, String inputFile) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        String line;

        while ((line = reader.readLine()) != null) {
            // Parse the line to extract the key
            String key = parseSSHLogLine(line);
            if (key != null) {
                // Insert the key into the BTree
                btree.insert(new TreeObject(key));
            }
        }

        reader.close();
    }

    /**
     * Parses a line from the SSH log file to extract a key.
     *
     * @param line The line to parse
     * @return The extracted key, or null if no key is found
     */
    private static String parseSSHLogLine(String line) {
        // Example: extracting IP addresses
        String ipRegex = "\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ipRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);

        if (matcher.find()) {
            return matcher.group();
        }

        return null;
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

        String insertSQL = "INSERT OR IGNORE INTO " + tableName + " (key, count) VALUES (?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(insertSQL);

        List<TreeObject> objects = new ArrayList<>();
        btree.inOrderTraversal(btree.getRoot(), objects);
        for (TreeObject obj : objects) {
            pstmt.setString(1, obj.getKey());
            pstmt.setLong(2, obj.getCount());
            pstmt.executeUpdate();
        }

        pstmt.close();
        stmt.close();
        conn.close();
    }

    /**
     * Prints usage message and exits.
     * <p>
     * 
     * @param errorMessage The error message for proper usage
     */
    private static void printUsageAndExit() {
        System.err.println(
                "Usage: java SSHCreateBTree --cache=<0/1> --degree=<degree> --sshFile=<SSH log file> --type=<treeType> --cacheSize=<size> --debug=<0/1> [--db=<0/1>]");
        System.exit(1);
    }
}