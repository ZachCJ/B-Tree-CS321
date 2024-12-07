package cs321.search;

import cs321.btree.BTree;
import cs321.btree.TreeObject;
import cs321.common.ParseArgumentException;
import cs321.search.SSHSearchBTreeArguments;

import org.junit.Test;

import static org.junit.Assert.*;
import java.io.File;

import org.junit.After;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Test;

import cs321.btree.BTree;
import cs321.btree.TreeObject;

public class SSHSearchBTreeTest {

    private static String testFilename = "testfile";

    @After
    public void cleanupTests() {
        deleteTestFile(testFilename);
    }

    @Test
    public void testBTreeInitialization() {
        try {
            BTree bTree = new BTree(3, testFilename);
            assertNotNull("BTree instance should be initialized", bTree);
        } catch (Exception e) {
            fail("BTree initialization threw an exception: " + e.getMessage());
        }
    }

    @Test
    public void testInsertAndSearch() {
        try {
            BTree bTree = new BTree(3, testFilename);
            TreeObject obj1 = new TreeObject("key1");
            TreeObject obj2 = new TreeObject("key2");

            bTree.insert(obj1);
            bTree.insert(obj2);

            TreeObject foundObj1 = bTree.search("key1");
            TreeObject foundObj2 = bTree.search("key2");

            assertEquals("Inserted object 1 should match searched object", obj1, foundObj1);
            assertEquals("Inserted object 2 should match searched object", obj2, foundObj2);
        } catch (Exception e) {
            fail("Insert or search operation threw an exception: " + e.getMessage());
        }
    }

    @Test
    public void testSearchNotFound() {
        try {
            BTree bTree = new BTree(3, testFilename);
            TreeObject obj1 = new TreeObject("key1");

            bTree.insert(obj1);

            TreeObject foundObj = bTree.search("key2");
            assertNull("Searching for a non-existent key should return null", foundObj);
        } catch (Exception e) {
            fail("Search operation threw an exception: " + e.getMessage());
        }
    }

    @Test
    public void testInvalidFileHandling() {
        try {
            new BTree(3, "invalid/path/to/file");
            fail("BTree should throw an exception when initialized with an invalid file path");
        } catch (Exception e) {
            assertTrue("Exception message should indicate invalid file path",
                    e.getMessage().contains("Failed to initialize BTree file"));
        }
    }

    @Test
    public void parseCorrectArgumentsTest() {
        String[] args = new String[]{
                "--cache=<1>", "--degree=<20>",
                "--btree-file=<fileNameGbk.gbk>",
                "--query-file=<fileNameGbk.gbk>",
                "--top-frequency=<10>", "--cache-size=<100>",
                "--debug=<1>"
        };

        SSHSearchBTreeArguments expectedConfiguration = new SSHSearchBTreeArguments(
                true,
                20,
                "fileNameGbk.gbk",
                "fileNameGbk.gbk",
                10,
                100,
                1
        );

        try {
            SSHSearchBTreeArguments actualConfiguration = SSHSearchBTreeArguments.parseArguments(args);
            assertEquals(expectedConfiguration, actualConfiguration);
        } catch (ParseArgumentException e) {
            fail("ParseArgumentException was thrown: " + e.getMessage());
        }
    }

    @Test
    public void parseDefaultValuesTest() {
        String[] args = new String[]{
                "--cache=<0>", "--degree=<2>",
                "--btree-file=<fileNameGbk.gbk>",
                "--query-file=<fileNameGbk.gbk>"
        };

        SSHSearchBTreeArguments expectedConfiguration = new SSHSearchBTreeArguments(
                false,
                2,
                "fileNameGbk.gbk",
                "fileNameGbk.gbk",
                0,
                0,
                0
        );

        try {
            SSHSearchBTreeArguments actualConfiguration = SSHSearchBTreeArguments.parseArguments(args);
            assertEquals(expectedConfiguration, actualConfiguration);
        } catch (ParseArgumentException e) {
            fail("ParseArgumentException was thrown: " + e.getMessage());
        }
    }

    @Test
    public void parseBadOptionTest() {
        String[] args = new String[]{
                "--cache=<1>", "--degree=<20>",
                "--btree-file=<fileNameGbk.gbk>",
                "--query-file=<fileNameGbk.gbk>",
                "--top-frequency=<12>", "--cache-size=<100>",
                "--debug=<1>"
        };

        try {
            SSHSearchBTreeArguments.parseArguments(args);
            fail("Expected ParseArgumentException due to unknown option.");
        } catch (ParseArgumentException e) {
            assertEquals("Invalid top Frequency", e.getMessage());
        }
    }

    @Test
    public void testEmptyTreeSearch() {
        try {
            BTree bTree = new BTree(3, testFilename);
            TreeObject foundObj = bTree.search("key1");
            assertNull("Searching an empty tree should return null", foundObj);
        } catch (Exception e) {
            fail("Search on empty tree threw an exception: " + e.getMessage());
        }
    }

    @Test
    public void testInsertWithCount() {
        try {
            BTree bTree = new BTree(3, testFilename);
            TreeObject obj1 = new TreeObject("key1", 5);

            bTree.insert(obj1);

            TreeObject foundObj = bTree.search("key1");
            assertNotNull("Inserted object should be found", foundObj);
            assertEquals("Count of found object should match inserted object", 5, foundObj.getCount());
        } catch (Exception e) {
            fail("Insert with count threw an exception: " + e.getMessage());
        }
    }

    /**
     * Utility method to help cleanup the system after unit testing
     *
     * @param filename - the file to delete from the system
     *                 WARNING: deletion is unchecked. Only directories are
     *                 prevented from being deleted.
     *                 Pass a filename only to a file that should be deleted
     *                 or could be restored.
     */
    private static void deleteTestFile(String filename) {
        File file = new File(filename);
        if (file.exists() && !file.isDirectory()) {
            System.out.println("Deleting " + filename);
            file.delete();
        }
    }
}
