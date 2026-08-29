import bagel.util.Point;

/**
 * Represents a Hammer object in the game.
 * Inherits from GameObject and does not fall
 */
public class Hammer extends GameObject {

    private static final String IMAGE_PATH = "res/hammer.png";

    /**
     * Constructs a Hammer at the specified position
     * Gravity is set to 0 so the Hammer remains stationary
     *
     * @param startPos The position at which to place the Hammer
     */
    public Hammer(Point startPos) {
        super(IMAGE_PATH, startPos);
        setGravity(0);
    }
}
