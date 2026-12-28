package si.um.feri.vracko.screen;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.model.Card;
import si.um.feri.vracko.model.Hand;

/** The dealer's hand, with the face-down hole card when US rules are on. */
class DealerHandView extends HandView {
    /** Room above the cards for the total. */
    private static final float TOP_SPACE = 50f;
    private static final float SLIDE_TIME = 0.25f;
    private static final float PEEK_ANGLE = 8f;
    private static final float PEEK_PAUSE = 0.5f;
    private static final float REVEAL_PAUSE = 0.15f;

    /** Null when there is no hole card (EU rules) or it is already revealed. */
    private Card holeCard;
    private Image holeCardImage;

    DealerHandView(Stage stage, Skin skin, DeckView deckView) {
        super(stage, skin, deckView);
    }

    @Override
    protected float cardX(int index) {
        return (GameConfig.WIDTH - GameConfig.cardSize) / 2 + index * GameConfig.xOffset;
    }

    @Override
    protected float cardY(int index) {
        return GameConfig.HEIGHT - GameConfig.cardSize - TOP_SPACE - index * GameConfig.yOffset;
    }

    @Override
    protected float totalCenterX() {
        return GameConfig.WIDTH / 2;
    }

    @Override
    protected float totalY(float labelHeight) {
        return GameConfig.HEIGHT - TOP_SPACE;
    }

    /** The second card, tucked face down under the open one. It doesn't count until it is revealed. */
    void dealHoleCard(Card card) {
        holeCard = card;
        holeCardImage = deckView.takeCard();
        stage.getRoot().addActorBefore(images.get(0), holeCardImage);
        images.add(holeCardImage);
        holeCardImage.addAction(Actions.moveTo(cardX(0) + GameConfig.holeCardOffset, cardY(0), GameConfig.cardMoveTime));
    }

    boolean hasHoleCard() {
        return holeCard != null;
    }

    boolean hasHiddenBlackjack() {
        return hasHoleCard() && hand.get(0).getValue() + holeCard.getValue() == Hand.LIMIT;
    }

    /** With an ace or a 10-value card showing, the dealer has to check for a blackjack. */
    boolean mustCheckHoleCard() {
        return hasHoleCard() && hand.get(0).getValue() >= Card.TEN_VALUE;
    }

    /** The dealer lifts the hole card to look at it. */
    void peek(Runnable onDone) {
        holeCardImage.addAction(Actions.sequence(
            Actions.parallel(
                Actions.moveBy(GameConfig.holeCardPeekOffset, 0, SLIDE_TIME, Interpolation.pow2Out),
                Actions.rotateBy(-PEEK_ANGLE, SLIDE_TIME, Interpolation.pow2Out)
            ),
            Actions.delay(PEEK_PAUSE),
            Actions.parallel(
                Actions.moveBy(-GameConfig.holeCardPeekOffset, 0, SLIDE_TIME, Interpolation.pow2),
                Actions.rotateBy(PEEK_ANGLE, SLIDE_TIME, Interpolation.pow2)
            ),
            Actions.run(onDone)
        ));
    }

    /** Slides the hole card out, flips it and lays it on the open card. Without a hole card, onDone runs right away. */
    void revealHoleCard(Runnable onDone) {
        if (!hasHoleCard()) {
            onDone.run();
            return;
        }
        Card card = holeCard;
        Image image = holeCardImage;
        holeCard = null;
        holeCardImage = null;

        int index = hand.size();
        image.addAction(Actions.sequence(
            Actions.moveBy(GameConfig.holeCardRevealOffset, 0, SLIDE_TIME, Interpolation.pow2Out),
            Actions.run(image::toFront),
            deckView.flip(image, card),
            Actions.delay(REVEAL_PAUSE),
            Actions.moveTo(cardX(index), cardY(index), SLIDE_TIME),
            Actions.run(() -> {
                hand.add(card);
                showTotal(hand.getTotal());
                onDone.run();
            })
        ));
    }
}
