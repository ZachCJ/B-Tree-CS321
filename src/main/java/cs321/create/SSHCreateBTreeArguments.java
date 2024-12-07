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
    private final boolean outputToDatabase;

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

    public static SSHCreateBTreeArguments parseArguments(String[] args) throws ParseArgumentException {
        boolean useCache = false;
        int degree = 0; // Default degree is 0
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
            if (arg.equals("--cache=1")) {
                useCache = true;
                i++;
            } else if (arg.startsWith("--degree=")) {
                degree = Integer.parseInt(arg.split("=")[1]);
                i++;
            } else if (arg.startsWith("--sshFile=")) {
                SSHFileName = arg.split("=")[1];
                i++;
            } else if (arg.startsWith("--type=")) {
                treeType = arg.split("=")[1];
                i++;
            } else if (arg.startsWith("--cacheSize=")) {
                cacheSize = Integer.parseInt(arg.split("=")[1]);
                i++;
            } else if (arg.startsWith("--debug=")) {
                debugLevel = Integer.parseInt(arg.split("=")[1]);
                i++;
            } else if (arg.startsWith("--database=")) {
                outputToDatabase = arg.split("=")[1].equals("yes");
                i++;
            } else {
                throw new ParseArgumentException("Unknown argument: " + arg);
            }
        }

        if (SSHFileName == null || treeType == null) {
            throw new ParseArgumentException("Missing required arguments: --sshFile and --type must be specified.");
        }

        return new SSHCreateBTreeArguments(useCache, degree, SSHFileName, treeType, cacheSize, debugLevel, outputToDatabase);
    }
}
