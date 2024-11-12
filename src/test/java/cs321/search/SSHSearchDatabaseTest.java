package cs321.search;

import cs321.btree.TreeObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;

class SSHSearchDatabaseTest {

    private Connection connection;

    @BeforeEach
    public void setupDatabase() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");

        try (Statement stmt = connection.createStatement()) {
            // Create the btree_data table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS btree_data (key TEXT PRIMARY KEY, frequency INTEGER)");

            // Insert sample data for testing
            stmt.executeUpdate("INSERT INTO btree_data (key, frequency) VALUES ('testKey1', 5)");
            stmt.executeUpdate("INSERT INTO btree_data (key, frequency) VALUES ('testKey2', 3)");
            stmt.executeUpdate("INSERT INTO btree_data (key, frequency) VALUES ('testKey3', 10)");
        }
    }

    @Test
    void testSearchExistingKey() throws SQLException {
        // Set up arguments for searching an existing key
        SSHSearchDatabaseArguments args = new SSHSearchDatabaseArguments(":memory:", "btree_data", "testKey1");

        // Perform search in the database
        TreeObject result = SSHSearchDatabase.searchDatabase(connection, args.getTableName(), args.getKey());

        // Verify that the search finds the key and that the count is accurate
        assertNotNull(result, "Expected to find the key, but it was not found.");
        assertEquals("testKey1", result.getKey(), "Key mismatch.");
        assertEquals(5, result.getCount(), "Frequency mismatch.");
    }

    @Test
    void testSearchAnotherExistingKey() throws SQLException {
        // Set up arguments for searching another existing key
        SSHSearchDatabaseArguments args = new SSHSearchDatabaseArguments(":memory:", "btree_data", "testKey3");

        // Perform search in the database
        TreeObject result = SSHSearchDatabase.searchDatabase(connection, args.getTableName(), args.getKey());

        // Verify that the search finds the key and that the count is accurate
        assertNotNull(result, "Expected to find the key, but it was not found.");
        assertEquals("testKey3", result.getKey(), "Key mismatch.");
        assertEquals(10, result.getCount(), "Frequency mismatch.");
    }

    @Test
    void testSearchNonExistingKey() throws SQLException {
        // Set up arguments for a key that doesn’t exist
        SSHSearchDatabaseArguments args = new SSHSearchDatabaseArguments(":memory:", "btree_data", "nonExistentKey");

        // Perform search in the database
        TreeObject result = SSHSearchDatabase.searchDatabase(connection, args.getTableName(), args.getKey());

        // Verify that the search returns null for a non-existing key
        assertNull(result, "Expected no result for a non-existing key.");
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
    }
}