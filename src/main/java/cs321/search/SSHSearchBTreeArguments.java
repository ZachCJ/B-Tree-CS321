package cs321.search;

import cs321.common.ParseArgumentException;

public class SSHSearchBTreeArguments
{
    
    private final boolean useCache;
    private final int degree;
    private final String BTreeFileName;
    private final String queryFileName;
    private final int topFrequency;
    private final int cacheSize;
    private final int debugLevel;

    final static private String numberPattern = "\\d+";
    final static private String wordPattern = "=\\p{ASCII}+";

    /**
     * Builds a new SSHCreateBTreeArguments with the specified
     * command-line arguments and tests their validity.
     *
     * @param useCache boolean for using cache or not
     * @param degree degree for BTree
     * @param SSHFileName name of the SSH log file
     * @param queryFileName type of tree
     * @param cacheSize size of cache if using
     * @param debugLevel level of debugging
     * @param outputToDatabase boolean indicating whether to output to the database
     */
    public SSHSearchBTreeArguments(boolean useCache, int degree, String SSHFileName, String queryFileName,int topFrequency, int cacheSize, int debugLevel) {
        this.useCache = useCache;
        this.degree = degree;
        this.BTreeFileName = SSHFileName;
        this.queryFileName = queryFileName;
        this.topFrequency = topFrequency;
        this.cacheSize = cacheSize;
        this.debugLevel = debugLevel;
    }

    public boolean isUseCache() {
        return useCache;
    }

    public int getDegree() {
        return degree;
    }

    public String getBtreeFileName() {
        return BTreeFileName;
    }

    public String getQueryFileName() {
        return queryFileName;
    }

    public int getCacheSize() {
        return cacheSize;
    }

    public int getDebugLevel() {
        return debugLevel;
    }

    public int getTopFrequency() {
        return topFrequency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SSHSearchBTreeArguments that = (SSHSearchBTreeArguments) o;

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
        if (!BTreeFileName.equals(that.BTreeFileName)) {
            return false;
        }
        if (!queryFileName.equals(that.queryFileName)) {
            return false;
        }
        if(topFrequency != that.topFrequency) {
            return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = (useCache ? 1 : 0);
        result = 31 * result + degree;
        result = 31 * result + BTreeFileName.hashCode();
        result = 31 * result + queryFileName.hashCode();
        result = 31 * result + topFrequency;
        result = 31 * result + cacheSize;
        result = 31 * result + debugLevel;
        return result;
    }

    @Override
    public String toString() {
        return "SSHSearchBTreeArguments{" +
                "useCache=" + useCache +
                ", degree=" + degree +
                ", BTreeFileName='" + BTreeFileName + '\'' +
                ", queryFileName='" + queryFileName + '\'' +
                ", topFrequency='" + topFrequency + '\'' +
                ", cacheSize=" + cacheSize +
                ", debugLevel=" + debugLevel +
                '}';
    }

    /**
     * Parses command-line arguments into an instance of SSHCreateBTreeArguments.
     *
     * @param args The command-line arguments
     * @return An instance of SSHCreateBTreeArguments with the parsed values
     * @throws ParseArgumentException If argument parsing fails
     */
    public static SSHSearchBTreeArguments parseArguments(String[] args) throws ParseArgumentException {
        boolean useCache = false;
        int degree = 2;
        String BTreeFileName = null;
        String queryFileName = null;
        int topFrequency = 0;
        int cacheSize = 0;
        int debugLevel = 0;

        if (args.length == 0) {
            throw new ParseArgumentException("No arguments provided.");
        }

        int i = 0;
        String arg = args[i];
        if (arg.equals("--cache=1")) {
            useCache = true;
            i++;
            arg = args[i];
        } else if (arg.equals("--cache=0")) {
            useCache = false;
            i++;
            arg = args[i];
        } else {
            throw new ParseArgumentException("cache usage not specified");
        }
        if (arg.contains("--degree=")) {
            try {
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(numberPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg); 
                matcher.find();
                degree = Integer.parseInt(matcher.group());
                if(degree == 0) { //Default case
                    degree = calculateOptimumDegree();
                }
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
        if (arg.contains("--btree-file=")) { 
            try {
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(wordPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg); 
                matcher.find();
                BTreeFileName = matcher.group();
                BTreeFileName = BTreeFileName.substring(1, BTreeFileName.length()); //Trunicate "="
                i++;
                arg = args[i];
            } catch (Exception e) {
                throw new ParseArgumentException("Could not identify btree-file" + e.getMessage());
            }
        } else {
            throw new ParseArgumentException("btreefile not specified");
        }
        if (arg.contains("--query-file=")) {
            try {
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(wordPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg); 
                matcher.find();
                queryFileName = matcher.group();
                queryFileName = queryFileName.substring(1, queryFileName.length());
                i++;
                if(i != args.length){
                    arg = args[i];
                }
            } catch (Exception e) {
                throw new ParseArgumentException("Could not identify query file");
            }                
        } else {
            throw new ParseArgumentException("query file not specified");
        } 
        if(arg.contains("--top-frequency=")  && i != args.length) {
            try {
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(numberPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg); 
                matcher.find();
                topFrequency = Integer.parseInt(matcher.group());
                if (topFrequency != 10 && topFrequency != 25 && topFrequency != 50) {
                   throw new ParseArgumentException("Invalid top Frequency");
                }
            } catch (NumberFormatException e) {
                throw new ParseArgumentException("Invalid top frequency");
            }
            i++;
            if(i != args.length){
                arg = args[i];
            }
        } else {
            topFrequency = 0;
        }
        if (arg.contains("--cache-size=") && i != args.length) {
            try {   
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(numberPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg); 
                matcher.find();
                cacheSize = Integer.parseInt(matcher.group());
                if (cacheSize < 100 || cacheSize > 10000) {
                    throw new ParseArgumentException("Cache size must be between 100 and 10000(inclusive).");
                }
            } catch (NumberFormatException e) {
                throw new ParseArgumentException("Invalid cache size value.");
            }
            i++;
            if(i != args.length){
                arg = args[i];
            }
        } else if (useCache) {
            throw new ParseArgumentException("Cache size value not provided.");
        }
        if(arg.contains("--debug=") && i != args.length) {
            try {   
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(numberPattern);
                java.util.regex.Matcher matcher = pattern.matcher(arg);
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
        return new SSHSearchBTreeArguments(useCache, degree, BTreeFileName, queryFileName, topFrequency, cacheSize, debugLevel);
    }

    private static int calculateOptimumDegree() {
        int diskBlockSize = 4096;
        int nodeSize = 128;
        return diskBlockSize / nodeSize;
    }
}
