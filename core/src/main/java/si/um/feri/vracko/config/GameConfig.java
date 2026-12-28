package si.um.feri.vracko.config;

import com.badlogic.gdx.graphics.Color;

/** Sizes, positions and timings of the UI, in world units, and colors used in several places. */
public class GameConfig {

    public static final Color gold = new Color(1f, 0.82f, 0.25f, 1f);

    public static final float WIDTH = 900f;
    public static final float HEIGHT = 600f;
    /** How fast the UI grows in windows larger than WIDTH x HEIGHT: 0 = not at all, 1 = as fast as the window. */
    public static final float uiGrowth = 0.4f;
    /** Card images are square, with empty space around the card itself. */
    public static final float cardSize = 96f;
    /** How far each card in a hand is shifted from the one before it. */
    public static final float xOffset = 15f;
    public static final float yOffset = 15f;

    public static final float deckCardPositionX = WIDTH - cardSize - 10;
    public static final float deckCardPositionY = HEIGHT - cardSize - 20;
    public static final int deckVisibleCards = 7;
    public static final float deckCardOffset = 3f;
    /** A new deck is shuffled before a round when fewer cards than this are left. */
    public static final int reshuffleBelow = 20;

    public static final float singleHandPosX = (WIDTH - cardSize) / 2;
    /** How far each hand of a split moves away from the middle. */
    public static final float splitHandDistance = 128f;
    /** After a split, the first hand is on the right. */
    public static final float firstHandPosX = singleHandPosX + splitHandDistance;
    public static final float secondHandPosX = singleHandPosX - splitHandDistance;
    public static final float cardPosY = 80f;
    public static final float messagePosY = HEIGHT / 2 + 15;

    public static final float titleFontScale = 1.8f;
    public static final float menuButtonWidth = 300f;
    public static final float menuBackButtonWidth = 140f;
    public static final float menuButtonHeight = 94f;
    public static final float menuButtonFontScale = 0.76f;
    public static final float menuButtonSpacing = 15f;
    public static final float settingsLabelWidth = 400f;
    public static final float settingsControlWidth = 330f;
    public static final float settingsRowHeight = 50f;
    public static final float leaderboardRowHeight = 42f;
    public static final int leaderboardVisibleRows = 8;
    public static final float tableButtonWidth = 114f;
    public static final float tableButtonHeight = 86f;
    public static final float tableButtonFontScale = 0.58f;
    public static final float tablePadding = 5f;
    public static final float tableBottomPadding = 15f;
    public static final float chipButtonSize = 62f;
    public static final float chipLabelFontScale = 0.65f;
    public static final float rebetFontScale = 0.5f;
    public static final float decisionButtonWidth = 144f;
    public static final float decisionButtonHeight = 86f;
    public static final float decisionButtonFontScale = 0.56f;

    public static final float holeCardOffset = 25f;
    public static final float holeCardPeekOffset = 20f;
    public static final float holeCardRevealOffset = 50f;
    public static final float cardMoveTime = 0.5f;
    public static final float splitTime = 0.8f;
    public static final float cardFlipTime = 0.35f;
    /** Extra time after the starting cards, so the last one has surely landed and flipped. */
    public static final float cardSettleTime = 0.05f;
    public static final float dealerDrawDelay = 0.2f;
    public static final float disabledButtonAlpha = 0.4f;

    public static final float gameOverDelay = 1.5f;

    public static final float chipSize = 48f;
    public static final float chipStackOffset = 4f;
    public static final float firstBetPosX = 700f;
    public static final float secondBetPosX = 215f;
    /** High enough that the first pile stays clear of the Rebet button. */
    public static final float betPosY = 150f;
    public static final float dealerChipsPosX = WIDTH / 2;
    public static final float dealerChipsPosY = HEIGHT - 100f;

    private GameConfig() {
    }
}
