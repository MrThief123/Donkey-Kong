import bagel.Input;
import bagel.Keys;
import bagel.util.Point;
import bagel.util.Rectangle;

import java.util.ArrayList;
import java.util.Iterator;

public class Mario extends GameObject {
    private static final String IMAGE_PATH = "res/mario_right.png";

    private static final double MOVE_SPEED = 3.5;
    private static final double CLIMB_SPEED = 2;

    private boolean isJumping = false;

    private boolean isFacingRight = false;

    private int bullet = 0;

    private boolean jumpScore = false;

    private ArrayList<Projectile> bullets = new ArrayList<>();

    private enum weapon {
        NO,
        BLASTER,
        HAMMER
    }
    private weapon weaponHolding = weapon.NO;


    public Mario(Point startPos) {
        super(IMAGE_PATH, startPos);
        setYVelocity(0.2);
        setTERMINAL_VELOCITY(10);
        bullet = 0;

    }


    public void update(ArrayList<Platform> platforms, Input input, ArrayList<Ladder> ladders) {
        handleMovment(platforms, input, ladders);

        shoot(input);


        render();
    }

    public void updateBullet(ArrayList<Monkey> monkeys, ArrayList<Platform> platforms, Donkey donkey) {
        Iterator<Projectile> iteratorBullet = bullets.iterator();
        while (iteratorBullet.hasNext()) {

            Projectile bullet = iteratorBullet.next();

            bullet.moveProjectile();

            for (Monkey monkey : monkeys) {
                if (bullet.detectCollision(monkey)) {
                    monkey.setDead(true);
                    bullet.remove();
                }
            }

            for (Platform platform : platforms) {
                if (bullet.detectCollision(platform)) {
                    bullet.remove();
                }
            }

            if (bullet.detectCollision(donkey)) {
                donkey.reduceHealth();
                bullet.remove();
            }

            if (bullet.projectileDead()){
                iteratorBullet.remove();
            }
        }

    }

    public int getBullet(){
        return bullet;
    }

    private void handleMovment(ArrayList<Platform> platforms, Input input, ArrayList<Ladder> ladders) {
        handleHorizontalMovement(input);


        //collecting weapon

        boolean isOnLadder;
        isOnLadder = handleLadders(input, ladders);


        boolean wantsToJump = input.wasPressed(Keys.SPACE);

        if (!isOnLadder) {
            setYVelocity(getY_velocity() + getGRAVITY());
            setYVelocity(Math.min(getTERMINAL_VELOCITY(), getY_velocity()));
        }

        setY(getY() + getY_velocity());

        boolean onPlatform;
        onPlatform = handlePlatforms(platforms);


        handleJumping(onPlatform, wantsToJump);

        enforceBoundaries();
        updateSprite();
    }

    private void handleHorizontalMovement(Input input) {
        if (input.isDown(Keys.LEFT)) {
            setX(getX() - MOVE_SPEED);
            isFacingRight = false;
        } else if (input.isDown(Keys.RIGHT)) {
            setX(getX() + MOVE_SPEED);
            isFacingRight = true;
        }
    }

    private void updateSprite() {
        String direction = isFacingRight ? "right" : "left";
        String holding = "_"+weaponHolding.toString();

        if (holding.equals("_NO")) {
            holding = "";
        }
        setImage("res/" + "mario" + holding + "_" + direction + ".png");
    }

    public void shoot(Input input) {

        if (input.wasPressed(Keys.S) && bullet > 0) {
            bullet--;

            int dir = isFacingRight ? 1 : -1;
            String bulletImage = "res/bullet_" + (isFacingRight ? "right.png" : "left.png");

            bullets.add(new Projectile(getPosition(), bulletImage, dir, 3.8));
        }

    }

    private boolean handleLadders(Input input, ArrayList<Ladder> ladders) {
        boolean isOnLadder = false;
        for (Ladder ladder : ladders) {
            double ladderLeft  = ladder.getX() - (ladder.getWidth() / 2);
            double ladderRight = ladder.getX() + (ladder.getWidth() / 2);
            double marioRight  = getX() + (this.getWidth() / 2);
            double marioBottom = getY() + (this.getHeight() / 2);
            double ladderTop    = ladder.getY() - (ladder.getHeight() / 2);
            double ladderBottom = ladder.getY() + (ladder.getHeight() / 2);

            if (detectCollision(ladder)) {
                // Check horizontal overlap so Mario is truly on the ladder
                if (marioRight - this.getWidth() / 2 > ladderLeft && marioRight - this.getWidth() / 2 < ladderRight) {
                    isOnLadder = true;

                    // Stop Mario from sliding up when not moving**
                    if (!input.isDown(Keys.UP) && !input.isDown(Keys.DOWN)) {
                        setYVelocity(0);  // Prevent sliding inertia effect
                    }

                    // ----------- Climb UP -----------
                    if (input.isDown(Keys.UP)) {
                        setY(getY() - CLIMB_SPEED);
                        setYVelocity(0);
                    }

                    // ----------- Climb DOWN -----------
                    if (input.isDown(Keys.DOWN)) {
                        double nextY = getY() + CLIMB_SPEED;
                        double nextBottom = nextY + (this.getHeight() / 2);

                        if (marioBottom > ladderTop && nextBottom <= ladderBottom) {
                            setY(nextY);
                            setYVelocity(0);
                        } else if (marioBottom == ladderBottom) {
                            setYVelocity(0);
                        } else if (ladderBottom - marioBottom < CLIMB_SPEED) {
                            setY(getY() + ladderBottom - marioBottom);
                            setYVelocity(0);
                        }
                    }
                }
            } else if (marioBottom == ladderTop && input.isDown(Keys.DOWN) && (marioRight - this.getWidth() / 2 > ladderLeft && marioRight - this.getWidth() / 2  < ladderRight)) {
                double nextY = getY() + CLIMB_SPEED;
                setY(nextY);
                setYVelocity(0); // ignore gravity
            } else if (marioBottom == ladderBottom && input.isDown(Keys.DOWN) && (marioRight - this.getWidth() / 2 > ladderLeft && marioRight - this.getWidth() / 2  < ladderRight)) {
                setYVelocity(0); // ignore gravity
            }
        }
        return isOnLadder;
    }

    private boolean handlePlatforms(ArrayList<Platform> platforms) {
        boolean onPlatform = false;

        // We'll only snap Mario to a platform if he's moving downward (velocityY >= 0)
        // so we don't kill his jump in midair.
        if (getY_velocity() >= 0) {
            for (Platform platform : platforms) {
                Rectangle marioBounds    = this.getHitBox();
                Rectangle platformBounds = platform.getHitBox();

                if (detectCollision(platform)) {
                    double marioBottom = marioBounds.bottom();
                    double platformTop = platformBounds.top();

                    // If Mario's bottom is at or above the platform's top
                    // and not far below it (a small threshold based on velocity)
                    if (marioBottom <= platformTop + getY_velocity()) {
                        // Snap Mario so his bottom = the platform top
                        setY(platformTop - (getImage().getHeight() / 2));
                        setYVelocity(0);
                        isJumping = false;
                        onPlatform = true;
                        break; // We found a platform collision
                    }
                }
            }
        }
        return onPlatform;
    }

    /** Handles jumping if Mario is on a platform and jump is requested. */
    private void handleJumping(boolean onPlatform, boolean wantsToJump) {
        if (onPlatform && wantsToJump) {
            setYVelocity(-5);
            isJumping = true;
            jumpScore = true;
        }
        double bottomOfMario = getY() + (getImage().getHeight() / 2);
        if (bottomOfMario > ShadowDonkeyKong.getScreenHeight()) {
            setY(ShadowDonkeyKong.getScreenHeight() - (this.getHeight() / 2));
            setYVelocity(0);
            isJumping = false;
        }
    }

    /**
     * Enforces screen boundaries to prevent Mario from moving out of bounds.
     * Ensures Mario stays within the left, right, and bottom limits of the game window.
     */
    private void enforceBoundaries() {
        // Calculate half the width of the Mario image (used for centering and boundary checks)
        double halfW = this.getWidth() / 2;

        // Prevent Mario from moving beyond the left edge of the screen
        if (getX() < halfW) {
            setX(halfW);
        }

        // Prevent Mario from moving beyond the right edge of the screen
        double maxX = ShadowDonkeyKong.getScreenWidth() - halfW;
        if (getX() > maxX) {
            setX(maxX);
        }

        // Calculate Mario's bottom edge position
        double bottomOfMario = getY() + (this.getHeight() / 2);

        // Prevent Mario from falling below the bottom of the screen
        if (bottomOfMario > ShadowDonkeyKong.getScreenHeight()) {
            // Reposition Mario to stand on the bottom edge
            setY(ShadowDonkeyKong.getScreenHeight() - (this.getHeight() / 2));

            // Stop vertical movement and reset jumping state
            setYVelocity(0);
            isJumping = false;
        }
    }

    public String getWeapon(){
        return weaponHolding.toString();
    }

    public void pickBlaster(){
        bullet = 5;
        weaponHolding = weapon.BLASTER;
    }
    public void pickHammer(){
        weaponHolding = weapon.HAMMER;
        bullet = 0;
    }

    public void setJumpScore(boolean jumpScore) {
        this.jumpScore = jumpScore;
    }

    public boolean isJumpScore() {
        return jumpScore;
    }

}
