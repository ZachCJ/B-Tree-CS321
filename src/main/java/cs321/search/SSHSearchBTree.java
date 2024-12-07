package cs321.search;

import cs321.btree.BTree;
import cs321.btree.BTreeException;
import cs321.btree.TreeObject;
import cs321.common.SSHParseKeys;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * The driver class for searching a BTree stored on disk.
 */
public class SSHSearchBTree {

	private static BTree SSHBTree;
	private static ArrayList<TreeObject> queries;
	public static void main(String[] args) {
		SSHSearchBTreeArguments processedArgs;
		try {
			processedArgs = SSHSearchBTreeArguments.parseArguments(args);
		} catch (Exception e) {
			return;
		}
		Boolean useCache = processedArgs.isUseCache();
		int degree = processedArgs.getDegree();
		String bTreeFile = processedArgs.getBtreeFileName();
		File queryFile = new File(processedArgs.getQueryFileName());
		int topFrequency = processedArgs.getTopFrequency();
		int cacheSize = processedArgs.getCacheSize();
		int debugLevel = processedArgs.getDebugLevel();
		try {
			// Open the BTree from the file
			if(useCache) {
				SSHBTree = new BTree(degree, bTreeFile, cacheSize);
			} else {
				SSHBTree = new BTree(degree, bTreeFile);
			}

			queries = new ArrayList<TreeObject>(topFrequency);

			// Use queryFile to search BTree
			Scanner scan = new Scanner(queryFile);
			String line = scan.nextLine();
			SSHParseKeys.setTreeType(SSHParseKeys.getKeyTypeFromLine(line));
			TreeObject foundObject = SSHBTree.search(SSHParseKeys.parseSSHLogLine(line));
			queries.add(foundObject);
			while(scan.hasNextLine()) {
				line = scan.nextLine();
				SSHParseKeys.setTreeType(SSHParseKeys.getKeyTypeFromLine(line));
				foundObject = SSHBTree.search(SSHParseKeys.parseSSHLogLine(line));
				int index = findqueryIndex(foundObject);
				if(topFrequency != 0 && index < topFrequency - 1) {
					queries.add(index, foundObject);
				} else {
					queries.add(foundObject);
				}
			}
			// Output the result
			if(topFrequency != 0){
				for(int i = 0; i < topFrequency; i++) {
					System.out.println(queries.get(i).toString());
				}
			} else {
				for(int i = 0; i < queries.size(); i++) {
					System.out.println(queries.get(i).toString());
				}
			}
		} catch (IOException e) {
			System.err.println("Error accessing BTree file: " + e.getMessage());
		}
    }

	/**
	 * Writes the search result to the specified PrintWriter.
	 *
	 * @param out The PrintWriter to output the result.
	 * @param key The key searched for.
	 * @param result The search result.
	 */
	private static void writeSearchResult(PrintWriter out, String key, TreeObject result) {
		if (result != null) {
			out.println("Key found: " + result.getKey());
			out.println("Frequency: " + result.getCount());
		} else {
			out.println("Key not found: " + key);
		}
	}

	private static int findqueryIndex(TreeObject object) {
		for(int i = 0; i < queries.size(); i++) {
			if(queries.get(i).compareTo(object) > 0 && object.getCount() == queries.get(i).getCount()) {
				return i;
			}
			if(object.getCount() > queries.get(i).getCount()) {
				return i;
			}
		}
		return queries.size();
	}

	/**
     * Prints usage message and exits.
     * <p>
     * @param errorMessage The error message for proper usage
     */
    private static void printUsageAndExit(String errorMessage) {
        System.err.println("Error: " + errorMessage);
        System.err.println("Usage: java -jar build/libs/SSHCreateBTree --cache=<0/1> --degree=<btree-degree>");
        System.err.println("\t--sshFile=<ssh-File> --type=<tree-type> [--cache-size=<n>]");
        System.err.println("\t--database=<yes/no> [--debug=<0|1>]");
        System.err.println("If cache is set to 1, cache-size needs to be set to a value between 100-10000(inclusive)");
        System.err.println("Available tree-types: accepted-ip, accepted-time, invalid-ip, invalid-time, failed-ip,");
        System.err.println("\tfailed-time, reverseaddress-ip, reverseaddress-time, user-ip");
        System.err.println("Debug level 0 - Diagnostic, help, and status messages are printed to standard error stream.");
        System.err.println("Debug level 2 - Writes dump files");
        System.exit(1);
    }
}