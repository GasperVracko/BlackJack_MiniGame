package si.um.feri.vracko.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;

/** A line of text centered on a point, which can pop in. */
class MessageView extends Container<Label> {
    private static final float POP_START_SCALE = 0.2f;
    private static final float POP_PEAK_SCALE = 1.35f;
    private static final float GROW_TIME = 0.2f;
    private static final float SETTLE_TIME = 0.15f;

    MessageView(Skin skin) {
        super(new Label("", skin));
        setTransform(true); // needed for scaling
        setTouchable(Touchable.disabled);
    }

    void show(String text, float centerX, float centerY, Color color) {
        clearActions();
        getActor().setText(text);
        getActor().setColor(color);
        pack();
        setPosition(centerX, centerY, Align.center);
        setOrigin(Align.center);
        setScale(1f);
        toFront();
    }

    void pop(String text, float centerX, float centerY, Color color) {
        show(text, centerX, centerY, color);
        setScale(POP_START_SCALE);
        addAction(Actions.sequence(
            Actions.scaleTo(POP_PEAK_SCALE, POP_PEAK_SCALE, GROW_TIME, Interpolation.pow2Out),
            Actions.scaleTo(1f, 1f, SETTLE_TIME, Interpolation.pow2)
        ));
    }

    void hide() {
        clearActions();
        getActor().setText("");
    }
}
