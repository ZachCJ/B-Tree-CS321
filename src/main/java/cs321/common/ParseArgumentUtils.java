package cs321.common;

/**
 * Utility class for parsing command-line arguments.
 */
public class ParseArgumentUtils {
    private final String[] args;

    public ParseArgumentUtils(String[] args) {
        this.args = args;
    }

    /**
     * Verifies if lowRangeInclusive <= argument <= highRangeInclusive
     */
    public static void verifyRanges(int argument, int lowRangeInclusive, int highRangeInclusive) throws ParseArgumentException {
        if (argument < lowRangeInclusive || argument > highRangeInclusive) {
            throw new ParseArgumentException("Argument out of range: " + argument +
                    " (Expected: " + lowRangeInclusive + " to " + highRangeInclusive + ")");
        }
    }

    /**
     * Converts a string argument to an integer.
     */
    public static int convertStringToInt(String argument) throws ParseArgumentException {
        try {
            return Integer.parseInt(argument);
        } catch (NumberFormatException e) {
            throw new ParseArgumentException("Invalid integer: " + argument);
        }
    }

    /**
     * Retrieves the value associated with a specified flag (e.g., "-d" or "-k").
     * @param flag The command-line flag to search for
     * @return The value following the flag, or null if not found
     */
    public String getValue(String flag) {
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals(flag) && i + 1 < args.length) {
                return args[i + 1];
            }
        }
        return null; // Flag not found or has no following value
    }
}