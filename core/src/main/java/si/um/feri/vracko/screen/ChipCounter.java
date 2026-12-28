package si.um.feri.vracko.screen;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

/** Shows the player's chips. Purely visual: the real amount is kept by the game screen. */
class ChipCounter extends Label {
    private static final float COUNT_TIME = 0.6f;

    private int shown;

    ChipCounter(int chips, Skin skin) {
        super("", skin);
        set(chips);
    }

    void set(int chips) {
        clearActions();
        display(chips);
    }

    /** Counts up to the amount after a delay, for example once the won chips arrive. */
    void countTo(int chips, float delay) {
        clearActions();
        int from = shown;
        addAction(Actions.sequence(Actions.delay(delay), new TemporalAction(COUNT_TIME, Interpolation.pow2Out) {
            @Override
            protected void update(float percent) {
                display(MathUtils.round(MathUtils.lerp(from, chips, percent)));
            }
        }));
    }

    private void display(int chips) {
        shown = chips;
        setText("Chips: " + chips);
    }
}
