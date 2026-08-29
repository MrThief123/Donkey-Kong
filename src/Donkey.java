import bagel.util.Point;

/**
 * Represents the Donkey enemy in the game
 * Inherits from Enemy includes health tracking
 */
public class Donkey extends Enemy {

    private static final String IMAGE_PATH = "res/donkey_kong.png";
    private static final double INITIAL_Y_VELOCITY = 0.4;
    private static final int INITIAL_HEALTH = 5;

    private int health;

    /**
     * Constructs a Donkey at the specified position.
     * Initializes the Donkey with vertical velocity and health value
     *
     * @param startPos The starting position of the Donkey.
     */
    public Donkey(Point startPos) {
        super(IMAGE_PATH, startPos);
        setYVelocity(INITIAL_Y_VELOCITY);
        health = INITIAL_HEALTH;
    }

    /**
     * Reduces the Donkey's health by 1.
     * health reaches 0 marks the Donkey as dead
     */
    public void reduceHealth() {
        health--;
        if (health == 0) {
            setDead(true);
        }
    }

    /**
     * Returns the current health of the Donkey
     *
     * @return The Donkey's health
     */
    public int getHealth() {
        return health;
    }
}
