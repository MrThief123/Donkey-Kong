/**
 * Manages the current state of the game (e.g., title screen, running, game over).
 * Provides static methods to access and update the game state.
 */
public class GameStateManager {

    /** The current game state. Defaults to TITLE_SCREEN. */
    private static GameState currentState = GameState.TITLE_SCREEN;

    /**
     * Gets the current state of the game.
     *
     * @return The current {@link GameState}.
     */
    public static GameState getCurrentState() {
        return currentState;
    }

    /**
     * Sets a new state for the game.
     *
     * @param newState The new {@link GameState} to set.
     */
    public static void setGameState(GameState newState) {
        currentState = newState;
    }

    /**
     * Checks if the game is currently over.
     *
     * @return {@code true} if the game state is {@code GAME_OVER}, otherwise {@code false}.
     */
    public static boolean isGameOver() {
        return currentState == GameState.GAME_OVER;
    }

    /**
     * Checks if the game is currently running.
     *
     * @return {@code true} if the game state is {@code RUNNING}, otherwise {@code false}.
     */
    public static boolean isRunning() {
        return currentState == GameState.RUNNING;
    }

    /**
     * Checks if the game is currently showing the title screen.
     *
     * @return {@code true} if the game state is {@code TITLE_SCREEN}, otherwise {@code false}.
     */
    public static boolean isTitleScreen() {
        return currentState == GameState.TITLE_SCREEN;
    }
}
