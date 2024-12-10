package cs321.create;

import java.io.BufferedReader;
import java.io.File;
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
import java.util.regex.Pattern;
import java.util.regex.Matcher;

import cs321.btree.BTree;
import cs321.btree.TreeObject;
import cs321.common.ParseArgumentException;
import cs321.common.SSHParseKeys;

/**
 * The driver class for building a BTree representation of an SSH Log file.
 */
public class SSHCreateBTree {
    private static final String LOG_REGEX = "^(\\d{2}/\\d{2}) (\\d{2}:\\d{2}:\\d{2}) (Accepted|Failed|Invalid|reverse|Address) (\\S+) (\\d+\\.\\d+\\.\\d+\\.\\d+)";
    private static final Pattern LOG_PATTERN = Pattern.compile(LOG_REGEX);

    public static void main(String[] args) {
        try {
            SSHCreateBTreeArguments parsedArgs = SSHCreateBTreeArguments.parseArguments(args);

            boolean useCache = parsedArgs.isUseCache();
            int degree = parsedArgs.getDegree();
            String sshFileName = parsedArgs.getSSHFileName();
            String baseName = new File(sshFileName).getName();
            String treeType = parsedArgs.getTreeType();
            String btreeFileName = baseName + ".ssh.btree." + treeType + ".0";
            int cacheSize = parsedArgs.getCacheSize();
            int debugLevel = parsedArgs.getDebugLevel();
            boolean outputToDatabase = parsedArgs.isOutputToDatabase();

            // Set the SSHParseKeys tree type based on treeType argument
            SSHParseKeys.setTreeType(treeType);

            // Calculate the optimum degree if it is 0
            if (degree == 0) {
                degree = calculateOptimumDegree();
            }

            // Create a BTree with the specified degree and file
            BTree btree = new BTree(degree, btreeFileName);

            // Process the SSH log file and insert entries into the BTree
            processSSHLogFile(btree, sshFileName);

            // If debug level is 1, output dump file
            if (debugLevel == 1) {
                String dumpFileName = "dump-" + treeType + ".0.txt"; // Use 0 in the filename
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

            // Close the BTree to ensure all data is written to the file
            btree.close();
            System.out.println("BTree created successfully.");
            System.out.println("BTree file: " + btreeFileName);
        } catch (ParseArgumentException e) {
            System.err.println("Error: " + e);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error processing SSH log file: " + e);
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("Error inserting data into database: " + e);
            System.exit(1);
        }
    }

    private static int calculateOptimumDegree() {
        int diskBlockSize = 4096;
        int nodeSize = 128;
        return diskBlockSize / nodeSize;
    }

    private static void processSSHLogFile(BTree btree, String inputFile) throws IOException {
        System.out.println("Opening file: " + inputFile);

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            int lineCount = 0, insertCount = 0;

            while ((line = reader.readLine()) != null) {
                lineCount++;
                // Parse the log line using SSHParseKeys
                String key = SSHParseKeys.parseSSHLogLine(line);
                if (key != null) {
                    btree.insert(new TreeObject(key)); // Add parsed key to the BTree
                    insertCount++;
                }
            }

            System.out.println("Processed " + lineCount + " lines, inserted " + insertCount + " keys.");
        } catch (IOException e) {
            System.err.println("Error reading SSH log file: " + inputFile);
            throw e;
        }
    }

    private static String parseSSHLogLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        Matcher matcher = LOG_PATTERN.matcher(line);
        if (matcher.matches()) {
            String date = matcher.group(1);
            String time = matcher.group(2);
            String type = matcher.group(3);
            String user = matcher.group(4);
            String ip = matcher.group(5);

            switch (type) {
                case "Accepted":
                case "Failed":
                case "Invalid":
                    return type + "-" + user + "-" + ip;
                case "reverse":
                case "Address":
                    return type + "-" + ip;
                default:
                    return null;
            }
        }

        return null;
    }

    private static void insertIntoDatabase(BTree btree, String treeType, int degree) throws SQLException, IOException {
        String dbName = "SSHLogDB.db";
        String tableName = "\"" + treeType + "\"";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbName)) {
            // Create table if it does not exist
            String createTableSQL = "CREATE TABLE IF NOT EXISTS " + tableName + " (key TEXT PRIMARY KEY, frequency INTEGER)";
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTableSQL);
            }

            // Insert or update keys and frequencies
            String insertSQL = "INSERT OR REPLACE INTO " + tableName + " (key, frequency) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                List<TreeObject> objects = new ArrayList<>();
                btree.inOrderTraversal(btree.getRoot(), objects);

                for (TreeObject obj : objects) {
                    String key = obj.getKey(); // Raw key from BTree
                    if (key != null) {
                        pstmt.setString(1, key); // Insert the parsed key
                        pstmt.setLong(2, obj.getCount()); // Insert the frequency
                        pstmt.executeUpdate();
                    }
                }
            }
        }
    }

    /**
     * Formats the raw key based on the tree type and log line conventions.
     *
     * @param rawKey   The raw key from the BTree.
     * @param treeType The type of the table being processed.
     * @return A properly formatted key (just the IP or specific format), or null if the key is invalid.
     */
    private static String formatKey(String rawKey, String treeType) {
        if (rawKey == null || rawKey.trim().isEmpty()) {
            return null;
        }

        // Match the key format against expected log patterns
        Matcher matcher = LOG_PATTERN.matcher(rawKey);
        if (matcher.matches()) {
            String type = matcher.group(3);
            String ip = matcher.group(5);

            // Extract only the IP address for database entries
            switch (type) {
                case "Accepted":
                    return "Accepted-" + ip; // Expected: Accepted-IP
                case "Failed":
                    return "Failed-" + ip; // Expected: Failed-IP
                case "Invalid":
                    return "Invalid-" + ip; // Expected: Invalid-IP
                case "reverse":
                    return "reverse-" + ip; // Expected: reverse-IP
                case "Address":
                    return "Address-" + ip; // Expected: Address-IP
                default:
                    return null;
            }
        }
        return null;
    }
}
