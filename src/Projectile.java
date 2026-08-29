import bagel.util.Point;

/**
 * Represents a projectile that moves in a given direction with a set velocity,
 * and has a maximum travel distance before it is considered dead.
 */
public class Projectile extends GameObject {

    private final double MAX_DIST = 300;
    private double VELOCITY;
    private double distanceTravelled = 0;
    private double direction;

    /**
     * Creates a projectile at a starting position, with an image, direction, and velocity.
     *
     * @param startPos  the starting position of the projectile
     * @param IMAGE_PATH the image path of the projectile
     * @param direction the horizontal direction of movement (1 for right, -1 for left)
     * @param VELOCITY  the speed of the projectile
     */
    Projectile(Point startPos, String IMAGE_PATH, double direction, double VELOCITY) {
        super(IMAGE_PATH, startPos);
        this.direction = direction;
        this.VELOCITY = VELOCITY;
    }

    /**
     * Moves the projectile based on its velocity and direction, and renders it.
     */
    public void moveProjectile() {
        setX(getX() + VELOCITY * direction);
        distanceTravelled += VELOCITY;
        render();
    }

    /**
     * Checks if the projectile has traveled beyond its maximum distance.
     *
     * @return true if projectile traveled >= MAX_DIST, false otherwise
     */
    public boolean projectileDead() {
        return distanceTravelled >= MAX_DIST;
    }

    /**
     * Marks the projectile as removed by setting its direction beyond MAX_DIST.
     */
    public void remove() {
        direction = MAX_DIST;
    }
}
