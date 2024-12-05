package cs321.create;

import cs321.btree.BTree;
import cs321.btree.TreeObject;
import cs321.common.ParseArgumentException;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * The driver class for building a BTree representation of an SSH Log file.
 */
public class SSHCreateBTree {

    enum keyType {
        accepted_IP,
        accepted_Time,
        failed_IP,
        failed_Time,
        invalid_IP,
        invalid_Time,
        reverseAddress_IP,
        reverseAddress_Time,
        user_IP
    }

    private static BTree SSHLogTree;
    private static keyType type;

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

            type = convertTreeType(treeType);

            // Generate BTree file name
            String btreeFileName = sshFileName + ".ssh.btree." + treeType + "." + degree;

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
     * @param btree The BTree to insert entries into
     * @param inputFile The SSH log file to process
     * @throws IOException If an I/O error occurs
     */
    private static void processSSHLogFile(BTree btree, String inputFile) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        String line;

        while ((line = reader.readLine()) != null) {
            // Parse the line to extract relevant data (e.g., IP addresses)
            String key = parseSSHLogLine(line);
            if (key != null) {
                // Insert the key into the BTree
                btree.insert(new TreeObject(key));
            }
        }

        reader.close();
    }

    private static String parseSSHLogLine(String line) {
        String key = "";
        String IP = parseSSHLogLineIP(line);
        String time;
        String temp;
        switch (type) {
            case accepted_IP:
                temp = parseSSHLogLineAccepted(line);
                if(IP == null || temp == null) {
                    return null;
                }
                break;
            case accepted_Time:

                break;
            case failed_IP:
                if(IP == null) {
                    return null;
                }
                break;
            case failed_Time:

                break;
            case invalid_IP:
                if(IP == null) {
                    return null;
                }
                break;
            case invalid_Time:

                break;
            case reverseAddress_IP:
                if(IP == null) {
                    return null;
                }
                break;
            case reverseAddress_Time:

                break;
            case user_IP:
                if(IP == null) {
                    return null;
                }
                break;
            default:
                return null;
        }
        return key;
    }

    /**
     * Parses a line from the SSH log file to extract a key.
     *
     * @param line The line to parse
     * @return The extracted IP, or null if no IP is found
     */
    private static String parseSSHLogLineIP(String line) {
        // This regex matches IP addresses in the log line
        String ipRegex = "[0-9]";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ipRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);

        if (matcher.find()) {
            return matcher.group();
        }

        return null;
    }

    /**
     * Parses a line from the SSH log file to extract a key.
     *
     * @param line The line to parse
     * @return The extracted IP, or null if no IP is found
     */
    private static String parseSSHLogLineAccepted(String line) {
        // This regex matches IP addresses in the log line
        if(line.contains("Accepted")) {
            return "accepted";
        }

        return null;
    } 

    /**
     * Parses a line from the SSH log file to extract a key.
     *
     * @param line The line to parse
     * @return The extracted IP, or null if no IP is found
     */
    private static String parseSSHLogLineTime(String line) {
        // This regex matches IP addresses in the log line
        String ipRegex = "[0-9]";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ipRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);

        if (matcher.find()) {
            return matcher.group();
        }

        return null;
    }

    private static keyType convertTreeType(String type) {
        switch (type) {
            case "accepted-ip":
                return keyType.accepted_IP;
            case "accepted-time":
                return keyType.accepted_Time;
            case "invalid-ip":
                return keyType.invalid_IP;
            case "invalid-time":
                return keyType.invalid_Time;
            case "failed-ip":
                return keyType.failed_IP;
            case "failed-time":
                return keyType.failed_Time;
            case "reverseaddress-ip":
                return keyType.reverseAddress_IP;
            case "reverseaddress-time":
                return keyType.reverseAddress_Time;
            case "user-ip":
                return keyType.user_IP;
            default:
                printUsageAndExit("Something went wrong with treeType when parsing");
                break;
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
