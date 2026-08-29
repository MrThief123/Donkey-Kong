import bagel.util.Point;

/**
 * Represents a Platform object in the game
 * Inherits from GameObject and serves is static surface
 */
public class Platform extends GameObject {

    private static final String IMAGE_PATH = "res/platform.png";

    /**
     * Constructs a Platform at the specified position
     *
     * @param startPos The position at which to place the Platform
     */
    public Platform(Point startPos) {
        super(IMAGE_PATH, startPos);
    }
}
