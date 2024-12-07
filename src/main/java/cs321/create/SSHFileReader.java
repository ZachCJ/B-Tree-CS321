package cs321.create;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for reading and parsing SSH log files.
 */
public class SSHFileReader {

    /**
     * Reads all lines from a file.
     *
     * @param filePath the path to the file.
     * @return a list of lines from the file.
     * @throws IOException if an I/O error occurs.
     */
    public static List<String> readLines(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    /**
     * Parses a single line from the SSH log file to extract the key.
     *
     * @param line the line to parse.
     * @return the parsed key, or null if the line is invalid.
     */
    public static String parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        return line.trim();
    }
}