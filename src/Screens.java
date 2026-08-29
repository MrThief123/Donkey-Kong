import bagel.Font;

import java.util.Properties;

public class Screens {

    private final Properties GAME_PROPS;

    private final int titleFontSize;
    private final String homeTitle;
    private final int homeTitleY;

    private final int homePromptSize;
    private final String homePrompt;
    private final int homePromptY;

    private final int gameEndSize;
    private final int gameEndY;

    private final int gameScoreSize;

    private final String winText;
    private final String loseText;
    private final String scoreText;
    private final String continueText;

    private final int windowHeight = (int) ShadowDonkeyKong.getScreenHeight();
    private final int windowWidth = (int) ShadowDonkeyKong.getScreenWidth();

    public Screens(Properties GAME_PROPS, Properties MESSAGE_PROPS) {
        this.GAME_PROPS = GAME_PROPS;

        homeTitle = MESSAGE_PROPS.getProperty("home.title");
        homePrompt = MESSAGE_PROPS.getProperty("home.prompt");

        titleFontSize = Integer.parseInt(GAME_PROPS.getProperty("home.title.fontSize"));
        homePromptSize = Integer.parseInt(GAME_PROPS.getProperty("home.prompt.fontSize"));

        homeTitleY = Integer.parseInt(GAME_PROPS.getProperty("home.title.y"));
        homePromptY = Integer.parseInt(GAME_PROPS.getProperty("home.prompt.y"));

        gameEndSize = Integer.parseInt(GAME_PROPS.getProperty("gameEnd.status.fontSize"));
        gameEndY = Integer.parseInt(GAME_PROPS.getProperty("gameEnd.status.y"));

        gameScoreSize = Integer.parseInt(GAME_PROPS.getProperty("gameEnd.scores.fontSize"));

        winText = MESSAGE_PROPS.getProperty("gameEnd.won");
        loseText = MESSAGE_PROPS.getProperty("gameEnd.lost");
        scoreText = MESSAGE_PROPS.getProperty("gameEnd.score");
        continueText = MESSAGE_PROPS.getProperty("gameEnd.continue");

    }

    public void startScreen() {
        drawCenteredText(homeTitle, titleFontSize, homeTitleY);
        drawCenteredText(homePrompt, homePromptSize, homePromptY);
    }

    public void endScreen(boolean gameWin, int score) {
        if (gameWin){
            drawCenteredText(winText, gameEndSize, gameEndY);
        } else {
            drawCenteredText(loseText, gameEndSize, gameEndY);
        }

        drawCenteredText(scoreText + " " + score, gameScoreSize,gameEndY + 60);

        drawCenteredText(continueText, gameScoreSize, windowHeight-100);
    }



    // helper function to draw centered text
    private void drawCenteredText(String text, int fontSize, int y) {
        Font font = new Font(GAME_PROPS.getProperty("font"), fontSize);
        int windowWidth = Integer.parseInt(GAME_PROPS.getProperty("window.width"));
        int x = (windowWidth - (int) font.getWidth(text)) / 2;
        font.drawString(text, x, y);
    }
}
