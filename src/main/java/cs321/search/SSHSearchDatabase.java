package cs321.search;

import cs321.common.ParseArgumentException;
import cs321.common.ParseArgumentUtils;
import cs321.btree.TreeObject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * The driver class for searching a Database of a B-Tree.
 */
public class SSHSearchDatabase
{
    private static final String DB_URL_PREFIX = "jdbc:sqlite:";

    public static void main(String[] args) throws Exception {
        try {
            SSHSearchDatabaseArguments parsedArgs = parseArguments(args);

            // Establish a connection to the database
            String dbUrl = DB_URL_PREFIX + parsedArgs.getDbName();

            try (Connection connection = DriverManager.getConnection(dbUrl)) {
                System.out.println("Connected to database: " + parsedArgs.getDbName());

                // Perform the search in the B-Tree database
                TreeObject result = searchDatabase(connection, parsedArgs.getTableName(), parsedArgs.getKey());

                if (result != null) {
                    System.out.println("Key found: " + result.getKey());
                } else {
                    System.out.println("Key not found.");
                }
            } catch (SQLException e) {
                System.err.println("Error connecting to the database: " + e.getMessage());
            }
        } catch (ParseArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    /**
     * Parses command-line arguments and returns an argument object.
     */
    private static SSHSearchDatabaseArguments parseArguments(String[] args) throws ParseArgumentException {
        ParseArgumentUtils argumentParser = new ParseArgumentUtils(args);
        String dbName = argumentParser.getValue("-d");
        String tableName = argumentParser.getValue("-t");
        String key = argumentParser.getValue("-k");

        if (dbName == null || tableName == null || key == null) {
            throw new ParseArgumentException("Database name, table name, and key are required.");
        }

        return new SSHSearchDatabaseArguments(dbName, tableName, key);
    }

    /**
     * Searches the BTree database for a given key in the specified table.
     */
    private static TreeObject searchDatabase(Connection connection, String tableName, String key) throws SQLException {
        String query = "SELECT * FROM " + tableName + " WHERE key = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, key);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    long frequency = rs.getLong("frequency");
                    return new TreeObject(key, frequency);
                }
            }
        }

        return null; // Key not found
    }
}
