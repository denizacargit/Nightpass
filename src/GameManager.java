// The class that deals with creation of the whole game, basically everything happens in here
import java.util.ArrayList;

public class GameManager {
    private Deck deck;
    private ArrayList<Card> discardPile;
    private int survivorScore;
    private int strangerScore;
    private int cardCounter;
    
    // Main constructor of the class
    public GameManager() {
        deck = new Deck();
        discardPile = new ArrayList<>();
        survivorScore = 0;
        strangerScore = 0;
        cardCounter = 0;
    }
    
    // The drawCard command is dealth with in here
    public String drawCard(String name, int attack, int health) {
        Card card = new Card(name, attack, health, cardCounter++);
        deck.addCard(card);
        return "Added " + name + " to the deck";
    }
    
    // The battle phase is dealth with in here
    public String battle(int strangerAttack, int strangerHealth, int healPool) {
        Card selectedCard = deck.selectBattleCard(strangerAttack, strangerHealth);
        
        if (selectedCard == null) {
            strangerScore += 2;
            int revivedCount = performHealing(healPool);
            return "No cards to play, " + revivedCount + " cards revived";
        }
        
        // We need to determine which priority works for that phase
        int priority = deck.determinePriority(selectedCard, strangerAttack, strangerHealth);
        
        // Store initial values
        int initialCardHealth = selectedCard.getHealthCur();
        int initialStrangerHealth = strangerHealth;
        int cardAttackBeforeDamage = selectedCard.getAttackCur();
        
        // Remove card from deck temporarily to apply damage to it (if necessary)
        deck.removeCard(selectedCard);
        
        // Apply damage
        selectedCard.takeDamage(strangerAttack);
        strangerHealth -= cardAttackBeforeDamage;
        
        // Calculate scores after that round
        boolean cardDied = selectedCard.getHealthCur() <= 0;
        boolean strangerDied = strangerHealth <= 0;
        boolean cardDamaged = initialCardHealth > selectedCard.getHealthCur() && !cardDied;
        boolean strangerDamaged = initialStrangerHealth > strangerHealth && !strangerDied;
        
        if (cardDied) {
            strangerScore += 2;
            discardPile.add(selectedCard);
        } else {
            if (cardDamaged) {
                strangerScore += 1;
            }
            selectedCard.setInsertionOrder(cardCounter++);
            deck.addCard(selectedCard);
        }
        
        if (strangerDied) {
            survivorScore += 2;
        } else if (strangerDamaged) {
            survivorScore += 1;
        }
        
        int revivedCount = performHealing(healPool);
        
        String cardStatus = cardDied ? "the played card is discarded" : "the played card returned to deck";
        return String.format("Found with priority %d, Survivor plays %s, %s, %d cards revived",
                priority, selectedCard.getName(), cardStatus, revivedCount);
    }
    
    // Perform healing with revival points
    private int performHealing(int healPool) {
        if (healPool == 0 || discardPile.isEmpty()) {
            return 0;
        }
        
        int revivedCount = 0;
        
        // Can heal when heal pool still has points and discard pile isn't empty (so that there are dead cards)
        while (healPool > 0 && !discardPile.isEmpty()) {
            Card toRevive = findFullRevivalCandidate(healPool);
            
            if (toRevive != null) {
                int cost = toRevive.getHealthMissing();
                toRevive.fullyRevive();
                toRevive.setInsertionOrder(cardCounter++);
                
                discardPile.remove(toRevive);
                deck.addCard(toRevive);
                
                healPool -= cost;
                revivedCount++;
            } else {
                Card partialCard = findSmallestMissing();
                if (partialCard != null) {
                    partialCard.partiallyRevive(healPool);
                    partialCard.setInsertionOrder(cardCounter++);
                    healPool = 0;
                }
                break;
            }
        }
        
        return revivedCount;
    }
    
    // If it's full revival
    private Card findFullRevivalCandidate(int healPool) {
        Card best = null;
        int maxMissing = 0;
        
        for (Card card : discardPile) {
            int missing = card.getHealthMissing();
            if (missing <= healPool && missing > maxMissing) {
                maxMissing = missing;
                best = card;
            } else if (missing <= healPool && missing == maxMissing && best != null 
                       && card.getInsertionOrder() < best.getInsertionOrder()) {
                best = card;
            }
        }
        
        return best;
    }
    
    // To help finding the best candidate for revival
    private Card findSmallestMissing() {
        if (discardPile.isEmpty()) return null;
        
        Card best = discardPile.get(0);
        for (Card card : discardPile) {
            int cardMissing = card.getHealthMissing();
            int bestMissing = best.getHealthMissing();
            
            if (cardMissing < bestMissing ||
                (cardMissing == bestMissing && card.getInsertionOrder() < best.getInsertionOrder())) {
                best = card;
            }
        }
        return best;
    }
    
    // !!! Steal Card logic
    // Basically stranger steals the card that has the minimum attack power higher than attackLimit
    // and minimum health score that has higher value than healthLimit
    public String stealCard(int attackLimit, int healthLimit) {
        Card toSteal = deck.findCardToSteal(attackLimit, healthLimit);
        
        if (toSteal == null) {
            return "No card to steal";
        }
        
        deck.removeCard(toSteal);
        return "The Stranger stole the card: " + toSteal.getName();
    }
    
    public String getDeckCount() {
        return "Number of cards in the deck: " + deck.size();
    }
    
    public String getDiscardPileCount() {
        return "Number of cards in the discard pile: " + discardPile.size();
    }
    
    public String findWinning() {
        if (survivorScore >= strangerScore) {
            return "The Survivor, Score: " + survivorScore;
        } else {
            return "The Stranger, Score: " + strangerScore;
        }
    }
}