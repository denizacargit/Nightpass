import java.util.ArrayList;

/* 
  * AVL Tree is mainly designed according to attack values (since the priorities are mostly first engaging with attack values)
  * Later on the health values are checked using nested health AVL Tree structure
  * Thanks to this, the full time complexity is O(logn * logk)
  */
public class AVLTreeDeck {
    private ArrayList<AVLNode> nodes;
    private int rootIndex;

    // Main constructor of the class
    public AVLTreeDeck() {
        nodes = new ArrayList<>();
        rootIndex = -1;
    }
    
    // New card insertion to the attack avl
    public void insert(Card card) {
        int attack = card.getAttackCur();
        rootIndex = insertHelper(rootIndex, attack, card);
    }
    
    // helper for the insert method (recursively deals with it)
    private int insertHelper(int nodeIndex, int attack, Card card) {
        if (nodeIndex == -1) {
            AVLNode newNode = new AVLNode(attack);
            newNode.addCard(card);
            nodes.add(newNode);
            return nodes.size() - 1;
        }
        
        AVLNode node = nodes.get(nodeIndex);
        int nodeAttack = node.getKey();
        
        if (attack < nodeAttack) {
            int newLeft = insertHelper(node.getLeftChildIndex(), attack, card);
            node.setLeftChildIndex(newLeft);
        } else if (attack > nodeAttack) {
            int newRight = insertHelper(node.getRightChildIndex(), attack, card);
            node.setRightChildIndex(newRight);
        } else {
            // Same attack - add to nested health tree
            node.addCard(card);
            return nodeIndex;
        }
        
        updateHeight(nodeIndex);
        return balance(nodeIndex);
    }
    
    // Removing cards from the attack avl
    public void remove(Card card) {
        int attack = card.getAttackCur();
        rootIndex = removeHelper(rootIndex, attack, card);
    }
    
    // Helper method for the helper method
    private int removeHelper(int nodeIndex, int attack, Card card) {
        if (nodeIndex == -1) return -1;
        
        AVLNode node = nodes.get(nodeIndex);
        int nodeAttack = node.getKey();
        
        if (attack < nodeAttack) {
            int newLeft = removeHelper(node.getLeftChildIndex(), attack, card);
            node.setLeftChildIndex(newLeft);
        } else if (attack > nodeAttack) {
            int newRight = removeHelper(node.getRightChildIndex(), attack, card);
            node.setRightChildIndex(newRight);
        } else {
            // Same attack - remove from nested health tree
            node.removeCard(card);
            
            // If health tree still has cards, keep this node
            if (!node.isEmpty()) {
                return nodeIndex;
            }
            
            // Health tree is empty, remove this attack node
            if (node.getLeftChildIndex() == -1) {
                return node.getRightChildIndex();
            } else if (node.getRightChildIndex() == -1) {
                return node.getLeftChildIndex();
            }
            
            // If there are 2 children that fit this criterion, find the successor child
            int successorIndex = findMin(node.getRightChildIndex());
            AVLNode successor = nodes.get(successorIndex);
            
            // Create replacement node with successor's data
            AVLNode replacement = new AVLNode(successor.getKey());
            // Copy the entire health tree from successor
            replacement.getHealthTree().copyFrom(successor.getHealthTree());
            replacement.setLeftChildIndex(node.getLeftChildIndex());
            replacement.setRightChildIndex(removeMin(node.getRightChildIndex()));
            
            nodes.set(nodeIndex, replacement);
        }
        
        updateHeight(nodeIndex);
        return balance(nodeIndex);
    }
    
    // Getting the node with the minimum value
    private int findMin(int nodeIndex) {
        if (nodeIndex == -1) return -1;
        AVLNode node = nodes.get(nodeIndex);
        while (node.getLeftChildIndex() != -1) {
            nodeIndex = node.getLeftChildIndex();
            node = nodes.get(nodeIndex);
        }
        return nodeIndex;
    }

    // Removing that node with minimum value
    private int removeMin(int nodeIndex) {
        if (nodeIndex == -1) return -1;
        AVLNode node = nodes.get(nodeIndex);
        
        if (node.getLeftChildIndex() == -1) {
            return node.getRightChildIndex();
        }
        
        int newLeft = removeMin(node.getLeftChildIndex());
        node.setLeftChildIndex(newLeft);
        updateHeight(nodeIndex);
        return balance(nodeIndex);
    }
    
    // Returns the height of the tree up until that node
    private int getHeight(int nodeIndex) {
        if (nodeIndex == -1) return 0;
        return nodes.get(nodeIndex).getHeight();
    }
    
    // Updates the height after a change (removing of an element or insertion of an element)
    private void updateHeight(int nodeIndex) {
        if (nodeIndex == -1) return;
        AVLNode node = nodes.get(nodeIndex);
        int leftHeight = getHeight(node.getLeftChildIndex());
        int rightHeight = getHeight(node.getRightChildIndex());
        // Get the maximum of right and left heights 
        node.setHeight(Math.max(leftHeight, rightHeight) + 1);
    }
    
    // Check whether tree is balanced (required for it to be considered an AVL tree)
    private int getBalance(int nodeIndex) {
        if (nodeIndex == -1) return 0;
        AVLNode node = nodes.get(nodeIndex);
        return getHeight(node.getLeftChildIndex()) - getHeight(node.getRightChildIndex());
    }
    
    // Balancing the tree (Using right and left rotations -> key factor)
    private int balance(int nodeIndex) {
        if (nodeIndex == -1) return -1;
        
        int balanceFactor = getBalance(nodeIndex);
        AVLNode node = nodes.get(nodeIndex);
        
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
    
    // Left rotation for balancing the AVLTree
    private int rotateLeft(int xIndex) {
        AVLNode x = nodes.get(xIndex);
        int yIndex = x.getRightChildIndex();
        AVLNode y = nodes.get(yIndex);
        
        x.setRightChildIndex(y.getLeftChildIndex());
        y.setLeftChildIndex(xIndex);
        
        updateHeight(xIndex);
        updateHeight(yIndex);
        
        return yIndex;
    }
    
    // Right rotation for balancing the AVLTree
    private int rotateRight(int yIndex) {
        AVLNode y = nodes.get(yIndex);
        int xIndex = y.getLeftChildIndex();
        AVLNode x = nodes.get(xIndex);
        
        y.setLeftChildIndex(x.getRightChildIndex());
        x.setRightChildIndex(yIndex);
        
        updateHeight(yIndex);
        updateHeight(xIndex);
        
        return xIndex;
    }
    
    /*
     * For Priority 1 we need to find the minimal attack >= strangerHealth and then according
     * to that find minimal health > strangerAttack
     * First use attack avl and then health avl
     */
    public Card findBestForPriority1(int strangerAttack, int strangerHealth) {
        return findP1Helper(rootIndex, strangerAttack, strangerHealth);
    }
    
    private Card findP1Helper(int nodeIndex, int strangerAttack, int strangerHealth) {
        if (nodeIndex == -1) return null;
        
        AVLNode node = nodes.get(nodeIndex);
        int nodeAttack = node.getKey();
        
        // minimal attack >= strangerHealth
        if (nodeAttack < strangerHealth) {
            // Too small, go right
            return findP1Helper(node.getRightChildIndex(), strangerAttack, strangerHealth);
        }
        
        // nodeAttack >= strangerHealth, check left first for smaller attack to find minimal
        Card leftResult = findP1Helper(node.getLeftChildIndex(), strangerAttack, strangerHealth);
        
        if (leftResult != null) {
            return leftResult;
        }
        
        // Check current node's health tree for health > strangerAttack
        Card currentBest = node.findMinHealthGreaterThan(strangerAttack);
        
        if (currentBest != null) {
            // Found valid card in current node
            return currentBest;
        }
        
        // No valid card here, try right subtree
        return findP1Helper(node.getRightChildIndex(), strangerAttack, strangerHealth);
    }
   
    /*
     * For Priority 2 find maximal attack < strangerHealth using reverse traveral 
     * and according to that find minimal health > strangerAttack 
     */
    public Card findBestForPriority2(int strangerAttack, int strangerHealth) {
        return findP2Helper(rootIndex, strangerAttack, strangerHealth);
    }
    
    // Helper method for finding Priority2
    private Card findP2Helper(int nodeIndex, int strangerAttack, int strangerHealth) {
        if (nodeIndex == -1) return null;
        
        AVLNode node = nodes.get(nodeIndex);
        int nodeAttack = node.getKey();
        
        // maximal attack < strangerHealth
        if (nodeAttack >= strangerHealth) {
            // Too large, go left
            return findP2Helper(node.getLeftChildIndex(), strangerAttack, strangerHealth);
        }
        
        // nodeAttack < strangerHealth, check right first for larger attack
        Card rightResult = findP2Helper(node.getRightChildIndex(), strangerAttack, strangerHealth);
        
        if (rightResult != null) {
            // Found valid card with larger attack
            return rightResult;
        }
        
        // Check current node's health tree
        Card currentBest = node.findMinHealthGreaterThan(strangerAttack);
        
        if (currentBest != null) {
            return currentBest;
        }
        
        // No valid card here, try left subtree
        return findP2Helper(node.getLeftChildIndex(), strangerAttack, strangerHealth);
    }

     /*
      * For Priority 3, we need to find minimal attack >= strangerHealth and
      * according to that find minimal health <= strangerAttack
      */
    public Card findBestForPriority3(int strangerAttack, int strangerHealth) {
        return findP3Helper(rootIndex, strangerAttack, strangerHealth);
    }
    
    // Helper method for finding Priority 3
    private Card findP3Helper(int nodeIndex, int strangerAttack, int strangerHealth) {
        if (nodeIndex == -1) return null;
        
        AVLNode node = nodes.get(nodeIndex);
        int nodeAttack = node.getKey();
        
        if (nodeAttack < strangerHealth) {
            return findP3Helper(node.getRightChildIndex(), strangerAttack, strangerHealth);
        }
        
        // Check left first for smaller attack
        Card leftResult = findP3Helper(node.getLeftChildIndex(), strangerAttack, strangerHealth);
        if (leftResult != null) {
            return leftResult;
        }
        
        // Check current node's health tree for health <= strangerAttack
        Card currentBest = node.findMinHealthLessOrEqual(strangerAttack);
        
        if (currentBest != null) {
            return currentBest;
        }
        
        return findP3Helper(node.getRightChildIndex(), strangerAttack, strangerHealth);
    }
    
    /**
     * For Priority 4, find maximal attack with any health value
     * and then among those, find minimal health
     */
    public Card findBestForPriority4() {
        return findP4Helper(rootIndex);
    }
    
    // Helper method for finding priority 4
    private Card findP4Helper(int nodeIndex) {
        if (nodeIndex == -1) return null;
        
        AVLNode node = nodes.get(nodeIndex);
        
        // Try right first (larger attacks)
        Card rightResult = findP4Helper(node.getRightChildIndex());
        if (rightResult != null) {
            return rightResult;
        }
        
        // No right child or no cards there, use current node
        Card currentBest = node.getCardWithMinHealth();
        if (currentBest != null) {
            return currentBest;
        }
        
        // Try left
        return findP4Helper(node.getLeftChildIndex());
    }
    
    // Find card that has minimal attack power higher than attackLimit, 
    // minimal health higher than healthLimit
    // First find attack then according to that find health (since the nested AVL tree is constructed such that the original tree is according to attack)
    // Traverse among the tree with the helper method
    public Card findCardToSteal(int attackLimit, int healthLimit) {
        return findStealHelper(rootIndex, attackLimit, healthLimit);
    }
    
    // Helper method for finding the card to steal
    private Card findStealHelper(int nodeIndex, int attackLimit, int healthLimit) {
        // Base condition; if no appropriate node exists, don't return a card
        if (nodeIndex == -1) return null;
        
        AVLNode node = nodes.get(nodeIndex);
        // Getting the attack key of the node
        int nodeAttack = node.getKey();


        // Attack too small, find larger (go right)
        if (nodeAttack <= attackLimit) {
            return findStealHelper(node.getRightChildIndex(), attackLimit, healthLimit);
        }
        
        // nodeAttack > attackLimit, check left first
        Card leftResult = findStealHelper(node.getLeftChildIndex(), attackLimit, healthLimit);
        if (leftResult != null) {
            return leftResult;
        }
        
        // Check current node for health > healthLimit
        Card currentBest = node.findMinHealthGreaterThan(healthLimit);
            if (currentBest != null) {
                // Ensure both constraints truly hold before returning
                if (currentBest.getAttackCur() > attackLimit && currentBest.getHealthCur() > healthLimit) {
                    return currentBest;
                }
            }
                    
        // Try right
        return findStealHelper(node.getRightChildIndex(), attackLimit, healthLimit);
    }
}