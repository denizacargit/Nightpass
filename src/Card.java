// The class that deals with card attributes of the survivor

public class Card {
    private String name;
    private int attackInit;
    private int healthInit;
    private int attackBase;
    private int healthBase;
    private int attackCur;
    private int healthCur;
    private int revivalProgress;
    private int insertionOrder;
    
    // Main constructor of the class
    public Card(String name, int attack, int health, int insertionOrder) {
        this.name = name;
        // All of the attack and health values (init, base, cur) are equal to what's given in the file in the beginning, then some of them will be modified
        this.attackInit = attack;
        this.healthInit = health;
        this.attackBase = attack;
        this.healthBase = health;
        this.attackCur = attack;
        this.healthCur = health;
        this.revivalProgress = 0;
        this.insertionOrder = insertionOrder;
    }
    
    // Getters of the class
    public String getName() { return name; }
    public int getAttackInit() { return attackInit; }
    public int getHealthInit() { return healthInit; }
    public int getAttackBase() { return attackBase; }
    public int getHealthBase() { return healthBase; }
    public int getAttackCur() { return attackCur; }
    public int getHealthCur() { return healthCur; }
    public int getRevivalProgress() { return revivalProgress; }
    public int getInsertionOrder() { return insertionOrder; }
    
    // Setters of the class
    public void setAttackBase(int attackBase) { this.attackBase = attackBase; }
    public void setHealthBase(int healthBase) { this.healthBase = healthBase; }
    public void setAttackCur(int attackCur) { this.attackCur = attackCur; }
    public void setHealthCur(int healthCur) { this.healthCur = healthCur; }
    public void setRevivalProgress(int progress) { this.revivalProgress = progress; }
    public void setInsertionOrder(int order) { this.insertionOrder = order; }
    
    // Checking whether card is alive
    public boolean isAlive() {
        return healthCur > 0 && healthCur <= healthBase;
    }
    
    // Checking whether card is dead
    public boolean isDead() {
        return healthCur == 0 && (healthBase - revivalProgress) > 0;
    }
    
    // Getting missing health for revival (will be used every new cycle)
    public int getHealthMissing() {
        return healthBase - revivalProgress;
    }
    
    // Taking damage to the card
    public void takeDamage(int damage) {
        healthCur -= damage;
        // Health can't get below 0
        if (healthCur < 0) {
            healthCur = 0;
        }
        
        // If card is still alive recalculate the new attack value after taking damage
        if (healthCur > 0) {
            recalculateAttack();
        }
    }
    
    // Recalculating attack
    public void recalculateAttack() {
        if (healthBase > 0) {
            attackCur = Math.max(1, (attackBase * healthCur) / healthBase);
        }
    }
    
    // Apply revival penalty
    // New attackBase values will be calculated according to the case being full or partial revival
    public void applyRevivalPenalty(boolean isFullRevival) {
        if (isFullRevival) {
            attackBase = (int)(attackBase * 0.90);
        } else {
            attackBase = (int)(attackBase * 0.95);
        }
    }
    
    // Full revival
    public void fullyRevive() {
        applyRevivalPenalty(true);
        healthCur = healthBase;
        attackCur = attackBase;
        revivalProgress = 0;
    }
    
    // Partial revival
    public void partiallyRevive(int healPoints) {
        applyRevivalPenalty(false);
        revivalProgress += healPoints;
    }
    
    @Override
    public String toString() {
        return String.format("%s [A:%d/%d H:%d/%d]", 
            name, attackCur, attackBase, healthCur, healthBase);
    }
}