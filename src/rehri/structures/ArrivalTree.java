package src.rehri.structures;

import java.util.ArrayList;
import java.util.List;

// an AVL tree of the arrivals in ONE zone [ordered by time] 
public class ArrivalTree {
    private ArrivalNode root;

    public void add(int minute, int vendorId, int confidence) {
        ArrivalNode newNode = new ArrivalNode(minute, vendorId, confidence);
        root = insert(root, newNode);
    }

    // using a normal bst insert, then balance on the way back up
    private ArrivalNode insert(ArrivalNode node, ArrivalNode newNode) {
        if (node == null) {
            return newNode;
        }
        if (newNode.minute < node.minute) {
            node.left = insert(node.left, newNode);
        } else {
            node.right = insert(node.right, newNode);
        }
        updateHeight(node);
        return balance(node);
    }

    private int height(ArrivalNode node) {
        if (node == null) {
            return 0;
        }
        return node.height;
    }

    private void updateHeight(ArrivalNode node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    // checking who has more weight
    private int balanceFactor(ArrivalNode node) {
        return height(node.left) - height(node.right);
    }

    private ArrivalNode balance(ArrivalNode node) {
        // if left is taller
        if (balanceFactor(node) > 1) {
            if (balanceFactor(node.left) < 0) {        // L-R
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        // if right side is heavier
        if (balanceFactor(node) < -1) {
            if (balanceFactor(node.right) > 0) {       // R-L
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;    // already balanced
    }

    private ArrivalNode rotateRight(ArrivalNode top) {
        ArrivalNode newTop = top.left;
        top.left = newTop.right;
        newTop.right = top;
        updateHeight(top);
        updateHeight(newTop);
        return newTop;
    }

    private ArrivalNode rotateLeft(ArrivalNode top) {
        ArrivalNode newTop = top.right;
        top.right = newTop.left;
        newTop.left = top;
        updateHeight(top);
        updateHeight(newTop);
        return newTop;
    }

    // all of the arrivals from start to end minutes with earliest first
    // finding vendors from a given start to end minutes and storing them in found
    public List<ArrivalNode> findBetween(int start, int end) {
        List<ArrivalNode> found = new ArrayList<>();
        search(root, start, end, found);
        return found;
    }

    // the order of these if statements is in-order traversal so we can have them sorted in ascending
    private void search(ArrivalNode node, int start, int end, List<ArrivalNode> found) {
        if (node == null) {
            return;
        }
        if (node.minute >= start) {
            search(node.left, start, end, found);      // look at earlier times
        }
        if (node.minute >= start && node.minute <= end) {
            found.add(node);                           // this one is in range
        }
        if (node.minute <= end) {
            search(node.right, start, end, found);     // look at later times
        }
    }
}
