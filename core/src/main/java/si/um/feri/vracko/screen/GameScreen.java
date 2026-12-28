package si.um.feri.vracko.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.SequenceAction;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.assets.RegionNames;
import si.um.feri.vracko.common.GameManager;
import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.model.CardDeck;
import si.um.feri.vracko.model.Chip;
import si.um.feri.vracko.model.Outcome;
import si.um.feri.vracko.model.Rules;

/** The blackjack table: betting and the course of a round. The rules are in Rules, the drawing is in the *View classes. */
public class GameScreen extends BaseScreen {
    private static final int CHIPS_PER_ROW = 2;

    private ChipCounter chipCounter;
    private Label bet1Label;
    private Label bet2Label;
    private final Map<Chip, Actor> chipButtons = new EnumMap<>(Chip.class);
    private TextButton dealButton;
    private TextButton rebetButton;
    private Table decisionButtons;
    private Actor gameOverOverlay;
    private MessageView message;

    private DeckView deckView;
    private DealerHandView dealer;
    private PlayerHandView mainHand;
    /** Only used after a split. */
    private PlayerHandView splitHand;
    private boolean isSplit;

    private CardDeck deck;
    private int chips = GameManager.numOfChips;
    private int handsWon = 0;
    private boolean bettingOpen = true;
    /** Chips in the current bet that can still be taken back, in the order they were placed. */
    private final List<Chip> placedChips = new ArrayList<>();
    private List<Chip> lastBet = new ArrayList<>();

    public GameScreen(BlackJackMiniGame game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();
        game.playGameMusic();
        deck = createDeck();

        deckView = new DeckView(game, atlas, viewport);
        stage.addActor(deckView);
        dealer = new DealerHandView(stage, skin, deckView);
        mainHand = new PlayerHandView(stage, skin, deckView,
            new ChipPile(stage, chipCounter, GameConfig.firstBetPosX, GameConfig.betPosY), bet1Label);
        splitHand = new PlayerHandView(stage, skin, deckView,
            new ChipPile(stage, chipCounter, GameConfig.secondBetPosX, GameConfig.betPosY), bet2Label);
        message = new MessageView(skin);
        stage.addActor(message);

        mainHand.setX(GameConfig.singleHandPosX);
        splitHand.setX(GameConfig.secondHandPosX);
        mainHand.setBet(0);
        updateBetButtons();
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        deckView.updatePosition();
        if (gameOverOverlay != null) {
            viewport.fill(gameOverOverlay);
        }
    }

    @Override
    public void hide() {
        // Runs whenever the player leaves the table: back to the menu, a new game or closing the window
        GameManager.addWins(GameManager.playerName, handsWon);
        super.hide();
    }

    private static CardDeck createDeck() {
        return new CardDeck(GameManager.INSTANCE.getInitDeckNum().getValue());
    }

    @Override
    protected Actor createUi() {
        chipCounter = new ChipCounter(chips, skin);
        bet1Label = new Label("", skin);
        bet2Label = new Label("", skin);

        Table table = createBackgroundTable();
        table.defaults().pad(GameConfig.tablePadding);
        table.add(chipCounter).left().row();
        table.add(bet1Label).left().row();
        table.add(bet2Label).left().row();
        table.add(createChipButtons()).expandY().right().row();
        table.add(createTableButtons()).growX();
        return table;
    }

    /** Two chips per row; an odd one at the end is centered below. */
    private Table createChipButtons() {
        Table table = new Table();
        table.defaults().pad(GameConfig.tablePadding);
        for (Chip chip : Chip.values()) {
            Label label = new Label(String.valueOf(chip.getValue()), skin);
            label.setFontScale(GameConfig.chipLabelFontScale);
            label.setAlignment(Align.center);

            Stack button = new Stack(new ImageButton(drawable(chip.getTexture())), label);
            onClick(button, () -> placeBet(chip));
            chipButtons.put(chip, button);
            boolean endsRow = chip.ordinal() % CHIPS_PER_ROW == CHIPS_PER_ROW - 1;
            boolean isLast = chip.ordinal() == Chip.values().length - 1;
            Cell<?> cell = table.add(button).size(GameConfig.chipButtonSize);
            if (endsRow) {
                cell.row();
            } else if (isLast) {
                cell.colspan(CHIPS_PER_ROW);
            }
        }
        return table;
    }

    /** Back in the left corner, Rebet and Deal in the right one. */
    private Table createTableButtons() {
        TextButton backButton = createButton("Back", GameConfig.tableButtonFontScale, this::openMenu);
        rebetButton = createButton("Rebet", GameConfig.rebetFontScale, this::placeLastBet);
        dealButton = createButton("Deal", GameConfig.tableButtonFontScale, this::startRound);

        Table table = new Table();
        table.bottom().padBottom(GameConfig.tableBottomPadding); // stay in the bottom corners when the window is large
        table.defaults().pad(GameConfig.tablePadding).size(GameConfig.tableButtonWidth, GameConfig.tableButtonHeight);
        table.add(backButton).expandX().left();
        table.add(rebetButton);
        table.add(dealButton);
        return table;
    }

    private void showDecisionButtons(PlayerHandView hand) {
        decisionButtons = new Table();
        decisionButtons.setSize(GameConfig.WIDTH, GameConfig.HEIGHT);
        decisionButtons.defaults().size(GameConfig.decisionButtonWidth, GameConfig.decisionButtonHeight).pad(GameConfig.tablePadding);

        addDecision("Hit", () -> hit(hand));
        addDecision("Stand", () -> finishHand(hand));
        if (hand.getHand().isStartingHand() && chips >= hand.getBet()) {
            addDecision("Double", () -> doubleDown(hand));
            if (hand.getHand().isPair() && !isSplit) {
                addDecision("Split", this::split);
            }
        }
        stage.addActor(decisionButtons);
    }

    private void addDecision(String text, Runnable action) {
        decisionButtons.add(createButton(text, GameConfig.decisionButtonFontScale, () -> {
            decisionButtons.remove();
            action.run();
        }));
    }

    private static void setEnabled(Actor button, boolean enabled) {
        button.setTouchable(enabled ? Touchable.enabled : Touchable.disabled);
        button.getColor().a = enabled ? 1f : GameConfig.disabledButtonAlpha;
    }

    private void popMessage(String text, Color color) {
        message.pop(text, GameConfig.WIDTH / 2, GameConfig.messagePosY, color);
    }

    private void placeBet(Chip chip) {
        if (chips < chip.getValue()) {
            return;
        }
        addChip(chip, 0f);
        game.playChipSound();
    }

    /** Places the same chips as in the last round. */
    private void placeLastBet() {
        for (int i = 0; i < lastBet.size(); i++) {
            addChip(lastBet.get(i), ChipPile.delayFor(i));
        }
        game.playChipSound();
    }

    private void addChip(Chip chip, float delay) {
        placedChips.add(chip);
        mainHand.getPile().addFrom(chipButtons.get(chip), atlas.findRegion(chip.getTexture()), delay, this::takeBackChip);
        changeBet(chip.getValue());
    }

    /** Returns the last placed chip. Only possible until the player presses Deal. */
    private void takeBackChip() {
        if (placedChips.isEmpty()) {
            return;
        }
        Chip chip = placedChips.remove(placedChips.size() - 1);
        mainHand.getPile().returnTopChip(chipButtons.get(chip));
        changeBet(-chip.getValue());
        game.playChipSound();
    }

    private void changeBet(int amount) {
        chips -= amount;
        chipCounter.set(chips);
        mainHand.setBet(mainHand.getBet() + amount);
        updateBetButtons();
    }

    private void setBettingOpen(boolean open) {
        bettingOpen = open;
        updateBetButtons();
    }

    private void updateBetButtons() {
        chipButtons.forEach((chip, button) -> {
            button.setTouchable(bettingOpen ? Touchable.enabled : Touchable.disabled);
            button.getColor().a = chips >= chip.getValue() ? 1f : GameConfig.disabledButtonAlpha;
        });
        boolean hasBet = mainHand.getBet() > 0;
        setEnabled(dealButton, bettingOpen && hasBet);
        setEnabled(rebetButton, bettingOpen && !hasBet && !lastBet.isEmpty() && chips >= Chip.totalValue(lastBet));
    }

    private void startRound() {
        clearTable();
        lastBet = new ArrayList<>(placedChips);
        placedChips.clear(); // the bet is final once the cards are dealt
        setBettingOpen(false);
        dealStartingCards();
    }

    private void clearTable() {
        isSplit = false;
        dealer.clear();
        mainHand.clear();
        mainHand.setX(GameConfig.singleHandPosX);
        splitHand.clear();
        splitHand.hideBet();
        message.hide();
        if (deck.getCardsLeft() < GameConfig.reshuffleBelow) {
            deck = createDeck();
        }
    }

    private void dealStartingCards() {
        Runnable nothing = () -> { };
        SequenceAction sequence = Actions.sequence(
            Actions.run(() -> mainHand.deal(deck.draw(), nothing)),
            Actions.delay(GameConfig.cardMoveTime),
            Actions.run(() -> mainHand.deal(deck.draw(), nothing)),
            Actions.delay(GameConfig.cardMoveTime),
            Actions.run(() -> dealer.deal(deck.draw(), nothing)),
            Actions.delay(GameConfig.cardMoveTime + GameConfig.cardFlipTime + GameConfig.cardSettleTime)
        );
        if (GameManager.DEALER_HOLE_CARD_ENABLED) {
            sequence.addAction(Actions.run(() -> dealer.dealHoleCard(deck.draw())));
            sequence.addAction(Actions.delay(GameConfig.cardMoveTime));
        }
        sequence.addAction(Actions.run(this::checkHoleCard));
        stage.addAction(sequence);
    }

    private void checkHoleCard() {
        if (!dealer.mustCheckHoleCard()) {
            checkBlackjacks();
            return;
        }
        message.show("Dealer checks for Blackjack...", GameConfig.WIDTH / 2, GameConfig.messagePosY, Color.WHITE);
        dealer.peek(() -> {
            message.hide();
            checkBlackjacks();
        });
    }

    private void checkBlackjacks() {
        boolean playerBlackjack = mainHand.getHand().isBlackjack();
        if (dealer.hasHiddenBlackjack()) {
            dealer.revealHoleCard(() -> endRound(playerBlackjack ? "Push! Both have Blackjack!" : "Dealer has Blackjack!"));
        } else if (playerBlackjack) {
            dealer.revealHoleCard(() -> {
                popMessage("BLACKJACK! Player Wins!", GameConfig.gold);
                pay(mainHand, Outcome.WIN, Rules.blackjackPayout(mainHand.getBet()));
                finishRound(true);
            });
        } else {
            showDecisionButtons(mainHand);
        }
    }

    private void hit(PlayerHandView hand) {
        hand.deal(deck.draw(), () -> {
            if (hand.getHand().isBust() || hand.getHand().isTwentyOne()) {
                finishHand(hand);
            } else {
                showDecisionButtons(hand);
            }
        });
    }

    private void doubleDown(PlayerHandView hand) {
        chips -= hand.getBet();
        chipCounter.set(chips);
        hand.setBet(hand.getBet() * 2);
        hand.getPile().copyFrom(hand.getPile());
        hand.deal(deck.draw(), () -> finishHand(hand));
    }

    private void split() {
        isSplit = true;
        chips -= mainHand.getBet();
        chipCounter.set(chips);
        splitHand.setBet(mainHand.getBet());
        splitHand.getPile().copyFrom(mainHand.getPile());

        mainHand.setX(GameConfig.firstHandPosX);
        mainHand.splitInto(splitHand, () -> {
            mainHand.highlight();
            splitHand.dim();
            mainHand.deal(deck.draw(), () -> {
                if (mainHand.getHand().isTwentyOne()) {
                    playSplitHand();
                } else {
                    showDecisionButtons(mainHand);
                }
            });
        });
    }

    /** The player is done with a hand: go on to the second hand of a split or to the dealer. */
    private void finishHand(PlayerHandView hand) {
        if (isSplit && hand == mainHand) {
            playSplitHand();
        } else if (!isSplit && hand.getHand().isBust()) {
            dealer.revealHoleCard(this::endRound);
        } else {
            playDealer();
        }
    }

    private void playSplitHand() {
        mainHand.dim();
        splitHand.highlight();
        splitHand.deal(deck.draw(), () -> {
            if (!splitHand.getHand().isTwentyOne()) {
                showDecisionButtons(splitHand);
            } else if (mainHand.getHand().isBlackjack()) {
                dealer.revealHoleCard(this::endWithTwoBlackjacks);
            } else {
                playDealer();
            }
        });
    }

    /** Turns over the hole card if there is one, otherwise draws, until the dealer has to stand. */
    private void playDealer() {
        mainHand.resetHighlight();
        splitHand.resetHighlight();
        Runnable drawMoreOrEnd = () -> {
            if (Rules.dealerMustDraw(dealer.getHand(), GameManager.DEALER_HIT_SOFT_17_ENABLED)) {
                stage.addAction(Actions.sequence(Actions.delay(GameConfig.dealerDrawDelay), Actions.run(this::playDealer)));
            } else {
                endRound();
            }
        };
        if (dealer.hasHoleCard()) {
            dealer.revealHoleCard(drawMoreOrEnd);
        } else {
            dealer.deal(deck.draw(), drawMoreOrEnd);
        }
    }

    private void endRound() {
        endRound(null);
    }

    /** Compares the hands and pays out. With no message given, it shows the usual one for the result. */
    private void endRound(String customMessage) {
        if (isSplit) {
            Outcome first = endSplitHand(mainHand);
            Outcome second = endSplitHand(splitHand);
            finishRound(first == Outcome.WIN || second == Outcome.WIN);
            return;
        }
        Outcome outcome = Rules.compare(mainHand.getHand(), dealer.getHand());
        popMessage(customMessage != null ? customMessage : describe(outcome), colorOf(outcome));
        pay(mainHand, outcome, Rules.winPayout(mainHand.getBet()));
        finishRound(outcome == Outcome.WIN);
    }

    private Outcome endSplitHand(PlayerHandView hand) {
        Outcome outcome = Rules.compare(hand.getHand(), dealer.getHand());
        String text = outcome == Outcome.WIN ? "WIN!" : outcome == Outcome.PUSH ? "PUSH!" : "LOST!";
        hand.showResult(text, colorOf(outcome));
        pay(hand, outcome, Rules.winPayout(hand.getBet()));
        return outcome;
    }

    private void endWithTwoBlackjacks() {
        mainHand.resetHighlight();
        splitHand.resetHighlight();
        popMessage("TWO BLACKJACKS! DOUBLE WIN!", GameConfig.gold);
        // Paid together, so half a chip isn't rounded away twice
        int total = Rules.blackjackPayout(mainHand.getBet() + splitHand.getBet());
        pay(mainHand, Outcome.WIN, total / 2);
        pay(splitHand, Outcome.WIN, total - total / 2);
        finishRound(true);
    }

    private String describe(Outcome outcome) {
        switch (outcome) {
            case WIN:
                return dealer.getHand().isBust() ? "Dealer Busts, Player Wins!" : "Player Wins!";
            case PUSH:
                return "Push!";
            default:
                return mainHand.getHand().isBust() ? "Player Busts, Dealer Wins!" : "Dealer Wins!";
        }
    }

    private static Color colorOf(Outcome outcome) {
        return outcome == Outcome.WIN ? GameConfig.gold : Color.WHITE;
    }

    private void pay(PlayerHandView hand, Outcome outcome, int winnings) {
        switch (outcome) {
            case WIN:
                chips += winnings;
                handsWon++;
                hand.getPile().win();
                break;
            case PUSH:
                chips += hand.getBet();
                hand.getPile().push();
                break;
            default:
                hand.getPile().lose();
        }
        hand.setBet(0);
    }

    private void finishRound(boolean hasWin) {
        // Starts once the chips arrive at the total; won chips take longer than returned ones
        chipCounter.countTo(chips, hasWin ? ChipPile.WIN_TIME : ChipPile.MOVE_TIME);
        setBettingOpen(true);
        if (chips < Chip.SMALLEST_VALUE) {
            // Let the player see the result and the chips leaving first
            stage.addAction(Actions.sequence(Actions.delay(GameConfig.gameOverDelay), Actions.run(this::showGameOver)));
        }
    }

    private void showGameOver() {
        Table overlay = new Table();
        overlay.setBackground(drawable(RegionNames.BACKGROUND).tint(new Color(0f, 0f, 0f, 0.8f)));
        overlay.setTouchable(Touchable.enabled); // blocks the table underneath
        overlay.add(createTitle("Game over")).padBottom(10).row();
        overlay.add(new Label("You ran out of chips. Hands won: " + handsWon, skin)).padBottom(25).row();
        addMenuButton(overlay, "New game", () -> game.setScreen(new GameScreen(game))).padBottom(GameConfig.menuButtonSpacing).row();
        addMenuButton(overlay, "Menu", this::openMenu);

        viewport.fill(overlay);
        stage.addActor(overlay);
        gameOverOverlay = overlay;
    }
}
