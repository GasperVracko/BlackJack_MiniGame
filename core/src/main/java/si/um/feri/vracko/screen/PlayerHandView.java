package si.um.feri.vracko.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.model.Card;

/** One hand of the player with its own bet, chips and result. A split puts two of these on the table. */
class PlayerHandView extends HandView {
    private static final Color ACTIVE_FRAME = new Color(GameConfig.gold.r, GameConfig.gold.g, GameConfig.gold.b, 0.9f);
    private static final Color WAITING_TINT = new Color(0.45f, 0.45f, 0.45f, 1f);
    /** The card art doesn't fill its square image; this is the empty space around it. */
    private static final float CARD_SIDE_SPACE = 17f;
    private static final float CARD_TOP_SPACE = 4f;
    private static final float FRAME_BORDER = 6f;
    /** From the cards down to the middle of the result text, which is below the total. */
    private static final float RESULT_DISTANCE = 42f;

    private final ChipPile pile;
    private final Label betLabel;
    private final MessageView message;
    private final Image frame;
    private float x;
    private int bet;

    PlayerHandView(Stage stage, Skin skin, DeckView deckView, ChipPile pile, Label betLabel) {
        super(stage, skin, deckView);
        this.pile = pile;
        this.betLabel = betLabel;
        message = new MessageView(skin);
        stage.addActor(message);

        frame = new Image(skin.newDrawable("white", ACTIVE_FRAME));
        frame.setTouchable(Touchable.disabled);
        frame.setVisible(false);
    }

    void setX(float x) {
        this.x = x;
    }

    ChipPile getPile() {
        return pile;
    }

    int getBet() {
        return bet;
    }

    void setBet(int bet) {
        this.bet = bet;
        betLabel.setText("Bet: " + bet);
    }

    void hideBet() {
        bet = 0;
        betLabel.setText("");
    }

    void showResult(String text, Color color) {
        message.pop(text, totalCenterX(), GameConfig.cardPosY - RESULT_DISTANCE, color);
    }

    @Override
    void deal(Card card, Runnable onRevealed) {
        super.deal(card, onRevealed);
        updateFrame();
    }

    /** This hand is being played: it gets a frame. */
    void highlight() {
        setTint(Color.WHITE);
        frame.setVisible(true);
        updateFrame();
    }

    /** The other hand is being played: this one is dimmed. */
    void dim() {
        setTint(WAITING_TINT);
        frame.setVisible(false);
    }

    void resetHighlight() {
        setTint(Color.WHITE);
        frame.setVisible(false);
    }

    /** Moves the first card to the other hand, slides both to their places and then runs onDone. */
    void splitInto(PlayerHandView other, float newX, Runnable onDone) {
        hideTotal();
        x = newX;
        other.hand.add(hand.removeFirst());
        other.images.add(images.remove(0));
        other.slideToPlace(() -> { });
        slideToPlace(onDone);
    }

    private void slideToPlace(Runnable onDone) {
        images.get(0).addAction(Actions.sequence(
            Actions.moveTo(cardX(0), cardY(0), GameConfig.splitTime),
            Actions.run(() -> {
                showTotal(hand.getTotal());
                onDone.run();
            })
        ));
    }

    @Override
    void clear() {
        resetHighlight();
        super.clear();
        message.hide();
    }

    @Override
    protected float cardX(int index) {
        return x + index * GameConfig.xOffset;
    }

    @Override
    protected float cardY(int index) {
        return GameConfig.cardPosY + index * GameConfig.yOffset;
    }

    @Override
    protected float totalCenterX() {
        return x + GameConfig.cardSize / 2;
    }

    @Override
    protected float totalY(float labelHeight) {
        return GameConfig.cardPosY - labelHeight;
    }

    private void setTint(Color tint) {
        for (Image image : images) {
            image.setColor(tint);
        }
    }

    /** Fits the frame around all cards and keeps it below them. */
    private void updateFrame() {
        if (!frame.isVisible() || images.isEmpty()) {
            return;
        }
        int last = images.size() - 1;
        frame.setBounds(
            cardX(0) + CARD_SIDE_SPACE - FRAME_BORDER,
            cardY(0) + CARD_TOP_SPACE - FRAME_BORDER,
            GameConfig.cardSize - (CARD_SIDE_SPACE - FRAME_BORDER) * 2 + last * GameConfig.xOffset,
            GameConfig.cardSize - (CARD_TOP_SPACE - FRAME_BORDER) * 2 + last * GameConfig.yOffset
        );
        frame.remove();
        stage.getRoot().addActorBefore(images.get(0), frame);
    }
}
