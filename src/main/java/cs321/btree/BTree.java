package cs321.btree;

public class BTree implements BTreeInterface
{

    private int degree;
    private BTreeNode bTreeRoot; // ideally we would have a seperate class for the individual nodes. 

    //////////////////////////
    //      Defaults        //
    //////////////////////////

    final private int DEFAULT_DEGREE = 2;
    final private BTreeNode DEFAULT_ROOT = null;

    /**
     * Constructor - Initializes a Btree using the 
     *      defaults provided under the Defaults section.
     */
    public BTree() {
        degree = DEFAULT_DEGREE;
        bTreeRoot = DEFAULT_ROOT;
    }



}
