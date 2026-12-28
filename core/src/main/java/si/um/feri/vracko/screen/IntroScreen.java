package si.um.feri.vracko.screen;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.utils.Align;

import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.assets.RegionNames;
import si.um.feri.vracko.config.GameConfig;

public class IntroScreen extends BaseScreen {
    public static final float INTRO_DURATION_IN_SEC = 2.4f;
    private static final float CARD_SCALE = 2.5f;
    private static final float MOVE_TIME = 0.8f;
    private static final float DROP_TIME = 0.6f;
    /** How far the cards fly apart and up while they spin. */
    private static final float SPREAD_X = 200f;
    private static final float SPREAD_Y = 150f;
    private static final float FULL_TURN = 360f;

    private float duration = 0f;

    public IntroScreen(BlackJackMiniGame game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();
        game.playMenuMusic();
        addCardAnimation();
    }

    @Override
    protected Actor createUi() {
        return new Image(atlas.findRegion(RegionNames.BACKGROUND));
    }

    @Override
    public void render(float delta) {
        duration += delta;
        if (duration > INTRO_DURATION_IN_SEC) {
            openMenu();
            return;
        }
        super.render(delta);
    }

    private void addCardAnimation() {
        Image card1 = new Image(atlas.findRegion(RegionNames.card("spades", "A")));
        Image card2 = new Image(atlas.findRegion(RegionNames.card("spades", "K")));

        card1.setPosition(viewport.getLeft() - card1.getWidth(), GameConfig.HEIGHT / 2f - card1.getHeight() / 2f);
        card2.setPosition(viewport.getRight(), GameConfig.HEIGHT / 2f - card2.getHeight() / 2f);

        card1.setOrigin(Align.center);
        card2.setOrigin(Align.center);

        card1.setScale(CARD_SCALE);
        card2.setScale(CARD_SCALE);

        float centerX = GameConfig.WIDTH / 2f;
        float centerY = GameConfig.HEIGHT / 2f;

        card1.addAction(
            Actions.sequence(
                Actions.moveTo(centerX - card1.getWidth(), centerY - card1.getHeight() / 2f, MOVE_TIME),
                Actions.parallel(
                    Actions.moveBy(-SPREAD_X, SPREAD_Y, MOVE_TIME, Interpolation.pow3Out),
                    Actions.rotateBy(FULL_TURN, MOVE_TIME)
                ),
                Actions.moveBy(0, -viewport.getWorldHeight(), DROP_TIME),
                Actions.removeActor()
            )
        );

        card2.addAction(
            Actions.sequence(
                Actions.moveTo(centerX, centerY - card2.getHeight() / 2f, MOVE_TIME),
                Actions.parallel(
                    Actions.moveBy(SPREAD_X, SPREAD_Y, MOVE_TIME, Interpolation.pow3Out),
                    Actions.rotateBy(-FULL_TURN, MOVE_TIME)
                ),
                Actions.moveBy(0, -viewport.getWorldHeight(), DROP_TIME),
                Actions.removeActor()
            )
        );

        stage.addActor(card1);
        stage.addActor(card2);
    }
}
