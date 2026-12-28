package si.um.feri.vracko.screen;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

import java.util.ArrayList;
import java.util.List;

import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.model.Card;
import si.um.feri.vracko.model.Hand;

/** A hand on the table: its cards, their images and the total next to them. */
abstract class HandView {
    protected final Stage stage;
    protected final DeckView deckView;
    protected final Hand hand = new Hand();
    protected final List<Image> images = new ArrayList<>();
    private final Label totalLabel;

    HandView(Stage stage, Skin skin, DeckView deckView) {
        this.stage = stage;
        this.deckView = deckView;
        totalLabel = new Label("", skin);
        stage.addActor(totalLabel);
    }

    protected abstract float cardX(int index);

    protected abstract float cardY(int index);

    protected abstract float totalCenterX();

    protected abstract float totalY(float labelHeight);

    Hand getHand() {
        return hand;
    }

    /** The card flies face down from the deck, flips in the hand, and only then the total changes. */
    void deal(Card card, Runnable onRevealed) {
        Image image = deckView.takeCard();
        stage.addActor(image);
        images.add(image);

        int index = hand.size();
        hand.add(card);
        // The next card can leave the deck before this one is flipped, so remember the total up to this card
        int total = hand.getTotal();
        image.addAction(Actions.sequence(
            Actions.moveTo(cardX(index), cardY(index), GameConfig.cardMoveTime),
            deckView.flip(image, card),
            Actions.run(() -> {
                showTotal(total);
                onRevealed.run();
            })
        ));
    }

    protected void showTotal(int total) {
        totalLabel.setText(total);
        totalLabel.pack();
        totalLabel.setPosition(totalCenterX() - totalLabel.getWidth() / 2, totalY(totalLabel.getHeight()));
    }

    protected void hideTotal() {
        totalLabel.setText("");
    }

    /** Sends the cards off the table. */
    void clear() {
        for (Image image : images) {
            image.addAction(Actions.sequence(deckView.moveOffTable(image), Actions.removeActor()));
        }
        images.clear();
        hand.clear();
        hideTotal();
    }
}
