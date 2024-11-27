package cs321.create;

import cs321.common.ParseArgumentException;

/**
 * SSHCreateBTreeArguments parses command line arguments for SSHCreateBTree.
 */
public class SSHCreateBTreeArguments {

    private final boolean useCache;
    private final int degree;
    private final String SSHFileName;
    private final String treeType;
    private final int cacheSize;
    private final int debugLevel;
    private final boolean outputToDatabase; // New field

    /**
     * Builds a new SSHCreateBTreeArguments with the specified
     * command-line arguments and tests their validity.
     *
     * @param useCache boolean for using cache or not
     * @param degree degree for BTree
     * @param SSHFileName name of the SSH log file
     * @param treeType type of tree
     * @param cacheSize size of cache if using
     * @param debugLevel level of debugging
     * @param outputToDatabase boolean indicating whether to output to the database
     */
    public SSHCreateBTreeArguments(boolean useCache, int degree, String SSHFileName, String treeType, int cacheSize, int debugLevel, boolean outputToDatabase) {
        this.useCache = useCache;
        this.degree = degree;
        this.SSHFileName = SSHFileName;
        this.treeType = treeType;
        this.cacheSize = cacheSize;
        this.debugLevel = debugLevel;
        this.outputToDatabase = outputToDatabase;
    }

    public boolean isUseCache() {
        return useCache;
    }

    public int getDegree() {
        return degree;
    }

    public String getSSHFileName() {
        return SSHFileName;
    }

    public String getTreeType() {
        return treeType;
    }

    public int getCacheSize() {
        return cacheSize;
    }

    public int getDebugLevel() {
        return debugLevel;
    }

    public boolean isOutputToDatabase() {
        return outputToDatabase;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SSHCreateBTreeArguments that = (SSHCreateBTreeArguments) o;

        if (useCache != that.useCache) {
            return false;
        }
        if (degree != that.degree) {
            return false;
        }
        if (cacheSize != that.cacheSize) {
            return false;
        }
        if (debugLevel != that.debugLevel) {
            return false;
        }
        if (outputToDatabase != that.outputToDatabase) {
            return false;
        }
        if (!SSHFileName.equals(that.SSHFileName)) {
            return false;
        }
        return treeType.equals(that.treeType);
    }

    @Override
    public int hashCode() {
        int result = (useCache ? 1 : 0);
        result = 31 * result + degree;
        result = 31 * result + SSHFileName.hashCode();
        result = 31 * result + treeType.hashCode();
        result = 31 * result + cacheSize;
        result = 31 * result + debugLevel;
        result = 31 * result + (outputToDatabase ? 1 : 0);
        return result;
    }

    @Override
    public String toString() {
        return "SSHCreateBTreeArguments{" +
                "useCache=" + useCache +
                ", degree=" + degree +
                ", SSHFileName='" + SSHFileName + '\'' +
                ", treeType='" + treeType + '\'' +
                ", cacheSize=" + cacheSize +
                ", debugLevel=" + debugLevel +
                ", outputToDatabase=" + outputToDatabase +
                '}';
    }

    /**
     * Parses command-line arguments into an instance of SSHCreateBTreeArguments.
     *
     * @param args The command-line arguments
     * @return An instance of SSHCreateBTreeArguments with the parsed values
     * @throws ParseArgumentException If argument parsing fails
     */
    public static SSHCreateBTreeArguments parseArguments(String[] args) throws ParseArgumentException {
        boolean useCache = false;
        int degree = 2;
        String SSHFileName = null;
        String treeType = "BTree";
        int cacheSize = 0;
        int debugLevel = 0;
        boolean outputToDatabase = false;

        if (args.length == 0) {
            throw new ParseArgumentException("No arguments provided.");
        }

        int i = 0;
        while (i < args.length) {
            String arg = args[i];
            if (arg.equals("-c")) {
                useCache = true;
                i++;
            } else if (arg.equals("-d")) {
                i++;
                if (i < args.length) {
                    try {
                        degree = Integer.parseInt(args[i]);
                        if (degree < 2) {
                            throw new ParseArgumentException("Degree must be at least 2.");
                        }
                    } catch (NumberFormatException e) {
                        throw new ParseArgumentException("Invalid degree value.");
                    }
                    i++;
                } else {
                    throw new ParseArgumentException("Degree value not provided.");
                }
            } else if (arg.equals("-t")) {
                i++;
                if (i < args.length) {
                    treeType = args[i];
                    i++;
                } else {
                    throw new ParseArgumentException("Tree type not provided.");
                }
            } else if (arg.equals("-cs")) {
                i++;
                if (i < args.length) {
                    try {
                        cacheSize = Integer.parseInt(args[i]);
                        if (cacheSize < 0) {
                            throw new ParseArgumentException("Cache size must be non-negative.");
                        }
                    } catch (NumberFormatException e) {
                        throw new ParseArgumentException("Invalid cache size value.");
                    }
                    i++;
                } else {
                    throw new ParseArgumentException("Cache size value not provided.");
                }
            } else if (arg.equals("-debug")) {
                i++;
                if (i < args.length) {
                    try {
                        debugLevel = Integer.parseInt(args[i]);
                        if (debugLevel < 0) {
                            throw new ParseArgumentException("Debug level must be non-negative.");
                        }
                    } catch (NumberFormatException e) {
                        throw new ParseArgumentException("Invalid debug level value.");
                    }
                    i++;
                } else {
                    throw new ParseArgumentException("Debug level value not provided.");
                }
            } else if (arg.equals("-db")) {
                outputToDatabase = true;
                i++;
            } else if (arg.startsWith("-")) {
                throw new ParseArgumentException("Unknown option: " + arg);
            } else {
                // Positional argument (SSH log file name)
                if (SSHFileName == null) {
                    SSHFileName = arg;
                    i++;
                } else {
                    throw new ParseArgumentException("Multiple SSH log files specified.");
                }
            }
        }

        if (SSHFileName == null) {
            throw new ParseArgumentException("SSH log file not specified.");
        }

        // Create and return the arguments object
        return new SSHCreateBTreeArguments(useCache, degree, SSHFileName, treeType, cacheSize, debugLevel, outputToDatabase);
    }
}
