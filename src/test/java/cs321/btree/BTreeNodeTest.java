package cs321.btree;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class BTreeNodeTest {

    @Test
    public void nodeConstructor1ParamTest() {
        BTreeNode node = new BTreeNode(2);

        assertEquals(2, node.getDegree());

        assertEquals(true, node.isLeaf());

        assertEquals(true, node.isKeysEmpty());

        assertEquals(0, node.getNumberOfKeys());

        assertArrayEquals(new Object[]{null, null, null, null}, node.getChildren());

        assertArrayEquals(new Object[]{null, null, null}, node.getKeys());

    }

    @Test
    public void nodeConstructor2ParamKeysTest() throws BTreeException{
        TreeObject object = new TreeObject("123");
        TreeObject[] objectArray = new TreeObject[]{object, object, null};
        TreeObject[] objectArrayWithoutNull = new TreeObject[]{object, object};

        BTreeNode node = new BTreeNode(2, objectArrayWithoutNull);

        assertEquals(2, node.getDegree());

        assertEquals(true, node.isLeaf());

        assertEquals(false, node.isKeysEmpty());

        assertEquals(2, node.getNumberOfKeys());

        assertArrayEquals(new Object[]{null, null, null, null}, node.getChildren());

        assertArrayEquals(objectArray, node.getKeys());
    
    }

    @Test
    public void nodeConstructor2ParamChildrenTest() throws BTreeException{
        BTreeNode arrayNode = new BTreeNode(2);
        BTreeNode[] objectArray = new BTreeNode[]{arrayNode, arrayNode, arrayNode, null};

        BTreeNode node = new BTreeNode(2, objectArray);

        assertEquals(2, node.getDegree());

        assertEquals(false, node.isLeaf());

        assertEquals(true, node.isKeysEmpty());

        assertEquals(0, node.getNumberOfKeys());

        assertArrayEquals(objectArray, node.getChildren());

        assertArrayEquals(new Object[]{null, null, null}, node.getKeys());
    
    }

    @Test
    public void nodeConstructor3ParamTest() throws BTreeException{
        BTreeNode arrayNode = new BTreeNode(2);
        BTreeNode[] childrenArray = new BTreeNode[]{arrayNode, arrayNode, arrayNode, null};

        TreeObject object = new TreeObject("123");
        TreeObject[] keysArray = new TreeObject[]{object, object, null};

        BTreeNode node = new BTreeNode(2, keysArray, childrenArray);

        assertEquals(2, node.getDegree());

        assertEquals(false, node.isLeaf());

        assertEquals(false, node.isKeysEmpty());

        assertEquals(2, node.getNumberOfKeys());

        assertArrayEquals(childrenArray, node.getChildren());

        assertArrayEquals(keysArray, node.getKeys());
    
    }

    @Test
    public void getKeyTest() throws IllegalArgumentException, BTreeException{
        TreeObject object = new TreeObject("123");
        TreeObject[] keysArray = new TreeObject[]{object, object, null};

        BTreeNode node = new BTreeNode(2, keysArray);

        assertEquals(keysArray[0], node.getKey(0));

        assertEquals(keysArray[1], node.getKey(1));

        assertEquals(keysArray[2], node.getKey(2));

        try {
            node.getKey(3);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 3.", e.getMessage());
        }

        try {
            node.getKey(-1);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 3.", e.getMessage());
        }
    }

    @Test
    public void getChildTest() throws IllegalArgumentException, BTreeException{
        BTreeNode arrayNode = new BTreeNode(2);
        BTreeNode[] childrenArray = new BTreeNode[]{arrayNode, arrayNode, arrayNode, null};

        BTreeNode node = new BTreeNode(2, childrenArray);

        assertEquals(childrenArray[0], node.getChild(0));

        assertEquals(childrenArray[1], node.getChild(1));

        assertEquals(childrenArray[2], node.getChild(2));

        assertEquals(childrenArray[3], node.getChild(3));

        try {
            node.getChild(4);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 4.", e.getMessage());
        }

        try {
            node.getChild(-1);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 4.", e.getMessage());
        }
    }

    @Test
    public void setKeysTest() throws BTreeException{
        TreeObject object = new TreeObject("123");
        TreeObject[] keysArray = new TreeObject[]{object, object, null};
        BTreeNode node = new BTreeNode(2);

        node.setKeys(keysArray);

        assertArrayEquals(keysArray, node.getKeys());

        assertEquals(2, node.getNumberOfKeys());

        assertEquals(false, node.isKeysEmpty());
    }

    @Test
    public void setChildrenTest() throws BTreeException{
        BTreeNode arrayNode = new BTreeNode(2);
        BTreeNode[] childrenArray = new BTreeNode[]{arrayNode, arrayNode, arrayNode, null};
        BTreeNode node = new BTreeNode(2);

        node.setChildren(childrenArray);

        assertArrayEquals(childrenArray, node.getChildren());
    }

    @Test
    public void setChild() throws IllegalArgumentException, BTreeException{
        BTreeNode arrayNode = new BTreeNode(2);
        BTreeNode[] childrenArray = new BTreeNode[]{arrayNode, arrayNode, arrayNode, null};
        BTreeNode node = new BTreeNode(2, childrenArray);

        node.setChild(0, node);

        assertEquals(node, node.getChild(0));

        try {
            node.setChild(-1, node);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 4.", e.getMessage());
        }

        try {
            node.setChild(4, node);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 4.", e.getMessage());
        }
    }

    @Test
    public void setKey() throws IllegalArgumentException, BTreeException{
        TreeObject object = new TreeObject("123");
        TreeObject[] keysArray = new TreeObject[]{object, object, null};
        BTreeNode node = new BTreeNode(2, keysArray);
        TreeObject newObject = new TreeObject("1234");

        node.setKey(0, newObject);

        assertEquals(newObject, node.getKey(0));

        try {
            node.setKey(-1, newObject);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 3.", e.getMessage());
        }

        try {
            node.setKey(3, newObject);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 3.", e.getMessage());
        }

        node.setKey(0, null);

        assertEquals(null, node.getKey(0));
        
        assertEquals(1, node.getNumberOfKeys());
    }



}
