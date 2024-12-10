package cs321.search;

import cs321.btree.TreeObject;
import org.junit.Before;
import org.junit.After;
import org.junit.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

import static org.junit.Assert.*;
/*
public class SSHSearchDatabaseTest {

    private Connection connection;

    @Before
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
    public void testSearchExistingKey() throws SQLException {
        // Set up arguments for searching an existing key
        SSHSearchDatabaseArguments args = new SSHSearchDatabaseArguments(":memory:", "btree_data", "testKey1");

        // Perform search in the database
        TreeObject result = SSHSearchDatabase.searchDatabase(connection, args.getTableName(), args.getKey());

        // Verify that the search finds the key and that the count is accurate
        assertNotNull("Expected to find the key, but it was not found.", result);
        assertEquals("Key mismatch.", "testKey1", result.getKey());
        assertEquals("Frequency mismatch.", 5, result.getCount());
    }

    @Test
    public void testSearchAnotherExistingKey() throws SQLException {
        // Set up arguments for searching another existing key
        SSHSearchDatabaseArguments args = new SSHSearchDatabaseArguments(":memory:", "btree_data", "testKey3");

        // Perform search in the database
        TreeObject result = SSHSearchDatabase.searchDatabase(connection, args.getTableName(), args.getKey());

        // Verify that the search finds the key and that the count is accurate
        assertNotNull("Expected to find the key, but it was not found.", result);
        assertEquals("Key mismatch.", "testKey3", result.getKey());
        assertEquals("Frequency mismatch.", 10, result.getCount());
    }

    @Test
    public void testSearchNonExistingKey() throws SQLException {
        // Set up arguments for a key that doesn’t exist
        SSHSearchDatabaseArguments args = new SSHSearchDatabaseArguments(":memory:", "btree_data", "nonExistentKey");

        // Perform search in the database
        TreeObject result = SSHSearchDatabase.searchDatabase(connection, args.getTableName(), args.getKey());

        // Verify that the search returns null for a non-existing key
        assertNull("Expected no result for a non-existing key.", result);
    }

    @After
    public void tearDown() throws SQLException {
        connection.close();
    }
}
    */