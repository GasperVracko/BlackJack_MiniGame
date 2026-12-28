package si.um.feri.vracko.screen;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;

import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.assets.RegionNames;
import si.um.feri.vracko.common.SoftScaleViewport;
import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.model.Card;

/** The stack of face-down cards. New cards start on top of it. */
class DeckView extends Group {
    /** Cards get slightly taller halfway through a flip, as if lifted off the table. */
    private static final float FLIP_HEIGHT_SCALE = 1.1f;

    private final BlackJackMiniGame game;
    private final TextureAtlas atlas;
    private final SoftScaleViewport viewport;

    DeckView(BlackJackMiniGame game, TextureAtlas atlas, SoftScaleViewport viewport) {
        this.game = game;
        this.atlas = atlas;
        this.viewport = viewport;

        setTouchable(Touchable.disabled);
        for (int i = GameConfig.deckVisibleCards - 1; i >= 0; i--) {
            Image card = createFaceDownCard();
            card.setPosition(
                GameConfig.deckCardPositionX + i * GameConfig.deckCardOffset,
                GameConfig.deckCardPositionY - i * GameConfig.deckCardOffset
            );
            addActor(card);
        }
    }

    /** Keeps the distance to the top right corner, like the chip buttons below the deck. */
    void updatePosition() {
        setPosition(viewport.getRight() - GameConfig.WIDTH, viewport.getTop() - GameConfig.HEIGHT);
    }

    /** A face-down card on top of the deck, ready to be moved to a hand. */
    Image takeCard() {
        Image card = createFaceDownCard();
        card.setPosition(getX() + GameConfig.deckCardPositionX, getY() + GameConfig.deckCardPositionY);
        game.playCardSound();
        return card;
    }

    Action flip(Image image, Card card) {
        return Actions.sequence(
            Actions.scaleTo(0f, FLIP_HEIGHT_SCALE, GameConfig.cardFlipTime / 2, Interpolation.pow2In),
            Actions.run(() -> image.setDrawable(drawable(card.getTexture()))),
            Actions.scaleTo(1f, 1f, GameConfig.cardFlipTime / 2, Interpolation.pow2Out)
        );
    }

    Action moveOffTable(Actor card) {
        return Actions.moveTo(viewport.getLeft() - card.getWidth(), viewport.getTop(), GameConfig.cardMoveTime);
    }

    private Image createFaceDownCard() {
        Image card = new Image(drawable(RegionNames.CARD_BACK));
        card.setSize(GameConfig.cardSize, GameConfig.cardSize);
        card.setOrigin(Align.center);
        return card;
    }

    private TextureRegionDrawable drawable(String regionName) {
        return new TextureRegionDrawable(atlas.findRegion(regionName));
    }
}
