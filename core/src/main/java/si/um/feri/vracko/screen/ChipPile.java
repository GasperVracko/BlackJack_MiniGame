package si.um.feri.vracko.screen;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import java.util.ArrayList;

import si.um.feri.vracko.config.GameConfig;

/** The chips on the table for one bet. Purely visual: it never changes the bet or the chip total. */
class ChipPile {
    private static final float MOVE_TIME = 0.4f;
    private static final float FADE_TIME = 0.15f;
    private static final float CHIP_DELAY = 0.04f;
    private static final int MAX_DELAYED_CHIPS = 10;
    private static final int MAX_STACK_STEPS = 14;

    private final Stage stage;
    private final Actor chipTotal;
    private final float centerX;
    private final float centerY;
    private final ArrayList<Image> chips = new ArrayList<>();

    ChipPile(Stage stage, Actor chipTotal, float centerX, float centerY) {
        this.stage = stage;
        this.chipTotal = chipTotal;
        this.centerX = centerX;
        this.centerY = centerY;
    }

    /** A chip flies from the clicked chip button onto the pile. Once it lands, clicking it runs onClick. */
    void addFrom(Actor source, TextureRegion region, Runnable onClick) {
        Image chip = createChip(new Image(region), centerOf(source));
        chip.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onClick.run();
            }
        });
        // Not clickable in flight, so it never blocks the button it came from
        chip.addAction(Actions.sequence(moveToSlot(chips.size()), Actions.touchable(Touchable.enabled)));
        chips.add(chip);
    }

    /** The top chip flies back to the chip button it came from. */
    void returnTopChip(Actor target) {
        Image chip = chips.remove(chips.size() - 1);
        chip.clearActions();
        chip.setTouchable(Touchable.disabled);
        chip.addAction(leaveTo(centerOf(target)));
    }

    /** Matches another pile (or this one, for a double) with chips from the player's total. */
    void copyFrom(ChipPile other) {
        Vector2 start = centerOf(chipTotal);
        int count = other.chips.size();
        for (int i = 0; i < count; i++) {
            Image chip = createChip(new Image(other.chips.get(i).getDrawable()), start);
            chip.addAction(Actions.sequence(Actions.delay(delayFor(i)), moveToSlot(chips.size())));
            chips.add(chip);
        }
    }

    /** The dealer matches the pile, then everything goes to the player's total. */
    void win() {
        Vector2 total = centerOf(chipTotal);
        Vector2 dealer = new Vector2(GameConfig.dealerChipsPosX, GameConfig.dealerChipsPosY);
        int count = chips.size();
        for (int i = 0; i < count; i++) {
            Image payout = createChip(new Image(chips.get(i).getDrawable()), dealer);
            payout.addAction(Actions.sequence(
                Actions.delay(delayFor(i)),
                moveToSlot(count + i),
                Actions.delay(MOVE_TIME),
                leaveTo(total)
            ));
            settle(chips.get(i), delayFor(i) + MOVE_TIME * 2, total);
        }
        chips.clear();
    }

    /** The bet goes back to the player's total. */
    void push() {
        collectTo(centerOf(chipTotal));
    }

    /** The dealer takes the bet. */
    void lose() {
        collectTo(new Vector2(GameConfig.dealerChipsPosX, GameConfig.dealerChipsPosY));
    }

    private void collectTo(Vector2 target) {
        for (int i = 0; i < chips.size(); i++) {
            settle(chips.get(i), delayFor(i), target);
        }
        chips.clear();
    }

    private void settle(Image chip, float delay, Vector2 target) {
        chip.setTouchable(Touchable.disabled);
        // "after" lets a chip that is still flying to the pile land first
        chip.addAction(Actions.after(Actions.sequence(Actions.delay(delay), leaveTo(target))));
    }

    private Action leaveTo(Vector2 target) {
        return Actions.sequence(
            Actions.moveTo(target.x - GameConfig.chipSize / 2, target.y - GameConfig.chipSize / 2, MOVE_TIME, Interpolation.pow2),
            Actions.fadeOut(FADE_TIME),
            Actions.removeActor()
        );
    }

    private Action moveToSlot(int index) {
        return Actions.moveTo(
            centerX - GameConfig.chipSize / 2,
            centerY - GameConfig.chipSize / 2 + Math.min(index, MAX_STACK_STEPS) * GameConfig.chipStackOffset,
            MOVE_TIME,
            Interpolation.pow2Out
        );
    }

    private Image createChip(Image chip, Vector2 center) {
        chip.setSize(GameConfig.chipSize, GameConfig.chipSize);
        chip.setPosition(center.x - GameConfig.chipSize / 2, center.y - GameConfig.chipSize / 2);
        chip.setTouchable(Touchable.disabled);
        stage.addActor(chip);
        return chip;
    }

    private static float delayFor(int index) {
        return Math.min(index, MAX_DELAYED_CHIPS) * CHIP_DELAY;
    }

    private static Vector2 centerOf(Actor actor) {
        return actor.localToStageCoordinates(new Vector2(actor.getWidth() / 2, actor.getHeight() / 2));
    }
}
