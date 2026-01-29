/*
 * The necessary helper class for the AVL Tree implementation that defines the nodes of the tree
 * The tree is constructed using ArrayList
 *  My main implementation is a nested AVLTree so that the program traverses among health and attack values
 */

import java.util.ArrayList;

public class AVLNode {
    private int attackKey;
    private HealthAVLTree healthTree;// The tree node will store both health and attack values for faster calculations
    private int leftChildIndex;
    private int rightChildIndex;
    private int height;
    
    // Main constructor of the class
    public AVLNode(int attackKey) {
        this.attackKey = attackKey;
        this.healthTree = new HealthAVLTree();
        this.leftChildIndex = -1;
        this.rightChildIndex = -1;
        this.height = 1;
    }
    
    // Getters
    // For comparing attack keys with stranger attack later on 
    public int getKey() { 
        return attackKey; 
    }
    
    // This will need to return another tree so that there will be 2 tree traversals making the program run fast
    public HealthAVLTree getHealthTree() { 
        return healthTree; 
    }
    
    public int getLeftChildIndex() { 
        return leftChildIndex; 
    }
    
    public int getRightChildIndex() { 
        return rightChildIndex; 
    }
    
    public int getHeight() { 
        return height; 
    }
    
    // Setters
    public void setLeftChildIndex(int index) { 
        this.leftChildIndex = index; 
    }
    
    public void setRightChildIndex(int index) { 
        this.rightChildIndex = index; 
    }
    
    public void setHeight(int height) { 
        this.height = height; 
    }
    
    // Add card to nested health tree
    public void addCard(Card card) {
        healthTree.insert(card);
    }
    
    // Remove card from nested health tree
    public void removeCard(Card card) {
        healthTree.remove(card);
    }
    
    public boolean isEmpty() {
        return healthTree.isEmpty();
    }
    
    // Find card with minimal health > threshold using nested AVL tree (this method is dealt with in HealthAVLTree class)
    public Card findMinHealthGreaterThan(int threshold) {
        return healthTree.findMinHealthGreaterThan(threshold);
    }
    
    // Find card with minimal health <= threshold using nested AVL tree
    public Card findMinHealthLessOrEqual(int threshold) {
        return healthTree.findMinHealthLessOrEqual(threshold);
    }
    
    // Get card with minimal health
    public Card getCardWithMinHealth() {
        return healthTree.getCardWithMinHealth();
    }
}