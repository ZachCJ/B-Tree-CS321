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

    private static BTree SSHLogTree;

    /**
     * Main driver of the program.
     *
     * @param args Command-line arguments
     */
    public static void main(String[] args) {
        boolean useCache;
        int cacheSize;
        int degree;
        String sshFileName;
        String treeType;
        int debugLevel = 0;
        boolean outputToDatabase;
        try {
            SSHCreateBTreeArguments parsedArgs = SSHCreateBTreeArguments.parseArguments(args);

            // Extract arguments
            useCache = parsedArgs.isUseCache();
            cacheSize = parsedArgs.getCacheSize();
            degree = parsedArgs.getDegree();
            sshFileName = parsedArgs.getSSHFileName();
            treeType = parsedArgs.getTreeType();
            debugLevel = parsedArgs.getDebugLevel();
            outputToDatabase = parsedArgs.isOutputToDatabase();

            SSHParseKeys.setTreeType(treeType);

            // Calculate the optimum degree if it is 0
            if (degree == 0) {
                degree = calculateOptimumDegree();
            }

        // At this point, we have all parameters needed
        // Generate BTree file name
        String btreeFileName = sshFileName + ".ssh.btree." + treeType + "." + degree;

            // Create a BTree with the specified degree and file
            if(useCache) {
                SSHLogTree = new BTree(degree, btreeFileName, cacheSize);
            } else {
                SSHLogTree = new BTree(degree,btreeFileName);
            }

            // Process the SSH log file and insert entries into the BTree
            
            processSSHLogFile(SSHLogTree, sshFileName);


            // Close the BTree to ensure all data is written to the file
            SSHLogTree.close();

            System.out.println("BTree created successfully.");
            System.out.println("BTree file: " + btreeFileName);



            // If debug level is 1, output dump file
            if (debugLevel == 1) {
                String dumpFileName = "dump-" + treeType + ".0.txt"; // Use 0 in the filename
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

            // Close the BTree to ensure all data is written to the file
            SSHLogTree.close();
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

     /**
     * Processes the SSH log file and inserts entries into the BTree.
     * @param btree     The BTree to insert entries into
     * @param inputFile The SSH log file to process
     * @throws IOException If an I/O error occurs
     */
      private static void processSSHLogFile(BTree btree, String inputFile) throws IOException {
        System.out.println("Opening file: " + inputFile);

        // Use try-with-resources to ensure the file is closed properly
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            int lineCount = 0, insertCount = 0;

            while ((line = reader.readLine()) != null) {
                lineCount++;
                String key = SSHFileReader.parseLine(line);
                if (key != null) {
                    btree.insert(new TreeObject(key));
                    insertCount++;
                }
            }
            System.out.println("Processed " + lineCount + " lines, inserted " + insertCount + " keys.");
        } catch (IOException e) {
            System.err.println("Error reading SSH log file: " + inputFile);
            e.printStackTrace();
            throw e;
        }
    }


    private static void insertIntoDatabase(BTree btree, String treeType, int degree) throws SQLException, IOException {
        String dbName = "SSHLogDB.db";
        String tableName = treeType.replace("-", "");

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbName)) {
            // Create table if it does not exist
            String createTableSQL = "CREATE TABLE IF NOT EXISTS " + tableName + " (key TEXT PRIMARY KEY, frequency INTEGER)";
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTableSQL);
            }

            // Insert data into the table
            String insertSQL = "INSERT OR REPLACE INTO " + tableName + " (key, frequency) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                List<TreeObject> objects = new ArrayList<>();
                btree.inOrderTraversal(btree.getRoot(), objects);
                for (TreeObject obj : objects) {
                    pstmt.setString(1, obj.getKey());
                    pstmt.setLong(2, obj.getCount());
                    pstmt.executeUpdate();
                }
            }
        }
    }

    /**
     * Prints usage message and exits.
     */

    private static void printUsageAndExit(String errorMessage) {
        System.err.println("Error: " + errorMessage);
        System.err.println("Usage: java -jar build/libs/SSHCreateBTree --cache=<0/1> --degree=<btree-degree>");
        System.err.println("\t--sshFile=<ssh-File> --type=<tree-type> [--cache-size=<n>]");
        System.err.println("\t--database=<yes/no> [--debug=<0|1>]");
        System.err.println("If cache is set to 1, cache-size needs to be set to a value between 100-10000(inclusive)");
        System.err.println("Available tree-types: accepted-ip, accepted-time, invalid-ip, invalid-time, failed-ip,");
        System.err.println("\tfailed-time, reverseaddress-ip, reverseaddress-time, user-ip");
        System.err.println("Debug level 0 - Diagnostic, help, and status messages are printed to standard error stream.");
        System.err.println("Debug level 2 - Writes dump files");
        System.exit(1);
    }
}