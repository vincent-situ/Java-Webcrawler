package assignment;

import java.util.*;
import java.net.*;

public class TreeNode {
    String data;
    TreeNode left;
    TreeNode right;
    List<URL> urls;


    public TreeNode(String data) {
        this.data = data;
        this.left = null;
        this.right = null;
    }

    public String toString() {
        return toStringHelper(this, 0).trim();
    }

    /**
     * Helper method for toString( ). Recursively checks all children.
     *
     * @param currentNode the current node of the recursive call
     * @param tabCount the amount of tabs for this node
     *
     * @return the stringified version of this subtree of this BVHNode
     */
    private String toStringHelper(TreeNode currentNode, int tabCount) {
        if (currentNode == null)
            return "";

        // nodestring holds the info of the current node
        String nodeString = "";

        for (int i = 0;  i < tabCount; i++) {
            nodeString += "    ";
        }

        nodeString += currentNode.data;

        // Adds a line if has at least 1 child
        if (currentNode.left != null || currentNode.right != null)
            nodeString += "\n";

        // Preorder BVH traversal
        return nodeString
                + (currentNode.left != null ? toStringHelper(currentNode.left, tabCount + 1) : "")
                + (currentNode.right != null ? toStringHelper(currentNode.right, tabCount + 1) : "");
    }
}
