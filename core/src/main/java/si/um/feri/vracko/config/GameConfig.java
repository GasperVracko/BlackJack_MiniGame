package si.um.feri.vracko.config;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;


import si.um.feri.vracko.assets.AssetDescriptors;
import si.um.feri.vracko.assets.RegionNames;

/**
 * Be careful which 'GameConfig' class you use in a specific examples. This class is 'public' because
 * of demonstration purposes. In this way, you can use it in all packages inside gameplay and also in
 * Desktop Launcher for this example. But because it is set to 'public' you can also access it from
 * other examples in different packages. Be careful which class/package you include inside an example.
 */
public class GameConfig {

    private static AssetManager assetManager;
    private static TextureAtlas gameplayAtlas;
    public static final float WIDTH = 900f; // pixels
    public static final float HEIGHT = 600f;    // pixels
    public static final float WORLD_WIDTH = 90f;    // world units
    public static final float WORLD_HEIGHT = 60f;   // world units
    /** How fast the UI grows in windows larger than WIDTH x HEIGHT: 0 = not at all, 1 = as fast as the window. */
    public static final float uiGrowth = 0.4f;
    public static final float xOffset = 15f; // Adjust this value as needed
    public static final float yOffset = 15f; // Adjust this value as needed

    public static float deckCardPositionX;
    public static float deckCardPositionY;
    public static final int deckVisibleCards = 7;
    public static final float deckCardOffset = 3f;

    public static float singleHandPosX;
    public static float firstHandPosX;
    public static float secondHandPosX;
    public static float cardPosY = 80f;

    public static float singleHandLabelPosX;
    public static float firstHandLabelPosX;
    public static float secondHandLabelPosX;

    public static float singleHandResultLabelPosX = GameConfig.WIDTH / 2;
    public static float singleHandResultLabelPosY = GameConfig.HEIGHT / 2;

    public static float firstHandResultLabelPosX;
    public static float secondHandResultLabelPosX;

    // Button sizes: menu screens, Back/Deal at the table, and Hit/Stand/Double/Split
    public static final float menuButtonWidth = 300f;
    public static final float menuBackButtonWidth = 140f;
    public static final float menuButtonHeight = 94f;
    public static final float menuButtonFontScale = 0.76f;
    public static final float settingsLabelWidth = 400f;
    public static final float settingsControlWidth = 330f;
    public static final float settingsRowHeight = 50f;
    public static final float leaderboardRowHeight = 42f;
    public static final int leaderboardVisibleRows = 8;
    public static final float tableButtonWidth = 114f;
    public static final float tableButtonHeight = 86f;
    public static final float tableButtonFontScale = 0.58f;
    public static final float decisionButtonWidth = 144f;
    public static final float decisionButtonHeight = 86f;
    public static final float decisionButtonFontScale = 0.56f;

    public static final float holeCardOffset = 25f;
    public static final float holeCardPeekOffset = 20f;
    public static final float holeCardRevealOffset = 50f;
    public static final float cardMoveTime = 0.5f;
    public static final float cardFlipTime = 0.35f;
    public static final float disabledButtonAlpha = 0.4f;

    public static final int smallestChipValue = 10;
    public static final float gameOverDelay = 1.5f;

    public static final float chipSize = 48f;
    public static final float chipStackOffset = 4f;
    public static final float firstBetPosX = 700f;
    public static final float secondBetPosX = 215f;
    public static final float betPosY = 110f;
    public static final float dealerChipsPosX = WIDTH / 2;
    public static final float dealerChipsPosY = HEIGHT - 100f;

    private GameConfig() {
    }

    public static void initAssets(AssetManager assetManager){
        GameConfig.assetManager = assetManager;
        GameConfig.gameplayAtlas = GameConfig.assetManager.get(AssetDescriptors.GAMEPLAY);
        Image deckCard = new Image(new TextureRegionDrawable(gameplayAtlas.findRegion(RegionNames.CARD_BACK)));
        GameConfig.deckCardPositionX = GameConfig.WIDTH - deckCard.getWidth() * 1.5f - 10;
        GameConfig.deckCardPositionY =  GameConfig.HEIGHT - deckCard.getHeight() * 1.5f - 20;
        GameConfig.singleHandPosX = GameConfig.WIDTH / 2 - deckCard.getWidth() * 1.5f / 2;
        GameConfig.firstHandPosX = singleHandPosX + deckCard.getWidth() * 2f ;
        GameConfig.secondHandPosX = singleHandPosX - deckCard.getWidth() * 2f;
        GameConfig.singleHandLabelPosX = singleHandPosX + deckCard.getWidth() * 1.5f / 2;
        GameConfig.firstHandLabelPosX = firstHandPosX + deckCard.getWidth() * 1.5f / 2;
        GameConfig.secondHandLabelPosX = secondHandPosX + deckCard.getWidth() * 1.5f / 2;
        GameConfig.firstHandResultLabelPosX = firstHandPosX + deckCard.getWidth() * 1.5f / 2;
        GameConfig.secondHandResultLabelPosX = secondHandPosX + deckCard.getWidth() * 1.5f / 2;

    }
}
