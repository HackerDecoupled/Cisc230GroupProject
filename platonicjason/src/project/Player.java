package project;

/** Tracks one player's health, cash and answer counts for a single run. */
public class Player {
    public static final int MAX_HEALTH = 100;
    private final String name;
    private int health;
    private int cash;
    private int correct;
    private int incorrect;
    private int timeouts;

    public Player(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Enter a player name.");
        }
        this.name = name.strip();
        health = MAX_HEALTH;
    }

    public String getName() {
        return name; 
    }
    public int getHealth() {
        return health;
    }
    public double getCash() {
        return cash; // Keep the original public return type.
    } 
    public int getCorrect() {
        return correct;
    }
    public int getIncorrect() {
        return incorrect;
    }
    public int getTimeouts() {
        return timeouts;
    }
    public int getQuestionsPlayed() {
        return correct + incorrect + timeouts; 
    }
    public boolean isAlive() {
        return health > 0;
    }

    /** Other modes can heal. Rampage never calls this during a run. */
    public void heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Healing cannot be negative.");
        }
        health += Math.min(amount, MAX_HEALTH - health);
    }

    public void receiveDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("Damage cannot be negative.");
        }
        health = Math.max(0, health - damage);
    }

    /** Keep the original spelling working for existing teammate calls. */
    public void recieveDamage(int damage) {
        receiveDamage(damage);
    }

    /** A negative amount is a penalty. The player cannot go into debt. */
    public void giveCash(int amount) {
        cash = Math.max(0, Math.addExact(cash, amount));
    }

    /** Each question goes into exactly one of the three counters. */
    public void recordAnswer(boolean isCorrect, boolean timedOut) {
        if (timedOut) {
            timeouts++;
        } else if (isCorrect) {
            correct++;
        } else {
            incorrect++;
        }
    }

    public void resetHealth() {
        health = MAX_HEALTH;
    }

    /** Start a new run under the same name. */
    public void reset() {
        resetHealth();
        cash = 0;
        correct = 0;
        incorrect = 0;
        timeouts = 0;
    }

    @Override
    public String toString() {
        return "Name: " + name + ", Health Remaining: " + health + ", Cash: $" + cash;
    }
}