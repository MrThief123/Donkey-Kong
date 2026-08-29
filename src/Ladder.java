import bagel.util.Point;
import java.util.ArrayList;

/**
 * Represents a ladder object in the game.
 * A ladder allows Mario to climb vertically.
 */
public class Ladder extends GameObject {

    private final double INITIAL_VELOCITY = 0.25;

    /**
     * Constructs a Ladder at the specified starting position.
     *
     * @param startPos The position where the ladder is placed.
     */
    Ladder(Point startPos) {
        super("res/ladder.png", startPos);
        setYVelocity(INITIAL_VELOCITY);
    }

    // === Methods ===

    /**
     * Aligns the ladder with nearby platforms.
     *
     * @param platforms The list of platforms in the game.
     */
    public void align(ArrayList<Platform> platforms) {
        // To be implemented
    }
}
