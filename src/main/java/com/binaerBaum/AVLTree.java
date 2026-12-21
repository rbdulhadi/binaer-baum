package com.binaerBaum;

/**
 * AVL Tree implementation with insertion, balancing, and visualization.
 *
 * <p>An AVL tree is a self-balancing binary search tree: for every node the heights of the left and
 * right subtree differ by at most 1 (the "balance factor" is in {-1, 0, 1}). Whenever an insertion
 * violates that invariant, the tree repairs itself with one of four rotation cases (LL, LR, RR, RL).
 * Keeping the tree balanced guarantees a height of O(log n) and therefore O(log n) search and
 * insert.
 *
 * <p>Every step (insertion, balance check, rotation) is printed to the console in German so the
 * algorithm can be followed by hand.
 */
public class AVLTree {
  /** The topmost node of the tree; {@code null} as long as the tree is empty. */
  private AVLNode treeRoot;

  /** Creates an empty tree (no root node yet). */
  public AVLTree() {
    this.treeRoot = null;
  }

  /**
   * Returns the root node of the tree.
   *
   * @return the root node, or {@code null} if the tree is empty
   */
  public AVLNode getRoot() {
    return treeRoot;
  }

  /**
   * Replaces the root node of the tree.
   *
   * @param newRoot the node that becomes the new root
   */
  public void setRoot(AVLNode newRoot) {
    this.treeRoot = newRoot;
  }

  /**
   * Inserts a value into the AVL tree.
   *
   * @param insertValue the value to insert
   * @return true if inserted, false if duplicate
   */
  public boolean insert(int insertValue) {
    // Special case: an empty tree simply gets the new value as its root, no balancing needed.
    if (treeRoot == null) {
      treeRoot = new AVLNode(insertValue);
      System.out.println("Einfügen: " + insertValue + " (Wurzel)");
      return true;
    }

    // Descend recursively and insert the value at the correct leaf position.
    boolean inserted = insertHelper(treeRoot, insertValue);

    // The recursion balances every node along the path except the root itself,
    // so the root is rebalanced here (a rotation may replace it with another node).
    if (inserted) {
      treeRoot = balanceNode(treeRoot);
    }
    return inserted;
  }

  /**
   * Recursively searches for the correct insertion position and inserts the value there, then
   * rebalances the subtrees on the way back up the recursion.
   *
   * @param currentNode the node currently being examined
   * @param insertValue the value to insert
   * @return true if the value was inserted, false if it already existed
   */
  private boolean insertHelper(AVLNode currentNode, int insertValue) {
    // Duplicates are not allowed in this tree: abort without changing anything.
    if (insertValue == currentNode.value) {
      System.out.println(
          "Einfügen: " + insertValue + " - Zahl bereits vorhanden, wird übersprungen");
      return false;
    }

    boolean insertionPerformed = false;

    // Binary search property: smaller values go to the left, larger ones to the right.
    if (insertValue < currentNode.value) {
      if (currentNode.left == null) {
        // Free slot found - this is the insertion position.
        currentNode.left = new AVLNode(insertValue);
        insertionPerformed = true;
        System.out.println("Einfügen: " + insertValue + " (links von " + currentNode.value + ")");
      } else {
        // Keep descending, then rebalance the child we just came back from.
        // A rotation can change the subtree's root, hence the reassignment.
        insertionPerformed = insertHelper(currentNode.left, insertValue);
        currentNode.left = balanceNode(currentNode.left);
      }
    } else {
      // Mirrored case for the right subtree.
      if (currentNode.right == null) {
        currentNode.right = new AVLNode(insertValue);
        insertionPerformed = true;
        System.out.println("Einfügen: " + insertValue + " (rechts von " + currentNode.value + ")");
      } else {
        insertionPerformed = insertHelper(currentNode.right, insertValue);
        currentNode.right = balanceNode(currentNode.right);
      }
    }

    // Only a real insertion can change the height of this node.
    if (insertionPerformed) {
      currentNode.updateHeight();
    }

    return insertionPerformed;
  }

  /**
   * Balances a node if necessary and returns the balanced node.
   *
   * @param unbalancedNode the node to balance
   * @return the balanced node (may be different from input)
   */
  private AVLNode balanceNode(AVLNode unbalancedNode) {
    // Nothing to balance for an empty subtree.
    if (unbalancedNode == null) {
      return null;
    }

    // The heights of the children may have changed, so recompute this node's height first;
    // the balance factor is derived from it.
    unbalancedNode.updateHeight();
    int balanceFactor = unbalancedNode.getBalanceFactor();

    // Print AVL check
    System.out.println(
        "AVL-Prüfung für Knoten " + unbalancedNode.value + ": Balance-Faktor = " + balanceFactor);

    // Left heavy
    // Balance factor > 1 means the left subtree is at least two levels taller than the right one.
    if (balanceFactor > 1) {
      // The balance of the left child decides which of the two left cases applies.
      int leftChildBalance = unbalancedNode.left.getBalanceFactor();
      if (leftChildBalance >= 0) {
        // Left-Left case: Right rotation
        // The new node landed in the outer (left) subtree - a single rotation is enough.
        System.out.println("  → Rechts-Rotation erforderlich (Links-Links-Fall)");
        return rotateRight(unbalancedNode);
      } else {
        // Left-Right case: Left-Right rotation
        // The new node landed in the inner subtree: first turn it into a Left-Left case
        // by rotating the left child to the left, then rotate this node to the right.
        System.out.println("  → Links-Rechts-Rotation erforderlich (Links-Rechts-Fall)");
        unbalancedNode.left = rotateLeft(unbalancedNode.left);
        return rotateRight(unbalancedNode);
      }
    }
    // Right heavy
    // Mirrored situation: the right subtree is at least two levels taller than the left one.
    else if (balanceFactor < -1) {
      int rightChildBalance = unbalancedNode.right.getBalanceFactor();
      if (rightChildBalance <= 0) {
        // Right-Right case: Left rotation
        System.out.println("  → Links-Rotation erforderlich (Rechts-Rechts-Fall)");
        return rotateLeft(unbalancedNode);
      } else {
        // Right-Left case: Right-Left rotation
        // Reduce the inner case to a Right-Right case first, then rotate left.
        System.out.println("  → Rechts-Links-Rotation erforderlich (Rechts-Links-Fall)");
        unbalancedNode.right = rotateRight(unbalancedNode.right);
        return rotateLeft(unbalancedNode);
      }
    } else {
      // Balance factor is -1, 0 or 1 - the AVL invariant already holds.
      System.out.println("  → Balance OK (keine Rotation erforderlich)");
    }

    // No rotation happened, so the node keeps its position as subtree root.
    return unbalancedNode;
  }

  /**
   * Performs a right rotation.
   *
   * <p>The left child moves up and becomes the new subtree root, the previous root becomes its right
   * child. The left child's former right subtree ("transferSubtree") holds values between the two
   * and is re-attached as the old root's left subtree, which preserves the search-tree order.
   *
   * <pre>
   *       P            L
   *      / \          / \
   *     L   c   =&gt;   a   P
   *    / \              / \
   *   a   b            b   c
   * </pre>
   *
   * @param parentNode the unbalanced subtree root to rotate
   * @return the new subtree root (the former left child)
   */
  private AVLNode rotateRight(AVLNode parentNode) {
    AVLNode leftChild = parentNode.left;
    // Subtree that changes its parent during the rotation (may be null).
    AVLNode transferSubtree = leftChild.right;

    // Re-link the references: the child moves above the parent.
    leftChild.right = parentNode;
    parentNode.left = transferSubtree;

    // The lower node must be updated first, since the upper one depends on its height.
    parentNode.updateHeight();
    leftChild.updateHeight();

    System.out.println("    Rotation durchgeführt: Rechts-Rotation um " + parentNode.value);
    return leftChild;
  }

  /**
   * Performs a left rotation.
   *
   * <p>Mirror image of {@link #rotateRight(AVLNode)}: the right child moves up, the previous root
   * becomes its left child, and the right child's former left subtree is re-attached as the old
   * root's right subtree.
   *
   * <pre>
   *     P                R
   *    / \              / \
   *   a   R     =&gt;     P   c
   *      / \          / \
   *     b   c        a   b
   * </pre>
   *
   * @param parentNode the unbalanced subtree root to rotate
   * @return the new subtree root (the former right child)
   */
  private AVLNode rotateLeft(AVLNode parentNode) {
    AVLNode rightChild = parentNode.right;
    // Subtree that changes its parent during the rotation (may be null).
    AVLNode transferSubtree = rightChild.left;

    // Re-link the references: the child moves above the parent.
    rightChild.left = parentNode;
    parentNode.right = transferSubtree;

    // Update from the bottom up so the heights stay consistent.
    parentNode.updateHeight();
    rightChild.updateHeight();

    System.out.println("    Rotation durchgeführt: Links-Rotation um " + parentNode.value);
    return rightChild;
  }

  /** Prints the tree in a hierarchical structure. */
  public void printTree() {

    System.out.println("\nBaumstruktur:");
    // The root is drawn as the "last" child so it gets no continuation line above it.
    printTreeRecursive(treeRoot, "", true);
  }

  /**
   * Prints a subtree as an indented tree with box-drawing characters.
   *
   * @param printNode the subtree root to print
   * @param prefix the indentation built up by the parent levels
   * @param isLast whether this node is the last child of its parent (decides the connector shape)
   */
  private void printTreeRecursive(AVLNode printNode, String prefix, boolean isLast) {
    // Recursion anchor: nothing to print below a null reference.
    if (printNode == null) {
      return;
    }

    // Indentation of the higher levels, then the connector for this node.
    System.out.print(prefix);
    System.out.print(isLast ? "└── " : "├── ");

    // The node itself with its height and balance factor for checking the AVL property.
    System.out.println(
        printNode.value
            + " (Höhe: "
            + printNode.height
            + ", Balance: "
            + printNode.getBalanceFactor()
            + ")");

    if (printNode.left != null || printNode.right != null) {
      // Children are indented one level further; a last child needs no vertical line.
      String childPrefix = prefix + (isLast ? "    " : "│   ");

      // The right child is printed first so that larger values appear at the top.
      if (printNode.right != null) {
        // It is only the "last" child if there is no left sibling below it.
        printTreeRecursive(printNode.right, childPrefix, printNode.left == null);
      }
      if (printNode.left != null) {
        // The left child is always printed last.
        printTreeRecursive(printNode.left, childPrefix, true);
      }
    }
  }

  /**
   * Tree visualization in the format specified in requirements. Example output: 8 / \ 4 9 / \ \ 2 7
   * 13 / \ 11 46
   */
  public void printTreeFormatted() {

    System.out.println("\nBaumdarstellung:");
    // The actual layout work is delegated to the helper class TreeVisualizer.
    TreeVisualizer.printTree(treeRoot);
  }
}
