// The deck class that deals with card exchanges and selecting cards
// Organized according to attack

import java.util.ArrayList;

public class Deck {
    private AVLTreeDeck avlTree;
    private int cardCount;
    
    // Main constructor of the class
    public Deck() {
        avlTree = new AVLTreeDeck();
        cardCount = 0;
    }
    
    // Adding cards to the deck (avl)
    public void addCard(Card card) {
        avlTree.insert(card);
        cardCount++;
    }
    
    // Removing cards from the deck
    public void removeCard(Card card) {
        avlTree.remove(card);
        cardCount--;
    }
    
    // Returning the amount of cards in the deck
    public int size() {
        return cardCount;
    }
    
    // If the deck is empty
    public boolean isEmpty() {
        return cardCount == 0;
    }
    
    // Main battle card selection with direct card traversal
    public Card selectBattleCard(int strangerAttack, int strangerHealth) {
        // Priority 1
        Card card = avlTree.findBestForPriority1(strangerAttack, strangerHealth);
        if (card != null) return card;
        
        // Priority 2
        card = avlTree.findBestForPriority2(strangerAttack, strangerHealth);
        if (card != null) return card;
        
        // Priority 3
        card = avlTree.findBestForPriority3(strangerAttack, strangerHealth);
        if (card != null) return card;
        
        // Priority 4
        return avlTree.findBestForPriority4();
    }
    
    // Determine which priority was used
    public int determinePriority(Card card, int strangerAttack, int strangerHealth) {
        int cardHealth = card.getHealthCur();
        int cardAttack = card.getAttackCur();
        
        if (cardHealth > strangerAttack && cardAttack >= strangerHealth) {
            return 1;
        } else if (cardHealth > strangerAttack && cardAttack < strangerHealth) {
            return 2;
        } else if (cardHealth <= strangerAttack && cardAttack >= strangerHealth) {
            return 3;
        } else {
            return 4;
        }
    }
    
    // Find card to steal with direct tree traversal
    public Card findCardToSteal(int attackLimit, int healthLimit) {
        return avlTree.findCardToSteal(attackLimit, healthLimit);
    }
}