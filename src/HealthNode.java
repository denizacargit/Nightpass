// Node of the Health AVL Tree that will be implemented as a nested tree
import java.util.ArrayList;

public class HealthNode {
    private int health;
    private ArrayList<Card> cards;
    private int leftChildIndex;
    private int rightChildIndex;
    private int height;

    // Main constructor of the class
    public HealthNode(int health) {
        this.health = health;
        this.cards = new ArrayList<>();
        this.leftChildIndex = -1;
        this.rightChildIndex = -1;
        this.height = 1;
    }

    // Getter 
    public int getHealth() {
        return health;
    }

    // Getter
    public ArrayList<Card> getCards() {
        return cards;
    }

    // Adding cards to nodes
    public void addCard(Card card) {
        if (card != null) {
            cards.add(card);
        }
    }

    // Removing cards from nodes
    public void removeCard(Card card) {
        if (card != null) {
            cards.remove(card);
        }
    }

    // Check whether node empty (to add a card)
    public boolean isEmpty() {
        return cards.isEmpty();
    }

   
    // Return card with smallest insertion order (for the case both attack, health values are the same)
    public Card getBestCard() {
        if (cards.isEmpty()) return null;

        Card best = cards.get(0);
        for (Card c : cards) {
            if (c.getInsertionOrder() < best.getInsertionOrder()) {
                best = c;
            }
        }
        return best;
    }

    public int getLeftChildIndex() {
        return leftChildIndex;
    }

    public void setLeftChildIndex(int index) {
        this.leftChildIndex = index;
    }

    public int getRightChildIndex() {
        return rightChildIndex;
    }

    public void setRightChildIndex(int index) {
        this.rightChildIndex = index;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }
}
