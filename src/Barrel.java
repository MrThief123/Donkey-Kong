import bagel.util.Point;

/**
 * Represents a Barrel enemy in the game
 * Inherits behavior from the Enemy class and defines additional functionality
 * such as scoring mechanism when jumped on by Mario.
 */
public class Barrel extends Enemy {

    private final double VELOCITY = 0.4;
    /**
     * Constructs a Barrel object at the given starting position.
     * Sets the initial vertical velocity of the barrel
     *
     * @param startPos The starting position of the barrel.
     */
    public Barrel(Point startPos) {
        super("res/barrel.png", startPos);
        setYVelocity(VELOCITY);
    }

    /**
     * Returns the point used for score checking when Mario jumps on the barrel.
     * This point is located above the barrel's hitbox center.
     *
     * @return A Point representing the scoring location above the barrel.
     */
    public Point getScorePoint() {
        Point center = this.getHitBox().centre();
        return new Point(center.x, center.y - 2 * getImage().getHeight());
    }

    /**
     * Determines whether Mario should score by jumping on the barrel
     * This occurs if Mario intersects the score point and is in a jump-scoring state
     *
     * @param mario The Mario object to check collision and jump state.
     * @return true if Mario should score; false otherwise
     */
    public boolean shouldScoreJump(Mario mario) {
        return mario.getHitBox().intersects(getScorePoint()) && mario.isJumpScore();
    }
}
