package cs321.search;

import cs321.btree.BTree;
import cs321.btree.BTreeException;
import cs321.btree.TreeObject;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * The driver class for searching a BTree stored on disk.
 */
public class SSHSearchBTree {
	public static void main(String[] args) {
		if (args.length < 3) {
			System.err.println("Usage: SSHSearchBTree -d <btree_file> -k <key> [-o <output_file>]");
			System.exit(1);
		}

		String btreeFile = null;
		String key = null;
		String outputFile = null;

		// Parse command-line arguments
		for (int i = 0; i < args.length; i++) {
			switch (args[i]) {
				case "-d":
					if (i + 1 < args.length) {
						btreeFile = args[++i];
					} else {
						System.err.println("Error: Missing value for -d");
						System.exit(1);
					}
					break;
				case "-k":
					if (i + 1 < args.length) {
						key = args[++i];
					} else {
						System.err.println("Error: Missing value for -k");
						System.exit(1);
					}
					break;
				case "-o":
					if (i + 1 < args.length) {
						outputFile = args[++i];
					} else {
						System.err.println("Error: Missing value for -o");
						System.exit(1);
					}
					break;
				default:
					System.err.println("Unknown argument: " + args[i]);
					System.exit(1);
			}
		}

		if (btreeFile == null || key == null) {
			System.err.println("Error: Missing required arguments.");
			System.exit(1);
		}

		try {
			// Open the BTree from the file
			BTree bTree = new BTree(btreeFile);

			// Search the BTree for the key
			TreeObject result = bTree.search(key);

			// Output the result
			if (outputFile != null) {
				try (PrintWriter out = new PrintWriter(outputFile)) {
					writeSearchResult(out, key, result);
				}
			} else {
				writeSearchResult(new PrintWriter(System.out, true), key, result);
			}
		} catch (IOException e) {
			System.err.println("Error accessing BTree file: " + e.getMessage());
		} catch (BTreeException e) {
            throw new RuntimeException(e);
        }
    }

	/**
	 * Writes the search result to the specified PrintWriter.
	 *
	 * @param out    The PrintWriter to output the result.
	 * @param key    The key searched for.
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
}