import java.util.ArrayList;
import java.util.Iterator;

/**
 * Represents an intelligent monkey enemy that can shoot bananas
 * Inherits from Monkey and adds shooting behavior
 */
public class IntelligentMonkey extends Monkey {

    // === Fields ===
    private final double shootTime = 5.0;
    private ArrayList<Projectile> bananas = new ArrayList<>();
    private final double BULLET_SPEED = 1.8;

    // === Constructor ===

    /**
     * Constructs an IntelligentMonkey using the provided monkey property string
     *
     * @param monkeyProps The configuration string for the monkey
     */
    public IntelligentMonkey(String monkeyProps) {
        super(monkeyProps);
    }

    // === Behavior Methods ===

    /**
     * Updates the monkey's state including movement, gravity, and banana projectiles
     *
     * @param platforms The list of platforms in the game environment
     */
    public void update(ArrayList<Platform> platforms) {
        gravity(platforms);
        monkeyMovement(platforms);

        Iterator<Projectile> iteratorBanana = bananas.iterator();
        while (iteratorBanana.hasNext()) {
            Projectile banana = iteratorBanana.next();
            banana.moveProjectile();
            if (banana.projectileDead()) {
                iteratorBanana.remove();
            }
        }

        render();
    }

    /**
     * Causes the monkey to shoot bananas at regular intervals
     * Ends the game if a banana hits Mario
     *
     * @param mario     The Mario character
     * @param frame     Current frame count
     * @param maxFrame  Total frame count to calculate shoot timing
     */
    public void shoot(Mario mario, int frame, int maxFrame) {
        double time = (maxFrame - frame) / 60.0;

        if (time % shootTime == 0) {
            bananas.add(new Projectile(getPosition(), "res/banana.png", getDirectionInt(), BULLET_SPEED));
        }

        for (Projectile banana : bananas) {
            if (banana.detectCollision(mario)) {
                GameStateManager.setGameState(GameState.GAME_OVER);
            }
        }
    }

    // === Overridden Methods ===

    /**
     * Indicates this monkey is intelligent.
     *
     * @return true
     */
    @Override
    public boolean isIntelligent() {
        return true;
    }
}
