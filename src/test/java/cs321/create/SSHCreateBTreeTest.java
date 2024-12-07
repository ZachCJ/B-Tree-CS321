package cs321.create;

import cs321.common.ParseArgumentException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class SSHCreateBTreeTest {

    @Test
    public void parseCorrectArgumentsWithDatabaseTest() {
        String[] args = new String[]{
                "--cache=<1>", "--degree=<20>",
                "--sshFile=<fileNameGbk.gbk>",
                "--type=<accepted-ip>", "--cache-size=<100>",
                "--database=<yes>", "--debug=<1>"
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
                "--cache=<0>", "--degree=<2>",
                "--sshFile=<fileNameGbk.gbk>",
                "--type=<accepted-ip>",
                "--database=<no>"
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
                "--cache=<1>", "--degree=<20>",
                "--sshFile=<fileNameGbk.gbk>",
                "--type=<accepted-ip>",
                "--database=<no>", "--debug=<1>"
        };

        try {
            SSHCreateBTreeArguments.parseArguments(args);
            fail("Expected ParseArgumentException due to unknown option.");
        } catch (ParseArgumentException e) {
            assertEquals("Cache size value not provided", e.getMessage());
        }
    }
}
