import bagel.util.Point;

/**
 * Represents a Blaster object in the game.
 * Inherits from GameObject and is initialized without gravity
 */
public class Blaster extends GameObject {

    /**
     * Constructs a Blaster at the specified position.
     * Gravity is set to 0 so does not fall
     *
     * @param startPos The position at which to place the blaster.
     */
    public Blaster(Point startPos) {
        super("res/blaster.png", startPos);
        setGravity(0);
    }
}
