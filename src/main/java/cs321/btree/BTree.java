package cs321.btree;

public class BTree implements BTreeInterface
{

    private int degree;
    private BTreeNode bTreeRoot; // TODO: Create a BTreeNode class to simplify the implementation of the BTree
    private int size;
    private int height;

    final private int MINIMAL_DEGREE = 2;

    //////////////////////////////
    //      Constructors        //
    //////////////////////////////

    /**
     * Initializes a Btree using default values
     *      degree - MINIMAL_DEGREE will be the default
     *      bTreeRoot - has a default of null
     *      size = 0, as the tree is empty
     *      height = -1, as the tree is empty
     * 
     * The BTree created will be empty.
     */
    public BTree() 
    {
        degree = MINIMAL_DEGREE;
        bTreeRoot = null;
        size = 0;
        height = -1;
    }

    /**
     * Initializes an empty BTree with a set degree
     * 
     * @param degree the degree or t of a BTree that determines how many keys can be stored 
     * @throws IllegalArgumentException - is thrown in the case that degree given is not valid
     */
    public BTree(int degree) throws IllegalArgumentException
    {   
        this();
        if(degree >= MINIMAL_DEGREE) 
        {
            this.degree = degree;
        } 
        else
        {
            throw new IllegalArgumentException("degree is less than 2"); 
        }
    }

    /**
     * Initializes and creates a BTree with a given degree and dataset
     * 
     * @param degree - the degree or t of a BTree that determines how many keys can be stored
     * @param data - An array of TreeObjects to be store in the BTree
     * @throws IllegalArguementException - is thrown in the case that degree given is not valid
     * @throws NullPointerException - is thrown in the case that data is null
     */
    public BTree(int degree, TreeObject[] data) throws IllegalArgumentException, NullPointerException
    {
        this(degree);
        if( data != null) 
        {
            buildTree(data); //TODO: Create a method that builds the BTree off a TreeObject array.
        } 
        else 
        {
            throw new NullPointerException("data cannot be \"null\" ");
        }
    }



}
