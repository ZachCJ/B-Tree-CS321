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

        assertEquals(true, node.isTreeObjectsEmpty());

        assertEquals(0, node.getNumberOfTreeObjects());

        assertArrayEquals(new Object[]{null, null, null, null}, node.getChildren());

        assertArrayEquals(new Object[]{null, null, null}, node.getTreeObjects());

    }

    @Test
    public void nodeConstructor2ParamKeysTest() throws BTreeException{
        TreeObject object = new TreeObject("123");
        TreeObject[] objectArray = new TreeObject[]{object, object, null};
        TreeObject[] objectArrayWithoutNull = new TreeObject[]{object, object};

        BTreeNode node = new BTreeNode(2, objectArrayWithoutNull);

        assertEquals(2, node.getDegree());

        assertEquals(true, node.isLeaf());

        assertEquals(false, node.isTreeObjectsEmpty());

        assertEquals(2, node.getNumberOfTreeObjects());

        assertArrayEquals(new Object[]{null, null, null, null}, node.getChildren());

        assertArrayEquals(objectArray, node.getTreeObjects());
    
    }

    @Test
    public void nodeConstructor2ParamChildrenTest() throws BTreeException{
        BTreeNode arrayNode = new BTreeNode(2);
        BTreeNode[] objectArray = new BTreeNode[]{arrayNode, arrayNode, arrayNode, null};

        BTreeNode node = new BTreeNode(2, objectArray);

        assertEquals(2, node.getDegree());

        assertEquals(false, node.isLeaf());

        assertEquals(true, node.isTreeObjectsEmpty());

        assertEquals(0, node.getNumberOfTreeObjects());

        assertArrayEquals(objectArray, node.getChildren());

        assertArrayEquals(new Object[]{null, null, null}, node.getTreeObjects());
    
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

        assertEquals(false, node.isTreeObjectsEmpty());

        assertEquals(2, node.getNumberOfTreeObjects());

        assertArrayEquals(childrenArray, node.getChildren());

        assertArrayEquals(keysArray, node.getTreeObjects());
    
    }

    @Test
    public void getKeyTest() throws IllegalArgumentException, BTreeException{
        TreeObject object = new TreeObject("123");
        TreeObject[] keysArray = new TreeObject[]{object, object, null};

        BTreeNode node = new BTreeNode(2, keysArray);

        assertEquals(keysArray[0], node.getTreeObject(0));

        assertEquals(keysArray[1], node.getTreeObject(1));

        assertEquals(keysArray[2], node.getTreeObject(2));

        try {
            node.getTreeObject(3);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 3.", e.getMessage());
        }

        try {
            node.getTreeObject(-1);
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

        node.setTreeObjects(keysArray);

        assertArrayEquals(keysArray, node.getTreeObjects());

        assertEquals(2, node.getNumberOfTreeObjects());

        assertEquals(false, node.isTreeObjectsEmpty());
    } 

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
    public void setKeyTest() throws IllegalArgumentException, BTreeException{
        TreeObject object = new TreeObject("123");
        TreeObject[] keysArray = new TreeObject[]{object, object, null};
        BTreeNode node = new BTreeNode(2, keysArray);
        TreeObject newObject = new TreeObject("1234");

        node.setTreeObject(0, newObject);

        assertEquals(newObject, node.getTreeObject(0));

        try {
            node.setTreeObject(-1, newObject);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 3.", e.getMessage());
        }

        try {
            node.setTreeObject(3, newObject);
        } catch (IllegalArgumentException e) {
            assertEquals("Improper index: \n\tindex must be greater than -1 and less than 3.", e.getMessage());
        }

        node.setTreeObject(0, null);

        assertEquals(null, node.getTreeObject(0));
        
        assertEquals(1, node.getNumberOfTreeObjects());
    }



}
