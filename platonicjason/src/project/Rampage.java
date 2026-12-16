package project;

import java.util.Objects;
import java.util.Random;

/**
 * Controls a single-player run. The question provider checks the selected option.
 * The view supplies elapsed seconds. Neither answers nor JavaFX are stored here.
 */
public final class Rampage {
    public enum Status { IN_PROGRESS, RAMPAGE_PASSED, WASTED }

    /** Actual changes after applying the cash and HP floors, before survival rewards. */
    public record Answer(boolean correct, boolean timedOut, int cashChange, int healthLost) {}

    /** A completed run can be handed to the leaderboard without exposing the player. */
    public record Result(String name, Status status, int stars, int correct, int incorrect,
                         int timeouts, int bonusCorrect, int health, int cashBeforeBonuses,
                         int healthBonus, int cashBonus, int completionBonus, int finalCash) {
        public int questionsPlayed() {
            return correct + incorrect + timeouts;
        }
    }

    private static final int CASH_PER_HP = 10;
    private static final int COMPLETION_REWARD = 500;
    private static final double CASH_BONUS_RATE = 0.025;

    private final Player player;
    private final Random random;
    private Scoring activeOffer;
    private int bonusCorrect;
    private Result result;

    public Rampage(String name) {
        this(name, new Random());
    }

    /** A seeded Random makes it possible to replay the same payout sequence in tests. */
    public Rampage(String name, Random random) {
        player = new Player(name);
        this.random = Objects.requireNonNull(random);
    }

    public String getName() {
        return player.getName();
    }
    public int getHealth() {
        return player.getHealth();
    }
    public int getCash() {
        return (int) player.getCash();
    }
    public int getCorrect() {
        return player.getCorrect();
    }
    public int getIncorrect() {
        return player.getIncorrect();
    }
    public int getTimeouts() {
        return player.getTimeouts();
    }
    public boolean isOver() {
        return result != null;
    }

    public Status getStatus() {
        return isOver() ? result.status() : Status.IN_PROGRESS;
    }

    /** Current or upcoming prompt, or the last one played once the run ends. */
    public int getQuestionNumber() {
        return player.getQuestionsPlayed() + (isOver() ? 0 : 1);
    }

    public Round getRound() {
        return Round.forQuestion(getQuestionNumber());
    }

    /** Start a prompt, using true for true/false and false for multiple choice. */
    public Scoring beginQuestion(boolean trueFalse) {
        if (isOver() || activeOffer != null) {
            throw new IllegalStateException("Cannot start another question now.");
        }
        Round round = getRound();
        activeOffer = new Scoring(round.getDifficulty(), round.getTimeLimit(trueFalse),
                round.isBonus(getQuestionNumber()), random);
        return activeOffer;
    }

    /** Resolve a question exactly once. A stale click cannot score the next prompt. */
    public Answer submitAnswer(Scoring offer, boolean correct, double seconds) {
        if (offer == null || offer != activeOffer) {
            throw new IllegalStateException("This question is no longer active.");
        }
        int change = offer.cashChange(correct, seconds);
        boolean timedOut = seconds >= offer.getTimeLimit();
        boolean earned = correct && !timedOut;
        int oldCash = getCash();
        int oldHealth = getHealth();
        Round round = getRound();

        activeOffer = null;
        player.recordAnswer(earned, timedOut);
        player.giveCash(change);
        if (!earned) {
            player.receiveDamage(round.getDamage());
        } else if (offer.isBonus()) {
            bonusCorrect++;
        }

        Answer feedback = new Answer(earned, timedOut, getCash() - oldCash, oldHealth - getHealth());
        // Zero HP on question 22 still means WASTED.
        if (!player.isAlive()) {
            finish(Status.WASTED, round);
        } else if (player.getQuestionsPlayed() == Round.TOTAL_QUESTIONS) {
            finish(Status.RAMPAGE_PASSED, round);
        }
        return feedback;
    }

    public Answer timeOut(Scoring offer) {
        return submitAnswer(offer, false, offer.getTimeLimit());
    }

    /** Award survival bonuses once and keep a stable copy of the final statistics. */
    private void finish(Status status, Round round) {
        int base = getCash();
        int healthBonus = 0;
        int cashBonus = 0;
        int completionBonus = 0;
        if (status == Status.RAMPAGE_PASSED) {
            healthBonus = getHealth() * CASH_PER_HP;
            cashBonus = (int) Math.round(base * CASH_BONUS_RATE);
            completionBonus = COMPLETION_REWARD;
            player.giveCash(healthBonus + cashBonus + completionBonus);
        }
        result = new Result(getName(), status, round.getStars(), getCorrect(), getIncorrect(),
                getTimeouts(), bonusCorrect, getHealth(), base, healthBonus, cashBonus,
                completionBonus, getCash());
    }

    /** Partial runs cannot be submitted as completed scores. */
    public Result getResult() {
        if (!isOver()) {
            throw new IllegalStateException("The run is still in progress.");
        }
        return result;
    }

    /** Reset the same player and invalidate any timer belonging to the last run. */
    public void restart() {
        player.reset();
        bonusCorrect = 0;
        activeOffer = null;
        result = null;
    }
}
