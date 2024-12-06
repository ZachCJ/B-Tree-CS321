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

    final static private String numberPattern = "\\d+";
    final static private String wordPattern = "<\\p{ASCII}+>";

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
        String treeType = null;
        int cacheSize = 0;
        int debugLevel = 0;
        boolean outputToDatabase = false;

        if (args.length == 0) {
            throw new ParseArgumentException("No arguments provided.");
        }

        int i = 0;
        String arg = args[i];
        if (arg.contains("--cache=<1>")) {
            useCache = true;
            i++;
            arg = args[i];
        } else if (arg.contains("--cache=<0>")) {
            useCache = false;
            i++;
            arg = args[i];
        } else {
            throw new ParseArgumentException("cache usage not specified");
        }
        if (arg.contains("--degree=")) {
            try {
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(numberPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg); //pulls the number
                matcher.find();
                degree = Integer.parseInt(matcher.group());
                if (degree < 2) {
                   throw new ParseArgumentException("Degree must be at least 2.");
                }
            } catch (NumberFormatException e) {
                throw new ParseArgumentException("Invalid degree value.");
            }
            i++;
            arg = args[i];
        } else {
            throw new ParseArgumentException("degree not specified");
        } 
        if (arg.contains("--sshFile=")) { 
            try {
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(wordPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg); //pulls the number
                matcher.find();
                SSHFileName = matcher.group();
                SSHFileName = SSHFileName.substring(1, SSHFileName.length() - 1); //Trunicate "<>"
                i++;
                arg = args[i];
            } catch (Exception e) {
                throw e;
            }
        } else {
            throw new ParseArgumentException("sshFile not specified");
        }
        if (arg.contains("--type=")) {
            try {
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(wordPattern);
                java.util.regex.Matcher matcher = pattern.matcher(args[i]); //pulls the number
                matcher.find();
                treeType = matcher.group();
                treeType = treeType.substring(1, treeType.length() - 1); //Trunicate "<>"
                i++;
                arg = args[i];
            } catch (Exception e) {
                throw e;
            }                
        } else {
            throw new ParseArgumentException("type not specified");
        } 
        if (arg.contains("--cache-size=")) {
            try {   
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(numberPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg); //pulls the number
                matcher.find();
                cacheSize = Integer.parseInt(matcher.group());
                if (cacheSize < 100 || cacheSize > 10000) {
                    throw new ParseArgumentException("Cache size must be between 100 and 10000(inclusive).");
                }
            } catch (NumberFormatException e) {
                throw new ParseArgumentException("Invalid cache size value.");
            }
            i++;
            arg = args[i];
        } else if (useCache) {
            throw new ParseArgumentException("Cache size value not provided.");
        }
        if (arg.contains("--database=")) {
            if(arg.contains("yes")){
                outputToDatabase = true;
            } else if(arg.contains("no")) {
                outputToDatabase = false;
            } else {
                throw new ParseArgumentException("Unrecognized input for --database");
            }
            i++;
            if(i != args.length){
                arg = args[i];
            }
        } else {
            throw new ParseArgumentException("Database usage not specified");
        }
        if(arg.contains("--debug=") && i != args.length) {
            try {   
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(numberPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg); //pulls the number
                matcher.find();
                debugLevel = Integer.parseInt(matcher.group());
                if (debugLevel != 0 && debugLevel != 1) {
                    throw new ParseArgumentException("debug must be 1 or 0");
                }
            } catch (NumberFormatException e) {
                throw new ParseArgumentException("Invalid debug value.");
            }
        } else {
            debugLevel = 0;
        }

        // Create and return the arguments object
        return new SSHCreateBTreeArguments(useCache, degree, SSHFileName, treeType, cacheSize, debugLevel, outputToDatabase);
    }
}
