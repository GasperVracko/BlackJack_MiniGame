package si.um.feri.vracko;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Logger;

import si.um.feri.vracko.assets.AssetDescriptors;
import si.um.feri.vracko.common.GameManager;
import si.um.feri.vracko.screen.IntroScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class BlackJackMiniGame extends Game {
    private AssetManager assetManager;
    private SpriteBatch batch;
    public Music menuMusic;
    public Music gameMusic;
    private Sound drawCardSound;
    private Sound chipSound;
    private float volume;

    @Override
    public void create() {
        Gdx.app.setLogLevel(Application.LOG_DEBUG);

        assetManager = new AssetManager();
        assetManager.getLogger().setLevel(Logger.DEBUG);

        assetManager.load(AssetDescriptors.UI_SKIN);
        assetManager.load(AssetDescriptors.GAMEPLAY);
        assetManager.load(AssetDescriptors.DRAW_CARD_SOUND);
        assetManager.load(AssetDescriptors.CHIP_SOUND);
        assetManager.load(AssetDescriptors.MENU_MUSIC);
        assetManager.load(AssetDescriptors.GAME_MUSIC);
        assetManager.finishLoading();   // blocks until all assets are loaded

        drawCardSound = assetManager.get(AssetDescriptors.DRAW_CARD_SOUND);
        chipSound = assetManager.get(AssetDescriptors.CHIP_SOUND);
        menuMusic = assetManager.get(AssetDescriptors.MENU_MUSIC);
        menuMusic.setLooping(true);
        gameMusic = assetManager.get(AssetDescriptors.GAME_MUSIC);
        gameMusic.setLooping(true);
        setVolume(GameManager.INSTANCE.getVolume());

        batch = new SpriteBatch();
        setScreen(new IntroScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose(); // hides the current screen, which saves the wins of a game in progress
        assetManager.dispose();
        batch.dispose();
    }

    /** Sets the volume of the music and the sound effects, in percent. */
    public void setVolume(int percent) {
        volume = percent / 100f;
        menuMusic.setVolume(volume);
        gameMusic.setVolume(volume);
    }

    public void playMenuMusic() {
        playMusic(menuMusic);
    }

    public void playGameMusic() {
        playMusic(gameMusic);
    }

    public void stopMusic() {
        menuMusic.stop();
        gameMusic.stop();
    }

    private void playMusic(Music music) {
        if (GameManager.MUSIC_ENABLED) {
            // Paused, not stopped, so each song continues where it left off
            (music == menuMusic ? gameMusic : menuMusic).pause();
            music.play();
        }
    }

    public void playChipSound() {
        playSound(chipSound);
    }

    public void playCardSound() {
        playSound(drawCardSound);
    }

    private void playSound(Sound sound) {
        if (GameManager.SOUND_EFFECTS_ENABLED) {
            sound.play(volume);
        }
    }

    public AssetManager getAssetManager() {
        return assetManager;
    }

    public SpriteBatch getBatch() {
        return batch;
    }
}
