package cs321.btree;

public class BTree implements BTreeInterface
{
    private int t;
    private Node root;

   

    /**
     * Inner BTreeNode class
     */
    private class Node {
        int n;
        TreeObject[] keys;
        Node[] children;
        boolean leaf;

        Node(boolean leaf) {
            this.leaf = leaf;
            this.keys = new TreeObject[2*t - 1]; //Max keys is 2t - 1
            this.children = new Node[2*t]; //Max children is 2t
            this.n = 0;
        }

        void move() {
            int i;
            for (i = 0; i < n; i++) {
                if (!leaf) {
                    children[i].move();
                }
            }
            if (!leaf) {
                children[i].move();
            }
        }
    }

    private Node allocateNode(boolean leaf) {
        return new Node(leaf);
    }
    
    /**
     * Inserts a new key into the B-tree.
     * @param k key to be inserted.
     */
    public void insert(TreeObject k) throws IOException{
        if(root.n == (2*t - 1)){
            splitRoot();
            int i = 0;
            if(root.keys[0].compareTo(k) < 0)
            i++;
            insertNonFull(root.children[i], k);
        } else {
            insertNonFull(root, k);
        }
    }

    public void splitRoot() throws IOException{
        
        Node s = allocateNode();

        s.leaf = false;

        s.children[0] = root;

        root = s;

        splitChild(s, 0);
    }

    public void splitChild(Node x, int i) throws IOException{
        Node y = x.children[i];

        Node z = allocateNode(y.leaf);
        z.n = t-1;

        for(int j = 0; j < t - 2; j++){
            z.keys[j] = y.keys[j+t];
        }

        if(!y.leaf){
            for(int j = 0; j < t; j++){
                z.children[j] = y.children[j+t];
            }
        }

        y.n = t-1;

        for(int j = x.n - 1; j>=1; j--){
            x.keys[j+1] = x.keys[j];
        }

        x.keys[i] = y.keys[t-1];

        x.n = x.n + 1;
    }

    public void insertNonFull(Node x, TreeObject k) throws IOException{
        int i = x.n - 1;

        if(x.leaf) {

            while(i >= 0 && k.compareTo(x.keys[i]) < 0){
                x.keys[i+1] = x.keys[i];
                i--;
            }

            x.keys[i+1] = k;
            x.n++;

            diskWrite(x);
        } else {
            while(i >= 0 && k.compareTo(x.keys[i] < 0)){
                i--;
            }
            i++;

            diskRead(x.children[i]);

            if(x.children[i].n == 2*t -1) {
                splitChild(x,i);

                if(k.compareTo(x.keys[i]) > 0){
                    i++;
                }

                diskRead(x.children[i]);
                insertNonFull(x.children[i], k);
            }
        } 
    }


}
