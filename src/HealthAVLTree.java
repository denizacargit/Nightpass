// The class for the AVL Tree according to health values
// If cards have the same health value sort according to insertion order

import java.util.ArrayList;

public class HealthAVLTree {
    private ArrayList<HealthNode> nodes;
    private int rootIndex;

    // Main constructor of the class
    public HealthAVLTree() {
        nodes = new ArrayList<>();
        rootIndex = -1;
    }

    // Insert a card to the tree
    public void insert(Card card) {
        int health = card.getHealthCur();
        rootIndex = insertHelper(rootIndex, health, card);
    }

    private int insertHelper(int nodeIndex, int health, Card card) {
        if (nodeIndex == -1) {
            HealthNode newNode = new HealthNode(health);
            newNode.addCard(card);
            nodes.add(newNode);
            return nodes.size() - 1;
        }

        HealthNode node = nodes.get(nodeIndex);
        int nodeHealth = node.getHealth();

        if (health < nodeHealth) {
            int newLeft = insertHelper(node.getLeftChildIndex(), health, card);
            node.setLeftChildIndex(newLeft);
        } else if (health > nodeHealth) {
            int newRight = insertHelper(node.getRightChildIndex(), health, card);
            node.setRightChildIndex(newRight);
        } else {
            node.addCard(card);
            return nodeIndex;
        }

        updateHeight(nodeIndex);
        return balance(nodeIndex);
    }

    // Remove a card from the tree
    public void remove(Card card) {
        int health = card.getHealthCur();
        rootIndex = removeHelper(rootIndex, health, card);
    }

    private int removeHelper(int nodeIndex, int health, Card card) {
        if (nodeIndex == -1) return -1;

        HealthNode node = nodes.get(nodeIndex);
        int nodeHealth = node.getHealth();

        if (health < nodeHealth) {
            int newLeft = removeHelper(node.getLeftChildIndex(), health, card);
            node.setLeftChildIndex(newLeft);
        } else if (health > nodeHealth) {
            int newRight = removeHelper(node.getRightChildIndex(), health, card);
            node.setRightChildIndex(newRight);
        } else {
            node.removeCard(card);

            if (!node.isEmpty()) {
                return nodeIndex;
            }

            // Node is empty, remove it
            if (node.getLeftChildIndex() == -1) {
                return node.getRightChildIndex();
            } else if (node.getRightChildIndex() == -1) {
                return node.getLeftChildIndex();
            }

            // If there are 2 children, find the successor (that is to be removed)
            int successorIndex = findMin(node.getRightChildIndex());
            HealthNode successor = nodes.get(successorIndex);

            HealthNode replacement = new HealthNode(successor.getHealth());
            replacement.getCards().addAll(successor.getCards());
            replacement.setLeftChildIndex(node.getLeftChildIndex());
            replacement.setRightChildIndex(removeMin(node.getRightChildIndex()));

            nodes.set(nodeIndex, replacement);
        }

        updateHeight(nodeIndex);
        return balance(nodeIndex);
    }

    // Methods from this point on have the same logic as they do in attack avl tree (AVLTreeDeck.java) 
    // Since the implementation is the same, additional comments aren't added 
    private int findMin(int nodeIndex) {
        if (nodeIndex == -1) return -1;
        HealthNode node = nodes.get(nodeIndex);
        while (node.getLeftChildIndex() != -1) {
            nodeIndex = node.getLeftChildIndex();
            node = nodes.get(nodeIndex);
        }
        return nodeIndex;
    }

    private int removeMin(int nodeIndex) {
        if (nodeIndex == -1) return -1;
        HealthNode node = nodes.get(nodeIndex);

        if (node.getLeftChildIndex() == -1) {
            return node.getRightChildIndex();
        }

        int newLeft = removeMin(node.getLeftChildIndex());
        node.setLeftChildIndex(newLeft);
        updateHeight(nodeIndex);
        return balance(nodeIndex);
    }

    private int getHeight(int nodeIndex) {
        if (nodeIndex == -1) return 0;
        return nodes.get(nodeIndex).getHeight();
    }

    private void updateHeight(int nodeIndex) {
        if (nodeIndex == -1) return;
        HealthNode node = nodes.get(nodeIndex);
        int leftHeight = getHeight(node.getLeftChildIndex());
        int rightHeight = getHeight(node.getRightChildIndex());
        node.setHeight(Math.max(leftHeight, rightHeight) + 1);
    }

    private int getBalance(int nodeIndex) {
        if (nodeIndex == -1) return 0;
        HealthNode node = nodes.get(nodeIndex);
        return getHeight(node.getLeftChildIndex()) - getHeight(node.getRightChildIndex());
    }

    private int balance(int nodeIndex) {
        if (nodeIndex == -1) return -1;

        int balanceFactor = getBalance(nodeIndex);
        HealthNode node = nodes.get(nodeIndex);

        if (balanceFactor > 1) {
            int leftIndex = node.getLeftChildIndex();
            if (getBalance(leftIndex) < 0) {
                node.setLeftChildIndex(rotateLeft(leftIndex));
            }
            return rotateRight(nodeIndex);
        }

        if (balanceFactor < -1) {
            int rightIndex = node.getRightChildIndex();
            if (getBalance(rightIndex) > 0) {
                node.setRightChildIndex(rotateRight(rightIndex));
            }
            return rotateLeft(nodeIndex);
        }

        return nodeIndex;
    }

    private int rotateLeft(int xIndex) {
        HealthNode x = nodes.get(xIndex);
        int yIndex = x.getRightChildIndex();
        HealthNode y = nodes.get(yIndex);

        x.setRightChildIndex(y.getLeftChildIndex());
        y.setLeftChildIndex(xIndex);

        updateHeight(xIndex);
        updateHeight(yIndex);

        return yIndex;
    }

    private int rotateRight(int yIndex) {
        HealthNode y = nodes.get(yIndex);
        int xIndex = y.getLeftChildIndex();
        HealthNode x = nodes.get(xIndex);

        y.setLeftChildIndex(x.getRightChildIndex());
        x.setRightChildIndex(yIndex);

        updateHeight(yIndex);
        updateHeight(xIndex);

        return xIndex;
    }

    // Find card with minimal health > threshold
    public Card findMinHealthGreaterThan(int threshold) {
        return findMinHealthGTHelper(rootIndex, threshold);
    }

    private Card findMinHealthGTHelper(int nodeIndex, int threshold) {
        if (nodeIndex == -1) return null;

        HealthNode node = nodes.get(nodeIndex);
        int nodeHealth = node.getHealth();

        // If this node's key is not strictly greater, skip to larger keys
        if (nodeHealth <= threshold) {
            return findMinHealthGTHelper(node.getRightChildIndex(), threshold);
        }

        // Try left first (could have a smaller qualifying health)
        Card leftResult = findMinHealthGTHelper(node.getLeftChildIndex(), threshold);
        if (leftResult != null && leftResult.getHealthCur() > threshold) {
            return leftResult;
        }

        // Validate current node’s best card actually satisfies > threshold
        Card candidate = node.getBestCard();
        if (candidate != null && candidate.getHealthCur() > threshold) {
            return candidate;
        }

        // Otherwise try larger healths to the right
        return findMinHealthGTHelper(node.getRightChildIndex(), threshold);
    }

    // Find card with minimal health <= threshold
    public Card findMinHealthLessOrEqual(int threshold) {
        return findMinHealthLEHelper(rootIndex, threshold);
    }

    private Card findMinHealthLEHelper(int nodeIndex, int threshold) {
        if (nodeIndex == -1) return null;

        HealthNode node = nodes.get(nodeIndex);
        int nodeHealth = node.getHealth();

        if (nodeHealth > threshold) {
            return findMinHealthLEHelper(node.getLeftChildIndex(), threshold);
        }

        Card leftResult = findMinHealthLEHelper(node.getLeftChildIndex(), threshold);
        if (leftResult != null) return leftResult;

        return node.getBestCard();
    }

    // Get card with minimal health overall
    public Card getCardWithMinHealth() {
        if (rootIndex == -1) return null;

        int nodeIndex = rootIndex;
        HealthNode node = nodes.get(nodeIndex);

        while (node.getLeftChildIndex() != -1) {
            nodeIndex = node.getLeftChildIndex();
            node = nodes.get(nodeIndex);
        }

        return node.getBestCard();
    }

    public boolean isEmpty() {
        return rootIndex == -1;
    }

    public void copyFrom(HealthAVLTree other) {
        this.nodes = new ArrayList<>(other.nodes);
        this.rootIndex = other.rootIndex;
    }
}
