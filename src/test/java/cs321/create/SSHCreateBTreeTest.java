package cs321.create;

import cs321.common.ParseArgumentException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class SSHCreateBTreeTest {

    @Test
    public void parseCorrectArgumentsWithDatabaseTest() {
        String[] args = new String[]{
                "-d", "20",
                "-c",
                "-cs", "100",
                "-t", "BTree",
                "-debug", "1",
                "-db",
                "fileNameGbk.gbk"
        };

        SSHCreateBTreeArguments expectedConfiguration = new SSHCreateBTreeArguments(
                true,
                20,
                "fileNameGbk.gbk",
                "BTree",
                100,
                1,
                true
        );

        try {
            SSHCreateBTreeArguments actualConfiguration = SSHCreateBTreeArguments.parseArguments(args);
            assertEquals(expectedConfiguration, actualConfiguration);
        } catch (ParseArgumentException e) {
            fail("ParseArgumentException was thrown: " + e.getMessage());
        }
    }

    @Test
    public void parseDefaultValuesTest() {
        String[] args = new String[]{
                "fileNameGbk.gbk"
        };

        SSHCreateBTreeArguments expectedConfiguration = new SSHCreateBTreeArguments(
                false,
                2,
                "fileNameGbk.gbk",
                "BTree",
                0,
                0,
                false
        );

        try {
            SSHCreateBTreeArguments actualConfiguration = SSHCreateBTreeArguments.parseArguments(args);
            assertEquals(expectedConfiguration, actualConfiguration);
        } catch (ParseArgumentException e) {
            fail("ParseArgumentException was thrown: " + e.getMessage());
        }
    }

    @Test
    public void parseUnknownOptionTest() {
        String[] args = new String[]{
                "-x", "20",
                "fileNameGbk.gbk"
        };

        try {
            SSHCreateBTreeArguments.parseArguments(args);
            fail("Expected ParseArgumentException due to unknown option.");
        } catch (ParseArgumentException e) {
            assertEquals("Unknown option: -x", e.getMessage());
        }
    }
}
