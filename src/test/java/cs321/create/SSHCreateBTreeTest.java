package cs321.create;

import cs321.common.ParseArgumentException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class SSHCreateBTreeTest {

    @Test
    public void parseCorrectArgumentsWithDatabaseTest() {
        String[] args = new String[]{
                "--cache=1", "--degree=20",
                "--sshFile=fileNameGbk.gbk",
                "--type=accepted-ip", "--cache-size=100",
                "--database=yes", "--debug=1"
        };

        SSHCreateBTreeArguments expectedConfiguration = new SSHCreateBTreeArguments(
                true,
                20,
                "fileNameGbk.gbk",
                "accepted-ip",
                100,
                1,
                true
        );

        try {
            SSHCreateBTreeArguments actualConfiguration = SSHCreateBTreeArguments.parseArguments(args);
            assertEquals(expectedConfiguration.getCacheSize(), actualConfiguration.getCacheSize());
            assertEquals(expectedConfiguration.getDebugLevel(), actualConfiguration.getDebugLevel());
            assertEquals(expectedConfiguration.getDegree(), actualConfiguration.getDegree());
        } catch (ParseArgumentException e) {
            fail("ParseArgumentException was thrown: " + e.getMessage());
        }
    }

    @Test
    public void parseDefaultValuesTest() {
        String[] args = new String[]{
                "--cache=0", "--degree=2",
                "--sshFile=fileNameGbk.gbk",
                "--type=accepted-ip",
                "--database=no"
        };

        SSHCreateBTreeArguments expectedConfiguration = new SSHCreateBTreeArguments(
                false,
                2,
                "fileNameGbk.gbk",
                "accepted-ip",
                0,
                0,
                false
        );

        try {
            SSHCreateBTreeArguments actualConfiguration = SSHCreateBTreeArguments.parseArguments(args);
            assertEquals(expectedConfiguration.getCacheSize(), actualConfiguration.getCacheSize());
            assertEquals(expectedConfiguration.getDebugLevel(), actualConfiguration.getDebugLevel());
            assertEquals(expectedConfiguration.getDegree(), actualConfiguration.getDegree());
        } catch (ParseArgumentException e) {
            fail("ParseArgumentException was thrown: " + e.getMessage());
        }
    }

    @Test
    public void parseBadOptionTest() {
        String[] args = new String[]{
                "--cache=1", "--degree=20",
                "--sshFile=fileNameGbk.gbk",
                "--type=accepted-ip",
                "--database=no", "--debug=1"
        };

        try {
            SSHCreateBTreeArguments.parseArguments(args);
            fail("Expected ParseArgumentException due to unknown option.");
        } catch (ParseArgumentException e) {
            assertEquals("Cache size value not provided.", e.getMessage());
        }
    }

    @Test
    public void testParseValidSSHLogLine() throws Exception {
        Method parseMethod = SSHCreateBTree.class.getDeclaredMethod("parseSSHLogLine", String.class);
        parseMethod.setAccessible(true);

        String validLine = "01/01 12:34:56 Accepted username 192.168.0.10";
        String expected = "Accepted-username-192.168.0.10";
        String actual = (String) parseMethod.invoke(null, validLine);
        assertEquals("Parsed key does not match expected value", expected, actual);
    }

    @Test
    public void testParseInvalidSSHLogLine() throws Exception {
        Method parseMethod = SSHCreateBTree.class.getDeclaredMethod("parseSSHLogLine", String.class);
        parseMethod.setAccessible(true);

        String invalidLine = "This is not a valid log line";
        String actual = (String) parseMethod.invoke(null, invalidLine);
        assertEquals("Invalid line should return null", null, actual);

        String emptyLine = "   ";
        actual = (String) parseMethod.invoke(null, emptyLine);
        assertEquals("Empty line should return null", null, actual);
    }

    @Test
    public void testFormatKey() throws Exception {
        Method formatMethod = SSHCreateBTree.class.getDeclaredMethod("formatKey", String.class, String.class);
        formatMethod.setAccessible(true);

        String rawKey = "01/01 12:34:56 Accepted username 192.168.0.10";
        String expected = "Accepted-192.168.0.10";
        String actual = (String) formatMethod.invoke(null, rawKey, "accepted-ip");
        assertEquals("Formatted key does not match expected value", expected, actual);

        rawKey = "01/01 12:34:56 Failed otheruser 10.0.0.5";
        expected = "Failed-10.0.0.5";
        actual = (String) formatMethod.invoke(null, rawKey, "failed-ip");
        assertEquals("Formatted key for failed type does not match expected value", expected, actual);

        rawKey = "Not a valid key line";
        actual = (String) formatMethod.invoke(null, rawKey, "accepted-ip");
        assertEquals("Invalid formatted key should return null", null, actual);
    }

    @Test
    public void testCalculateOptimumDegree() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Method calcMethod = SSHCreateBTree.class.getDeclaredMethod("calculateOptimumDegree");
        calcMethod.setAccessible(true);

        int expected = 4096 / 128;
        int actual = (int) calcMethod.invoke(null);
        assertEquals("Optimum degree does not match expected calculation", expected, actual);
    }

    @Test
    public void testParseInvalidTypeLogLine() throws Exception {
        Method parseMethod = SSHCreateBTree.class.getDeclaredMethod("parseSSHLogLine", String.class);
        parseMethod.setAccessible(true);

        String line = "02/14 00:00:00 Invalid testuser 123.123.123.123";
        String expected = "Invalid-testuser-123.123.123.123";
        String actual = (String) parseMethod.invoke(null, line);
        assertEquals("Parsed key for Invalid type does not match expected value", expected, actual);
    }

    @Test
    public void testParseAddressLogLine() throws Exception {
        Method parseMethod = SSHCreateBTree.class.getDeclaredMethod("parseSSHLogLine", String.class);
        parseMethod.setAccessible(true);

        String line = "03/10 10:10:10 Address someuser 11.22.33.44";
        String expected = "Address-11.22.33.44";
        String actual = (String) parseMethod.invoke(null, line);
        assertEquals("Parsed key for Address type does not match expected value", expected, actual);
    }

    @Test
    public void testParseReverseLogLine() throws Exception {
        Method parseMethod = SSHCreateBTree.class.getDeclaredMethod("parseSSHLogLine", String.class);
        parseMethod.setAccessible(true);

        String line = "12/31 23:59:59 reverse reverseUser 255.255.255.255";
        String expected = "reverse-255.255.255.255";
        String actual = (String) parseMethod.invoke(null, line);
        assertEquals("Parsed key for reverse type does not match expected value", expected, actual);
    }

    @Test
    public void testFormatKeyForInvalidType() throws Exception {
        Method formatMethod = SSHCreateBTree.class.getDeclaredMethod("formatKey", String.class, String.class);
        formatMethod.setAccessible(true);

        String rawKey = "02/14 00:00:00 Invalid testuser 123.123.123.123";
        String expected = "Invalid-123.123.123.123";
        String actual = (String) formatMethod.invoke(null, rawKey, "invalid-ip");
        assertEquals("Formatted key for Invalid type does not match expected value", expected, actual);
    }

    @Test
    public void testFormatKeyForAddressType() throws Exception {
        Method formatMethod = SSHCreateBTree.class.getDeclaredMethod("formatKey", String.class, String.class);
        formatMethod.setAccessible(true);

        String rawKey = "03/10 10:10:10 Address someuser 11.22.33.44";
        String expected = "Address-11.22.33.44";
        String actual = (String) formatMethod.invoke(null, rawKey, "address-ip");
        assertEquals("Formatted key for Address type does not match expected value", expected, actual);
    }

    @Test
    public void testFormatKeyForReverseType() throws Exception {
        Method formatMethod = SSHCreateBTree.class.getDeclaredMethod("formatKey", String.class, String.class);
        formatMethod.setAccessible(true);

        String rawKey = "12/31 23:59:59 reverse reverseUser 255.255.255.255";
        String expected = "reverse-255.255.255.255";
        String actual = (String) formatMethod.invoke(null, rawKey, "reverse-ip");
        assertEquals("Formatted key for reverse type does not match expected value", expected, actual);
    }
}