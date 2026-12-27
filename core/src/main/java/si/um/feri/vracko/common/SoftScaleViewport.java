package si.um.feri.vracko.common;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.viewport.Viewport;

import si.um.feri.vracko.config.GameConfig;

/**
 * Fills the whole window without black bars, but lets the UI grow more slowly than the window.
 * The area from (0, 0) to (WIDTH, HEIGHT) is always visible in the middle of the screen. In a large window
 * there is extra space around it, so the left and bottom edges can be negative.
 */
public class SoftScaleViewport extends Viewport {

    public SoftScaleViewport() {
        setCamera(new OrthographicCamera());
        setWorldSize(GameConfig.WIDTH, GameConfig.HEIGHT);
    }

    @Override
    public void update(int screenWidth, int screenHeight, boolean centerCamera) {
        if (screenWidth <= 0 || screenHeight <= 0) {
            return; // minimized window
        }
        float fitScale = Math.min(screenWidth / GameConfig.WIDTH, screenHeight / GameConfig.HEIGHT);
        float scale = fitScale <= 1f ? fitScale : 1f + (fitScale - 1f) * GameConfig.uiGrowth;

        setWorldSize(screenWidth / scale, screenHeight / scale);
        setScreenBounds(0, 0, screenWidth, screenHeight);
        getCamera().position.set(GameConfig.WIDTH / 2, GameConfig.HEIGHT / 2, 0);
        apply(false);
    }

    public float getLeft() {
        return (GameConfig.WIDTH - getWorldWidth()) / 2;
    }

    public float getRight() {
        return getLeft() + getWorldWidth();
    }

    public float getBottom() {
        return (GameConfig.HEIGHT - getWorldHeight()) / 2;
    }

    public float getTop() {
        return getBottom() + getWorldHeight();
    }

    /** Stretches the actor over the whole window. */
    public void fill(Actor actor) {
        actor.setBounds(getLeft(), getBottom(), getWorldWidth(), getWorldHeight());
    }
}
