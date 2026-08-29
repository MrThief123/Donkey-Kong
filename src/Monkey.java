import bagel.util.Point;
import java.util.ArrayList;

/**
 * Represents a monkey enemy that moves along a defined path.
 */
public class Monkey extends Enemy {

    // === Fields ===
    private boolean facingRight = true;
    private int[] path;
    private String monkeyType;

    private double distanceTraveled = 0;
    private double pathVal = 0;
    private double monkeySpeed = 0.5;

    // === Constructor ===

    /**
     * Constructs a Monkey based on a semicolon-separated properties string.
     * Format "startPos;facing;path"
     *
     * @param monkeyProps string containing monkey properties
     */
    public Monkey(String monkeyProps) {
        super();

        String[] parts = monkeyProps.split(";");
        Point startPos = GameLogic.toPoint(parts[0]);

        if (this.getClass() == NormalMonkey.class) {
            monkeyType = "normal";
        } else {
            monkeyType = "intelli";
        }

        facingRight = parts[1].equals("right");

        String[] pathStr = parts[2].split(",");
        path = new int[pathStr.length];
        for (int i = 0; i < pathStr.length; i++) {
            path[i] = Integer.parseInt(pathStr[i]);
        }

        setYVelocity(0.4);
        updateSprite();
        setPosition(startPos);
    }

    // === Private helper methods ===

    /**
     * Updates the monkey's sprite image based on type and facing direction.
     */
    private void updateSprite() {
        setImage("res/" + monkeyType + "_monkey_" + getDirectionStr() + ".png");
    }

    /**
     * Gets the current direction as a string.
     *
     * @return "right" if facing right; "left" otherwise.
     */
    private String getDirectionStr() {
        return facingRight ? "right" : "left";
    }

    /**
     * Checks if monkey is about to fall off a platform.
     *
     * @param platforms The list of platforms in the game.
     * @return true if monkey is at an edge; false otherwise.
     */
    private boolean platformCheck(ArrayList<Platform> platforms) {
        for (Platform platform : platforms) {
            if ((getHitBox().intersects(new Point(platform.getRight(), platform.getHitBox().top() - 1))
                    || getHitBox().intersects(new Point(platform.getLeft(), platform.getHitBox().top() - 1)))
                    && distanceTraveled > 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Changes monkey's direction and resets distance tracking.
     */
    private void changeDirection() {
        pathVal++;
        distanceTraveled = 0;
        facingRight = !facingRight;
        updateSprite();
    }

    // === Public methods ===

    /**
     * Returns the current direction as an integer.
     *
     * @return 1 if facing right; -1 otherwise.
     */
    public int getDirectionInt() {
        return facingRight ? 1 : -1;
    }

    /**
     * Updates the monkey's state each frame.
     *
     * @param platforms The list of platforms in the game.
     */
    public void update(ArrayList<Platform> platforms) {
        gravity(platforms);
        monkeyMovement(platforms);
        render();
    }

    /**
     * Handles monkey movement logic including boundaries and platform edges.
     *
     * @param platforms The list of platforms in the game.
     */
    public void monkeyMovement(ArrayList<Platform> platforms) {
        if (distanceTraveled >= path[(int) (pathVal % path.length)]) {
            changeDirection();
        } else if (platformCheck(platforms)) {
            changeDirection();
        } else if (this.getRight() > ShadowDonkeyKong.getScreenWidth()) {
            setX(ShadowDonkeyKong.getScreenWidth() - getWidth() / 2);
            changeDirection();
        } else if (getLeft() < 0) {
            setX(getWidth() / 2);
            changeDirection();
        } else {
            setX(getX() + getDirectionInt() * monkeySpeed);
            distanceTraveled += monkeySpeed;
        }
    }
}
