import bagel.Image;
import bagel.util.Point;
import bagel.util.Rectangle;

import java.util.ArrayList;

import static java.lang.Math.min;

/**
 * Represents a general object in the game world, with position,
 * image, hitbox, gravity, and collision functionality.
 */
public class GameObject {
    private Image image;
    private Point position;
    private Rectangle hitBox;

    private double y_velocity = 0;
    private double GRAVITY = 0.2;
    private int TERMINAL_VELOCITY = 5;

    public GameObject() {}

    /**
     * Constructs a GameObject with an image and starting position.
     *
     * @param imagePath Path to the image file.
     * @param startPos  Initial position of the object.
     */
    public GameObject(String imagePath, Point startPos) {
        this.image = new Image(imagePath);
        setPosition(startPos);
    }

    /**
     * Applies gravity and renders the object (used for physics-affected objects).
     *
     * @param platforms List of platforms to check for collision.
     */
    public void update(ArrayList<Platform> platforms) {
        gravity(platforms);
        render();
    }

    /**
     * Renders the object (used for static objects).
     */
    public void update() {
        render();
    }

    /**
     * Draws the object on the screen.
     */
    public void render() {
        image.draw(position.x, position.y);
    }

    /**
     * Applies gravity to the object and resolves collisions with platforms.
     *
     * @param platforms List of platforms to check for collision.
     */
    public void gravity(ArrayList<Platform> platforms) {
        y_velocity = min(y_velocity + GRAVITY, TERMINAL_VELOCITY);
        Point newPos = new Point(position.x, position.y + y_velocity);

        // stop phasing through platform
        for (Platform platform : platforms) {
            if (image.getBoundingBoxAt(newPos).intersects(platform.getHitBox())) {
                double y = platform.getHitBox().top() - (this.getHeight() / 2);
                newPos = new Point(newPos.x, y);
                setPosition(newPos);
                setYVelocity(0);
                return;
            }
        }
        setPosition(newPos);
    }

    /**
     * Moves the object upwards to align with a platform if intersecting.
     *
     * @param platforms Array of platforms.
     */
    public void platform_align(Platform[] platforms) {
        Point newPos = new Point(position.x, position.y);

        for (Platform platform : platforms) {
            if (hitBox.intersects(platform.getHitBox())) {
                double yCoor = (platform.getPosition().y - platform.getImage().getHeight() / 2)
                        - (image.getHeight() / 2);
                newPos = new Point(newPos.x, yCoor);
                setPosition(newPos);
                break;
            }
        }
        setPosition(newPos);
    }

    /**
     * Checks for collision with another GameObject.
     *
     * @param object The other object to check against.
     * @return true if the two objects intersect, false otherwise.
     */
    public boolean detectCollision(GameObject object) {
        return this.hitBox.intersects(object.getHitBox());
    }

    // ----------------- Getters and Setters ------------------

    /**
     * Gets the current hitbox of the object.
     *
     * @return The object's hitbox.
     */
    public Rectangle getHitBox() {
        return hitBox;
    }

    /**
     * Gets the current vertical velocity.
     *
     * @return The y-axis velocity.
     */
    public double getY_velocity() {
        return y_velocity;
    }

    /**
     * Sets the vertical velocity.
     *
     * @param yVelocity New y-axis velocity.
     */
    public void setYVelocity(double yVelocity) {
        this.y_velocity = yVelocity;
    }

    /**
     * Gets the gravity affecting the object.
     *
     * @return The gravity value.
     */
    public double getGRAVITY() {
        return GRAVITY;
    }

    /**
     * Sets the gravity affecting the object.
     *
     * @param gravity New gravity value.
     */
    public void setGravity(double gravity) {
        this.GRAVITY = gravity;
    }

    /**
     * Gets the terminal (maximum) fall speed.
     *
     * @return The terminal velocity.
     */
    public int getTERMINAL_VELOCITY() {
        return TERMINAL_VELOCITY;
    }

    /**
     * Sets the terminal velocity (maximum fall speed).
     *
     * @param TERMINAL_VELOCITY New terminal velocity.
     */
    public void setTERMINAL_VELOCITY(int TERMINAL_VELOCITY) {
        this.TERMINAL_VELOCITY = TERMINAL_VELOCITY;
    }

    /**
     * Sets the image for the object.
     *
     * @param imagePath Path to the image.
     */
    public void setImage(String imagePath) {
        this.image = new Image(imagePath);
    }

    /**
     * Gets the image of the object.
     *
     * @return The Image object.
     */
    public Image getImage() {
        return image;
    }

    /**
     * Gets the current position of the object.
     *
     * @return The object's position.
     */
    public Point getPosition() {
        return position;
    }

    /**
     * Sets the position of the object and updates its hitbox.
     *
     * @param position New position.
     */
    public void setPosition(Point position) {
        this.position = position;
        this.hitBox = image.getBoundingBoxAt(position);
    }

    /**
     * Gets the x-coordinate of the object's position.
     *
     * @return The x value.
     */
    public double getX() {
        return position.x;
    }

    /**
     * Sets the x-coordinate of the object's position.
     *
     * @param x New x value.
     */
    public void setX(double x) {
        setPosition(new Point(x, position.y));
    }

    /**
     * Gets the y-coordinate of the object's position.
     *
     * @return The y value.
     */
    public double getY() {
        return position.y;
    }

    /**
     * Sets the y-coordinate of the object's position.
     *
     * @param y New y value.
     */
    public void setY(double y) {
        setPosition(new Point(position.x, y));
    }

    /**
     * Gets the width of the object's image.
     *
     * @return Width in pixels.
     */
    public double getWidth() {
        return image.getWidth();
    }

    /**
     * Gets the height of the object's image.
     *
     * @return Height in pixels.
     */
    public double getHeight() {
        return image.getHeight();
    }

    /**
     * Gets the top edge y-coordinate of the object's hitbox.
     *
     * @return Top y value.
     */
    public double getTop() {
        return this.getHitBox().top();
    }

    /**
     * Gets the left edge x-coordinate of the object's hitbox.
     *
     * @return Left x value.
     */
    public double getLeft() {
        return this.getHitBox().left();
    }

    /**
     * Gets the right edge x-coordinate of the object's hitbox.
     *
     * @return Right x value.
     */
    public double getRight() {
        return this.getHitBox().right();
    }
}
