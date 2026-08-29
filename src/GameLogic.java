import bagel.Font;
import bagel.Input;
import bagel.util.Point;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Properties;
import java.util.function.Function;

/**
 * Main class responsible for managing game state, logic, and updates.
 */
public class GameLogic {

    // === Game Configuration ===
    private final Properties GAME_PROPS;

    // === Game Entities ===
    private final ArrayList<Platform> platforms = new ArrayList<>();
    private final ArrayList<Ladder> ladders = new ArrayList<>();
    private final ArrayList<Barrel> barrels = new ArrayList<>();
    private final ArrayList<Monkey> monkeys = new ArrayList<>();
    private final ArrayList<GameObject> weapons = new ArrayList<>();

    private Mario mario;
    private Donkey donkey;

    // === Game State Tracking ===
    private static int frame = 0;
    private static int MAXFRAME;
    private int score = 0;
    private int timeLeft = 0;
    private boolean gameWin = false;
    private int level;

    // === Scoring Constants ===
    private final int barrelJumpPoint = 30;
    private final int attackPoint = 100;

    // === UI Elements ===
    private final Font text;
    private final Point gamePlayStats;
    private final Point donkeyStats;

    /**
     * Constructs a GameLogic instance using game properties.
     *
     * @param GAME_PROPS Properties object containing game configuration.
     */
    public GameLogic(Properties GAME_PROPS) {
        this.GAME_PROPS = GAME_PROPS;
        this.text = new Font(
                GAME_PROPS.getProperty("font"),
                Integer.parseInt(GAME_PROPS.getProperty("gamePlay.score.fontSize"))
        );

        int scoreX = Integer.parseInt(GAME_PROPS.getProperty("gamePlay.score.x"));
        int scoreY = Integer.parseInt(GAME_PROPS.getProperty("gamePlay.score.y"));
        gamePlayStats = new Point(scoreX, scoreY);

        int donkeyX = Integer.parseInt(GAME_PROPS.getProperty("gamePlay.donkeyhealth.coords").split(",")[1]);
        int donkeyY = Integer.parseInt(GAME_PROPS.getProperty("gamePlay.donkeyhealth.coords").split(",")[0]);
        donkeyStats = new Point(donkeyX, donkeyY);
    }

    /**
     * Starts the game at the specified level.
     *
     * @param level Level number to start.
     */
    public void startGame(int level) {
        clearAll();
        this.level = level;

        initPlatforms(level);
        initEntities(barrels, "barrel", level, Barrel::new);
        initEntities(ladders, "ladder", level, Ladder::new);
        initEntities(weapons, "blaster", level, Blaster::new);
        initEntities(weapons, "hammer", level, Hammer::new);
        initMonkey(level);

        donkey = initSingleEntity("donkey", level, Donkey::new);
        mario = initSingleEntity("mario", level, Mario::new);

        MAXFRAME = Integer.parseInt(GAME_PROPS.getProperty("gamePlay.maxFrames"));
    }

    /**
     * Updates the game state for each frame.
     *
     * @param input Input object containing user input.
     */
    public void update(Input input) {
        frame++;

        ArrayList<Enemy> enemies = new ArrayList<>();
        enemies.addAll(barrels);
        enemies.addAll(monkeys);
        enemies.add(donkey);

        // update all inanimate objects
        platforms.forEach(Platform::render);
        ladders.forEach(ladder -> {
            ladder.update(platforms);
            ladder.align(platforms);
        });

        // Barrel jump and scoring
        for (Barrel barrel : barrels) {
            if (barrel.shouldScoreJump(mario)) {
                score += barrelJumpPoint;
                mario.setJumpScore(false);
            }
        }

        // Enemy updates
        Iterator<Enemy> enemyIterator = enemies.iterator();
        while (enemyIterator.hasNext()) {
            Enemy enemy = enemyIterator.next();

            // update enemy position and detect if collides with mario
            enemy.update(platforms);
            enemy.marioCollison(mario);

            if (enemy.isIntelligent()) {
                enemy.shoot(mario, frame, MAXFRAME);
            }

            handleEnemyDeath(enemy, enemyIterator);
        }

        // check if you can pick up any weapons
        Iterator<GameObject> weaponIterator = weapons.iterator();
        while (weaponIterator.hasNext()) {
            GameObject weapon = weaponIterator.next();
            weapon.update();
            handleWeaponEquip(weapon, weaponIterator);
        }

        // Mario updates
        mario.update(platforms, input, ladders);
        mario.updateBullet(monkeys, platforms, donkey);

        // Display game stats
        showStats();

        // max game time reached
        if (frame == MAXFRAME) {
            GameStateManager.setGameState(GameState.GAME_OVER);
        }
    }

    /**
     * Removes a dead enemy from the game and updates the score.
     *
     * @param enemy          The enemy to check and remove.
     * @param enemyIterator  Iterator to safely remove the enemy from the list.
     */
    private void handleEnemyDeath(Enemy enemy, Iterator<Enemy> enemyIterator) {
        if (enemy.isDead()) {
            enemyIterator.remove();
            if (enemy instanceof Barrel) {
                barrels.remove(enemy);
            } else if (enemy instanceof Monkey) {
                monkeys.remove(enemy);
            } else if (enemy instanceof Donkey) {
                handleGameWin();
            }
            score += attackPoint;
        }
    }


    /**
     * Gives Mario a weapon if he collides with it, then removes the weapon.
     *
     * @param weapon   The weapon to check.
     * @param iterator Iterator to remove the weapon safely.
     */
    private void handleWeaponEquip(GameObject weapon, Iterator<GameObject> iterator) {
        if (weapon.detectCollision(mario)) {
            if (weapon instanceof Blaster) {
                mario.pickBlaster();
            } else {
                mario.pickHammer();
            }
            iterator.remove();
        }
    }


    /**
     * Handles actions and transitions after Donkey is defeated.
     */
    private void handleGameWin() {
        GameStateManager.setGameState(GameState.GAME_OVER);
        gameWin = true;

        if (level == 1) {
            gameWin = false;
            GameStateManager.setGameState(GameState.RUNNING);
            int tempScore = score;
            startGame(2);
            score = tempScore;
        }
    }

    /**
     * Displays current game stats on the screen.
     */
    private void showStats() {
        timeLeft = (MAXFRAME - frame) / 60;

        text.drawString("SCORE " + score, gamePlayStats.x, gamePlayStats.y);
        text.drawString("TIME LEFT " + timeLeft, gamePlayStats.x, gamePlayStats.y + 30);
        text.drawString("Donkey Health " + donkey.getHealth(), donkeyStats.x, donkeyStats.y);
        text.drawString("Bullet " + mario.getBullet(), donkeyStats.x, donkeyStats.y + 30);
    }

    /**
     * Initializes platforms based on level data.
     */
    private void initPlatforms(int level) {
        String[] parts = GAME_PROPS.getProperty("platforms.level" + level).split(";");
        for (String part : parts) {
            platforms.add(new Platform(toPoint(part)));
        }
    }

    /**
     * Initializes monkeys based on level data.
     */
    private void initMonkey(int level) {
        if (level == 1) return;

        int normalCount = Integer.parseInt(GAME_PROPS.getProperty("normalMonkey.level2.count"));
        for (int i = 0; i < normalCount; i++) {
            String parts = GAME_PROPS.getProperty("normalMonkey.level" + level + "." + (i + 1));
            monkeys.add(new NormalMonkey(parts));
        }

        int intelligentCount = Integer.parseInt(GAME_PROPS.getProperty("intelligentMonkey.level2.count"));
        for (int i = 0; i < intelligentCount; i++) {
            String parts = GAME_PROPS.getProperty("intelligentMonkey.level" + level + "." + (i + 1));
            monkeys.add(new IntelligentMonkey(parts));
        }
    }

    /**
     * Generic method to initialize a list of game entities.
     */
    private <T> void initEntities(ArrayList<T> list, String type, int level, Function<Point, T> constructor) {
        String prefix = type + ".level" + level;
        String countStr = GAME_PROPS.getProperty(prefix + ".count");

        if (countStr == null) {
            System.err.println("Missing property: " + prefix + ".count");
            return;
        }

        int count = Integer.parseInt(countStr);
        for (int i = 0; i < count; i++) {
            Point p = toPoint(GAME_PROPS.getProperty(prefix + "." + (i + 1)));
            list.add(constructor.apply(p));
        }
    }

    /**
     * Clears all game objects and resets frame and score.
     */
    private void clearAll() {
        barrels.clear();
        monkeys.clear();
        weapons.clear();
        ladders.clear();
        platforms.clear();
        frame = 0;
        score = 0;
        gameWin = false;
    }

    /**
     * Returns final score, including bonus if game was won.
     */
    public int getScore() {
        return gameWin ? score + timeLeft * 3 : 0;
    }

    /**
     * Checks if the game was won.
     */
    public boolean isGameWin() {
        return gameWin;
    }

    /**
     * Helper function Converts a comma-separated string into a Point object.
     */
    public static Point toPoint(String str) {
        String[] split = str.split(",");
        return new Point(Double.parseDouble(split[0]), Double.parseDouble(split[1]));
    }

    /**
     * Initializes a single game entity from configuration.
     */
    private <T> T initSingleEntity(String type, int level, Function<Point, T> constructor) {
        return constructor.apply(getPoint(type, level));
    }

    /**
     * Retrieves a Point from properties file for an entity.
     */
    private Point getPoint(String entity, int level) {
        String coor = GAME_PROPS.getProperty(entity + ".level" + level);
        double x = Double.parseDouble(coor.split(",")[0]);
        double y = Double.parseDouble(coor.split(",")[1]);
        return new Point(x, y);
    }
}
