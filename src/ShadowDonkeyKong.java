import bagel.*;
import bagel.util.Point;

import java.util.Properties;

/**
 * The main class for the Shadow Donkey Kong game.
 * This class extends {@code AbstractGame} and is responsible for managing game initialization,
 * updates, rendering, and handling user input.
 *
 * It sets up the game world, initializes characters, platforms, ladders, and other game objects,
 * and runs the game loop to ensure smooth gameplay.
 */
public class ShadowDonkeyKong extends AbstractGame {

    public static Properties GAME_PROPS;
    private final Properties MESSAGE_PROPS;

    private final int windowWidth;
    private final int windowHeight;

    private final Screens SCREENS;
    private final GameObject BACKGROUND;
    private final GameLogic gameLogic;

    private static final String BACKGROUND_PATH = "res/background.png";

    public static double screenWidth;
    public static double screenHeight;

    /**
     * Constructs the main game class by initializing screen size, game logic, and visual elements.
     *
     * @param gameProps    Configuration properties for game settings.
     * @param messageProps Configuration properties for in-game messages and labels.
     */
    public ShadowDonkeyKong(Properties gameProps, Properties messageProps) {
        super(Integer.parseInt(gameProps.getProperty("window.width")),
                Integer.parseInt(gameProps.getProperty("window.height")),
                messageProps.getProperty("home.title"));

        screenWidth = Integer.parseInt(gameProps.getProperty("window.width"));
        screenHeight = Integer.parseInt(gameProps.getProperty("window.height"));

        GAME_PROPS = gameProps;
        MESSAGE_PROPS = messageProps;

        gameLogic = new GameLogic(GAME_PROPS);

        windowWidth = Integer.parseInt(gameProps.getProperty("window.width"));
        windowHeight = Integer.parseInt(gameProps.getProperty("window.height"));

        SCREENS = new Screens(gameProps, messageProps);
        BACKGROUND = new GameObject(BACKGROUND_PATH, new Point(windowWidth / 2.0, windowHeight / 2.0));
    }

    /**
     * The main update loop for the game.
     * Handles rendering and transitioning between game states.
     *
     * @param input The current mouse/keyboard input.
     */
    @Override
    protected void update(Input input) {
        if (input.wasPressed(Keys.ESCAPE)) {
            Window.close();
        }

        // class to handle and check current game state
        GameState gameState = GameStateManager.getCurrentState();
        BACKGROUND.render();

        switch (gameState) {
            case RUNNING:
                gameLogic.update(input);
                break;
            case TITLE_SCREEN:
                startScreen(input);
                break;
            case GAME_OVER:
                endScreen(input);
                break;
        }
    }

    /**
     * Displays and handles input on the start (title) screen.
     *
     * @param input The current input from the player.
     */
    public void startScreen(Input input) {
        SCREENS.startScreen();
        if (input.wasPressed(Keys.ENTER)) {
            GameStateManager.setGameState(GameState.RUNNING);
            gameLogic.startGame(1);
        }
        if (input.wasPressed(Keys.NUM_2)) {
            GameStateManager.setGameState(GameState.RUNNING);
            gameLogic.startGame(2);
        }
    }

    /**
     * Displays and handles input on the end (game over) screen.
     *
     * @param input The current input from the player.
     */
    public void endScreen(Input input) {
        SCREENS.endScreen(gameLogic.isGameWin(), gameLogic.getScore());
        if (input.wasPressed(Keys.SPACE)) {
            GameStateManager.setGameState(GameState.TITLE_SCREEN);
        }
    }

    /**
     * Retrieves the width of the game screen.
     *
     * @return The screen width in pixels.
     */
    public static double getScreenWidth() {
        return screenWidth;
    }

    /**
     * Retrieves the height of the game screen.
     *
     * @return The screen height in pixels.
     */
    public static double getScreenHeight() {
        return screenHeight;
    }

    /**
     * The main entry point of the Shadow Donkey Kong game.
     * Loads configuration files and starts the game loop.
     *
     * @param args Command-line arguments (not used in this game).
     */
    public static void main(String[] args) {
        Properties gameProps = IOUtils.readPropertiesFile("res/app.properties");
        Properties messageProps = IOUtils.readPropertiesFile("res/message.properties");
        ShadowDonkeyKong game = new ShadowDonkeyKong(gameProps, messageProps);
        game.run();
    }
}
