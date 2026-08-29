import bagel.util.Point;

/**
 * Represents a generic Enemy in the game.
 * Inherits from GameObject and provides base functionality for enemy behavior
 */
public class Enemy extends GameObject {

    private boolean dead = false;

    /**
     * Constructs an Enemy with the given image and position.
     *
     * @param imagePath path to the enemy's image.
     * @param startPos  starting position of the enemy.
     */
    public Enemy(String imagePath, Point startPos) {
        super(imagePath, startPos);
    }

    /**
     * Default constructor for Enemy.
     */
    public Enemy() {

    }

    // === Behavior Methods ===

    /**
     * Handles collision behavior between the enemy and Mario
     * If Mario has a hammer, the enemy dies Otherwise, the game ends
     *
     * @param mario The Mario character to check collision against.
     */
    public void marioCollison(Mario mario) {
        if (this.detectCollision(mario)) {
            if (!mario.getWeapon().equals("HAMMER")) {
                GameStateManager.setGameState(GameState.GAME_OVER);
            } else {
                setDead(true);
            }
        }
    }

    /**
     * Handles enemy shooting behavior.
     * To be overridden by intelligent enemies.
     *
     * @param mario     The Mario character to shoot at.
     * @param frame     Current frame number.
     * @param maxFrame  Maximum frame count before reset.
     */
    public void shoot(Mario mario, int frame, int maxFrame) {
        // Default enemy does not shoot
    }

    // === Getters ===

    /**
     * Checks if the enemy is dead.
     *
     * @return true if dead, false otherwise.
     */
    public boolean isDead() {
        return dead;
    }

    /**
     * Checks if the enemy is intelligent.
     * Override in subclasses if needed.
     *
     * @return false by default.
     */
    public boolean isIntelligent() {
        return false;
    }

    // === Setters ===

    /**
     * Sets the dead state of the enemy.
     *
     * @param dead true to mark as dead, false otherwise.
     */
    public void setDead(boolean dead) {
        this.dead = dead;
    }
}
