package si.um.feri.vracko.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;

import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.assets.AssetDescriptors;
import si.um.feri.vracko.assets.RegionNames;
import si.um.feri.vracko.common.GameManager;
import si.um.feri.vracko.common.SoftScaleViewport;
import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.model.Card;
import si.um.feri.vracko.model.CardDeck;
import si.um.feri.vracko.model.Player;

public class GameScreen extends ScreenAdapter {
    private final BlackJackMiniGame game;
    private final AssetManager assetManager;
    private SoftScaleViewport viewport;
    private Stage stage;
    private Skin skin;
    private Actor ui;
    private Actor deck;
    private Actor gameOverOverlay;
    private TextureAtlas gameplayAtlas;

    private Sound chipSound;
    private Sound drawCardSound;
    private TextButton dealButton;
    private Stack chipButton10;
    private Stack chipButton25;
    private Stack chipButton50;
    private Stack chipButton100;
    private final ArrayList<Card> playerCardsStartHand = new ArrayList<>();
    private final ArrayList<Card> dealerCards = new ArrayList<>();
    private final ArrayList<Card> playerCardsFirstHand = new ArrayList<>();
    private final ArrayList<Card> playerCardsSecondHand = new ArrayList<>();

    /** The dealer's face-down card, or null when there is none (EU rules) or it is already revealed. */
    private Card holeCard;
    private Image holeCardImage;

    private Label playerHandValueLabelStartHand;
    private Label dealerHandValueLabel;
    private Label playerHandValueLabelFirstHand;
    private Label playerHandValueLabelSecondHand;
    private Label handResultLabel;
    private Label handResultLabelFirstHand;
    private Label handResultLabelSecondHand;
    private Label bet1Label;
    private Label bet2Label;
    private Label chipsLabel;
    private final ArrayList<Actor> playerCardsActors = new ArrayList<>();
    private final ArrayList<Actor> dealerCardsActors = new ArrayList<>();

    private ChipPile bet1Pile;
    private ChipPile bet2Pile;
    /** Chips in the current bet that can still be taken back, in the order they were placed. */
    private final ArrayList<PlacedChip> placedChips = new ArrayList<>();

    private int chips = GameManager.numOfChips;
    private int bet1 = 0;
    private int bet2 = 0;
    private int handCounter = 0;
    private boolean endHand = false;
    private boolean firstHand = true;
    private int handsWon = 0;
    private Player player;


    public GameScreen(BlackJackMiniGame game) {
        this.game = game;
        assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        viewport = new SoftScaleViewport();
        stage = new Stage(viewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        gameplayAtlas = assetManager.get(AssetDescriptors.GAMEPLAY);
        drawCardSound = assetManager.get(AssetDescriptors.DRAW_CARD_SOUND);
        chipSound = assetManager.get(AssetDescriptors.CHIP_SOUND);

        if (GameManager.MUSIC_ENABLED){
            game.menuMusic.stop();
            game.gameMusic.play();
        }

        CardDeck.initDeck();
        ui = createUi();
        stage.addActor(ui);
        bet1Pile = new ChipPile(stage, chipsLabel, GameConfig.firstBetPosX, GameConfig.betPosY);
        bet2Pile = new ChipPile(stage, chipsLabel, GameConfig.secondBetPosX, GameConfig.betPosY);
        Gdx.input.setInputProcessor(stage);
        deck = createDeck();
        stage.addActor(deck);

        dealerHandValueLabel = new Label("", skin);
        playerHandValueLabelStartHand = new Label("", skin);
        playerHandValueLabelFirstHand = new Label("", skin);
        playerHandValueLabelSecondHand = new Label("", skin);

        stage.addActor(dealerHandValueLabel);
        stage.addActor(playerHandValueLabelStartHand);
        stage.addActor(playerHandValueLabelFirstHand);
        stage.addActor(playerHandValueLabelSecondHand);

        handResultLabel = new Label("", skin);
        handResultLabelFirstHand = new Label("", skin);
        handResultLabelSecondHand = new Label("", skin);

        stage.addActor(handResultLabelFirstHand);
        stage.addActor(handResultLabelSecondHand);
        stage.addActor(handResultLabel);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        viewport.fill(ui);
        // The deck keeps its distance to the top right corner, like the chip buttons below it
        deck.setPosition(viewport.getRight() - GameConfig.WIDTH, viewport.getTop() - GameConfig.HEIGHT);
        if (gameOverOverlay != null) {
            viewport.fill(gameOverOverlay);
        }
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 0f);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void hide() {
        // Runs whenever the player leaves the table: back to the menu, a new game or closing the window
        savePlayerResult();
        dispose();
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    private void savePlayerResult() {
        player = new Player(GameManager.playerName, handsWon);
        GameManager.addOrUpdateResult(player);
    }

    private Actor createUi() {
        Table table = new Table();
        table.defaults().pad(5);

        TextureRegion backgroundRegion = gameplayAtlas.findRegion(RegionNames.BACKGROUND);
        table.setBackground(new TextureRegionDrawable(backgroundRegion));

        // Create buttons
        TextButton backButton = new TextButton("Back", skin);
        backButton.getLabel().setFontScale(GameConfig.tableButtonFontScale);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        chipsLabel = new Label("Chips: " + chips, skin);
        table.add(chipsLabel).left().top().row();

        bet1Label = new Label("Bet: " + bet1, skin);
        table.add(bet1Label).left().top().row();

        bet2Label = new Label("", skin);
        table.add(bet2Label).left().top().row();

        chipButton10 = createChipButtonWithLabel(RegionNames.CHIP10, "10");
        chipButton25 = createChipButtonWithLabel(RegionNames.CHIP25, "25");
        chipButton50 = createChipButtonWithLabel(RegionNames.CHIP50, "50");
        chipButton100 = createChipButtonWithLabel(RegionNames.CHIP100, "100");

        dealButton = new TextButton("Deal", skin);
        dealButton.getLabel().setFontScale(GameConfig.tableButtonFontScale);
        setDealEnabled(false);
        dealButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (firstHand){
                    firstHand = false;
                    gameInit();
                } else {
                    resetGame(() -> gameInit());
                }
            }
        });


        addBetListener(chipButton10, 10, RegionNames.CHIP10);
        addBetListener(chipButton25, 25, RegionNames.CHIP25);
        addBetListener(chipButton50, 50, RegionNames.CHIP50);
        addBetListener(chipButton100, 100, RegionNames.CHIP100);

        Table chipButtonTable = new Table();
        chipButtonTable.defaults().pad(5);

        Table buttonTable = new Table();
        buttonTable.defaults().pad(5);
        buttonTable.bottom().padBottom(15); // stay in the bottom corners when the window is large

        chipButtonTable.add(chipButton10).expandX().right().top().row();
        chipButtonTable.add(chipButton25).expandX().right().top().row();
        chipButtonTable.add(chipButton50).expandX().right().top().row();
        chipButtonTable.add(chipButton100).expandX().right().top().row();

        // Add the chip button table to the main table on the right side
        table.add(chipButtonTable).right().top().row();

        buttonTable.add(backButton).expandX().left().top().width(GameConfig.tableButtonWidth).height(GameConfig.tableButtonHeight);
        buttonTable.add(dealButton).expandX().right().top().width(GameConfig.tableButtonWidth).height(GameConfig.tableButtonHeight).row();
        table.add(buttonTable).expand().fill().center();

        return table;
    }
    private void gameInit() {
        setDealEnabled(false);
        setChipButtonsEnabled(false);
        placedChips.clear(); // the bet is final once the cards are dealt
        dealStartingCards(() -> peekHoleCard(() -> {
            boolean playerBlackjack = Integer.parseInt(getHandValue(playerCardsStartHand)) == 21;
            if (dealerHasHiddenBlackjack()) {
                revealHoleCard(() -> {
                    checkHandResultSingleHand();
                    showHandResultMessage(handResultLabel, playerBlackjack ? "Push! Both have Blackjack!" : "Dealer has Blackjack!", GameConfig.singleHandResultLabelPosX, GameConfig.singleHandResultLabelPosY);
                });
            } else if (playerBlackjack) {
                revealHoleCard(() -> {
                    showHandResultMessage(handResultLabel, "BLACKJACK! Player Wins!", GameConfig.singleHandResultLabelPosX, GameConfig.singleHandResultLabelPosY);
                    chips += (int) Math.floor(bet1 * 2.5);
                    chipsLabel.setText("Chips: " + chips);
                    bet1Pile.win();
                    bet1 = 0;
                    bet1Label.setText("Bet: " + bet1);
                    handsWon++;
                });
            } else{
                showDecisionButtons(playerCardsStartHand, GameConfig.singleHandPosX, GameConfig.cardPosY, playerHandValueLabelStartHand, GameConfig.singleHandLabelPosX);
            }
        }));
    }

    private void addBetListener(Stack chipButton, int chipValue, String chipRegionName) {
        chipButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                placeBet(chipButton, chipValue, chipRegionName);
            }
        });
    }

    private void placeBet(Stack chipButton, int chipValue, String chipRegionName) {
        if (chips < chipValue) {
            return;
        }
        chips -= chipValue;
        bet1 += chipValue;
        chipsLabel.setText("Chips: " + chips);
        bet1Label.setText("Bet: " + bet1);
        placedChips.add(new PlacedChip(chipButton, chipValue));
        bet1Pile.addFrom(chipButton, gameplayAtlas.findRegion(chipRegionName), this::takeBackChip);
        if (GameManager.SOUND_EFFECTS_ENABLED) {
            chipSound.play();
        }
        setDealEnabled(true);
    }

    /** Returns the last placed chip. Only possible until the player presses Deal. */
    private void takeBackChip() {
        if (placedChips.isEmpty()) {
            return;
        }
        PlacedChip chip = placedChips.remove(placedChips.size() - 1);
        chips += chip.value;
        bet1 -= chip.value;
        chipsLabel.setText("Chips: " + chips);
        bet1Label.setText("Bet: " + bet1);
        bet1Pile.returnTopChip(chip.button);
        if (GameManager.SOUND_EFFECTS_ENABLED) {
            chipSound.play();
        }
        if (bet1 == 0) {
            setDealEnabled(false);
        }
    }

    private void setDealEnabled(boolean enabled) {
        dealButton.setTouchable(enabled ? Touchable.enabled : Touchable.disabled);
        dealButton.getColor().a = enabled ? 1f : GameConfig.disabledButtonAlpha;
    }

    private void setChipButtonsEnabled(boolean enabled) {
        Touchable touchable = enabled ? Touchable.enabled : Touchable.disabled;
        chipButton10.setTouchable(touchable);
        chipButton25.setTouchable(touchable);
        chipButton50.setTouchable(touchable);
        chipButton100.setTouchable(touchable);
    }

    private Stack createChipButtonWithLabel(String chipTextureName, String labelText) {
        TextureRegion chipRegion = gameplayAtlas.findRegion(chipTextureName);
        TextureRegionDrawable chipDrawable = new TextureRegionDrawable(chipRegion);
        ImageButton chipButton = new ImageButton(chipDrawable);

        Label label = new Label(labelText, skin);
        label.setFontScale(0.75f);
        label.setAlignment(Align.center);

        Stack stack = new Stack();
        stack.add(chipButton);
        stack.add(label);

        return stack;
    }

    /** A stack of face-down cards. The top card sits where dealt cards start from. */
    private Actor createDeck() {
        Group deck = new Group();
        deck.setTouchable(Touchable.disabled);
        for (int i = GameConfig.deckVisibleCards - 1; i >= 0; i--) {
            Actor card = cardBackImage();
            card.moveBy(i * GameConfig.deckCardOffset, -i * GameConfig.deckCardOffset);
            deck.addActor(card);
        }
        return deck;
    }

    private void placeOnDeck(Actor card) {
        card.setPosition(deck.getX() + GameConfig.deckCardPositionX, deck.getY() + GameConfig.deckCardPositionY);
    }

    private Actor cardBackImage() {
        TextureRegion cardBackRegion = gameplayAtlas.findRegion(RegionNames.CARD_BACK);
        Image cardBackImage = new Image(new TextureRegionDrawable(cardBackRegion));
        cardBackImage.setSize(cardBackImage.getWidth() * 1.5f, cardBackImage.getHeight() * 1.5f);
        cardBackImage.setPosition(GameConfig.deckCardPositionX, GameConfig.deckCardPositionY);
        return cardBackImage;
    }
    private void dealStartingCards(Runnable callback) {
        // Create a sequence of actions
        Action dealSequence = Actions.sequence(
            Actions.run(() -> dealCardToPlayer(GameConfig.singleHandPosX, GameConfig.cardPosY, playerCardsStartHand, playerHandValueLabelStartHand, GameConfig.singleHandLabelPosX, () -> {})),
            Actions.delay(0.5f), // Delay before dealing the next card
            Actions.run(() -> dealCardToPlayer(GameConfig.singleHandPosX, GameConfig.cardPosY, playerCardsStartHand, playerHandValueLabelStartHand, GameConfig.singleHandLabelPosX, () -> {})),
            Actions.delay(0.5f), // Delay before dealing the next card
            Actions.run(() -> dealCardToDealer(() -> {})),
            Actions.delay(GameConfig.cardMoveTime + GameConfig.cardFlipTime + 0.05f) // Let the dealer's card land and flip
        );
        if (GameManager.DEALER_HOLE_CARD_ENABLED) {
            dealSequence = Actions.sequence(
                dealSequence,
                Actions.run(this::dealHoleCard),
                Actions.delay(0.5f),
                Actions.run(callback)
            );
        } else {
            dealSequence = Actions.sequence(dealSequence, Actions.run(callback));
        }
        // Add the sequence to the stage
        stage.addAction(dealSequence);
    }
    private void dealCardToPlayer(Float posX, Float posY, ArrayList<Card> playerCards, Label playerHandValueLabel, Float handLabelPosX, Runnable callback) {
        Card card = CardDeck.getRandomCard();
        Image cardImage = createCardImage(card);
        placeOnDeck(cardImage);
        playerCardsActors.add(cardImage);
        stage.addActor(cardImage);

        if(GameManager.SOUND_EFFECTS_ENABLED){
            drawCardSound.play();
        }

        Action moveAction = Actions.moveTo(
            posX + (playerCards.size() * GameConfig.xOffset),
            posY + (playerCards.size() * GameConfig.yOffset),
            GameConfig.cardMoveTime
        );

        // The next card can leave the deck before this one is flipped, so show the total up to this card only
        playerCards.add(card);
        ArrayList<Card> cardsSoFar = new ArrayList<>(playerCards);
        dealFaceDown(cardImage, card, moveAction, () -> {
            updateHandValue(playerHandValueLabel, cardsSoFar, handLabelPosX);
            callback.run();
        });

    }
    private void dealCardToDealer(Runnable callback) {
        Card card = CardDeck.getRandomCard();
        Image cardImage = createCardImage(card);
        placeOnDeck(cardImage);
        dealerCardsActors.add(cardImage);
        stage.addActor(cardImage);

        if(GameManager.SOUND_EFFECTS_ENABLED){
            drawCardSound.play();
        }

        Action moveAction = moveToDealerHand(cardImage, GameConfig.cardMoveTime);
        dealerCards.add(card);
        dealFaceDown(cardImage, card, moveAction, () -> {
            updateDealerHandValue();
            callback.run();
        });
    }
    /** The card leaves the deck face down and flips once it reaches the hand. */
    private void dealFaceDown(Image cardImage, Card card, Action moveAction, Runnable onRevealed) {
        cardImage.setDrawable(cardBackDrawable());
        cardImage.setOrigin(Align.center);
        cardImage.addAction(Actions.sequence(
            moveAction,
            flipFaceUp(cardImage, card),
            Actions.run(onRevealed)
        ));
    }
    private Action flipFaceUp(Image cardImage, Card card) {
        return Actions.sequence(
            Actions.scaleTo(0f, 1.1f, GameConfig.cardFlipTime / 2, Interpolation.pow2In),
            Actions.run(() -> cardImage.setDrawable(new TextureRegionDrawable(gameplayAtlas.findRegion(card.getTexture())))),
            Actions.scaleTo(1f, 1f, GameConfig.cardFlipTime / 2, Interpolation.pow2Out)
        );
    }
    private TextureRegionDrawable cardBackDrawable() {
        return new TextureRegionDrawable(gameplayAtlas.findRegion(RegionNames.CARD_BACK));
    }
    private Action moveToDealerHand(Image cardImage, float duration) {
        return Actions.moveTo(
            (GameConfig.WIDTH - cardImage.getWidth()) / 2 + (dealerCards.size() * GameConfig.xOffset),
            (GameConfig.HEIGHT - cardImage.getHeight() - 50) - (dealerCards.size() * GameConfig.yOffset),
            duration
        );
    }
    private Image createCardImage(Card card) {
        TextureRegion cardRegion = gameplayAtlas.findRegion(card.getTexture());
        Image cardImage = new Image(new TextureRegionDrawable(cardRegion));
        cardImage.setSize(cardImage.getWidth() * 1.5f, cardImage.getHeight() * 1.5f);
        return cardImage;
    }
    private String getHandValue(ArrayList<Card> cards) {
        int handValue = 0;
        int aceCount = 0;
        for (Card card : cards) {
            handValue += card.getValue();
            if (card.getValue() == 11) {
                aceCount++;
            }
        }
        while (handValue > 21 && aceCount > 0) {
            handValue -= 10;
            aceCount--;
        }
        return String.valueOf(handValue);
    }
    private void updateDealerHandValue() {
        dealerHandValueLabel.setText(getHandValue(dealerCards));
        dealerHandValueLabel.pack();
        dealerHandValueLabel.setPosition((GameConfig.WIDTH / 2f - dealerHandValueLabel.getWidth()/2f), GameConfig.HEIGHT - 50);
    }
    private void updateHandValue(Label handValueLabel, ArrayList<Card> hand, float posX) {
        handValueLabel.setText(getHandValue(hand));
        handValueLabel.pack();
        handValueLabel.setPosition(posX  - handValueLabel.getWidth()/2f, 80 - handValueLabel.getHeight());
    }
    private void showDecisionButtons(ArrayList<Card> hand, float posX, float posY, Label handValueLabel, float handLabelPosX) {
        Table table = new Table();
        Table decisionTable = new Table();

        TextButton hitButton = new TextButton("Hit", skin);
        hitButton.getLabel().setFontScale(GameConfig.decisionButtonFontScale);
        hitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (handCounter == 0) {
                    decisionTable.remove();
                    dealCardToPlayer(posX, posY, hand, handValueLabel, handLabelPosX, () -> {
                        if (Integer.parseInt(getHandValue(hand)) == 21) {
                            drawDealerCards(() -> checkHandResultSingleHand());
                        } else if (Integer.parseInt(getHandValue(hand)) > 21) {
                            revealHoleCard(() -> checkHandResultSingleHand());
                        } else if (Integer.parseInt(getHandValue(hand)) < 21) {
                            showDecisionButtons(hand, posX, posY, handValueLabel, handLabelPosX);
                        }
                    });
                } else if (!endHand) {
                    decisionTable.remove();
                    dealCardToPlayer(posX, posY, hand, handValueLabel, handLabelPosX, () -> {
                        if (Integer.parseInt(getHandValue(hand)) == 21) {
                            endHand = true;
                            dealCardToPlayer(GameConfig.secondHandPosX, GameConfig.cardPosY, playerCardsSecondHand, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX, () -> {
                                if (Integer.parseInt(getHandValue(playerCardsSecondHand)) == 21) {
                                    drawDealerCards(() -> checkHandResultSplitHand());
                                } else {
                                    showDecisionButtons(playerCardsSecondHand, GameConfig.secondHandPosX, GameConfig.cardPosY, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX);
                                    showWhichHandMessage(handResultLabelSecondHand, "HERE", GameConfig.secondHandResultLabelPosX, GameConfig.cardPosY);
                                    showWhichHandMessage(handResultLabelFirstHand, "", GameConfig.firstHandResultLabelPosX, GameConfig.cardPosY);
                                }
                            });
                        } else if (Integer.parseInt(getHandValue(hand)) > 21) {
                            endHand = true;
                            dealCardToPlayer(GameConfig.secondHandPosX, GameConfig.cardPosY, playerCardsSecondHand, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX, () -> {
                                if (Integer.parseInt(getHandValue(playerCardsSecondHand)) == 21) {
                                    drawDealerCards(() -> checkHandResultSplitHand());
                                } else {
                                    showDecisionButtons(playerCardsSecondHand, GameConfig.secondHandPosX, GameConfig.cardPosY, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX);
                                    showWhichHandMessage(handResultLabelSecondHand, "HERE", GameConfig.secondHandResultLabelPosX, GameConfig.cardPosY);
                                    showWhichHandMessage(handResultLabelFirstHand, "", GameConfig.firstHandResultLabelPosX, GameConfig.cardPosY);
                                }
                            });
                        } else if (Integer.parseInt(getHandValue(hand)) < 21) {
                            showDecisionButtons(hand, posX, posY, handValueLabel, handLabelPosX);
                        }
                    });
                } else {
                    decisionTable.remove();
                    dealCardToPlayer(posX, posY, hand, handValueLabel, handLabelPosX, () -> {
                        if (Integer.parseInt(getHandValue(hand)) == 21) {
                            drawDealerCards(() -> checkHandResultSplitHand());
                        } else if (Integer.parseInt(getHandValue(hand)) > 21) {
                            drawDealerCards(() -> checkHandResultSplitHand());
                        } else if (Integer.parseInt(getHandValue(hand)) < 21) {
                            showDecisionButtons(hand, posX, posY, handValueLabel, handLabelPosX);
                        }
                    });
                }
            }
        });

        TextButton standButton = new TextButton("Stand", skin);
        standButton.getLabel().setFontScale(GameConfig.decisionButtonFontScale);
        standButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (handCounter == 0) {
                    decisionTable.remove();
                    drawDealerCards(() -> checkHandResultSingleHand());
                } else if (!endHand) {
                    decisionTable.remove();
                    endHand = true;
                    dealCardToPlayer(GameConfig.secondHandPosX, GameConfig.cardPosY, playerCardsSecondHand, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX, () -> {
                        if (Integer.parseInt(getHandValue(playerCardsSecondHand)) == 21) {
                            drawDealerCards(() -> checkHandResultSplitHand());
                        } else {
                            showDecisionButtons(playerCardsSecondHand, GameConfig.secondHandPosX, GameConfig.cardPosY, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX);
                            showWhichHandMessage(handResultLabelSecondHand, "HERE", GameConfig.secondHandResultLabelPosX, GameConfig.cardPosY);
                            showWhichHandMessage(handResultLabelFirstHand, "", GameConfig.firstHandResultLabelPosX, GameConfig.cardPosY);
                        }
                    });
                } else {
                    decisionTable.remove();
                    drawDealerCards(() -> checkHandResultSplitHand());
                }
            }
        });

        TextButton doubleButton = new TextButton("Double", skin);
        doubleButton.getLabel().setFontScale(GameConfig.decisionButtonFontScale);
        doubleButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (handCounter == 0) {
                    decisionTable.remove();
                    chips -= bet1;
                    bet1 *= 2;
                    bet1Pile.copyFrom(bet1Pile);
                    chipsLabel.setText("Chips: " + chips);
                    bet1Label.setText("Bet: " + bet1);
                    dealCardToPlayer(posX, posY, hand, handValueLabel, handLabelPosX, () -> {
                        if (Integer.parseInt(getHandValue(hand)) > 21) {
                            revealHoleCard(() -> checkHandResultSingleHand());
                        } else {
                            drawDealerCards(() -> checkHandResultSingleHand());
                        }
                    });
                } else if (!endHand) {
                    decisionTable.remove();
                    chips -= bet1;
                    bet1 *= 2;
                    bet1Pile.copyFrom(bet1Pile);
                    chipsLabel.setText("Chips: " + chips);
                    bet1Label.setText("Bet: " + bet1);
                    dealCardToPlayer(posX, posY, hand, handValueLabel, handLabelPosX, () -> {
                        endHand = true;
                        dealCardToPlayer(GameConfig.secondHandPosX, GameConfig.cardPosY, playerCardsSecondHand, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX, () -> {
                            if (Integer.parseInt(getHandValue(playerCardsSecondHand)) == 21) {
                                drawDealerCards(() -> checkHandResultSplitHand());
                            } else {
                                showDecisionButtons(playerCardsSecondHand, GameConfig.secondHandPosX, GameConfig.cardPosY, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX);
                                showWhichHandMessage(handResultLabelSecondHand, "HERE", GameConfig.secondHandResultLabelPosX, GameConfig.cardPosY);
                                showWhichHandMessage(handResultLabelFirstHand, "", GameConfig.firstHandResultLabelPosX, GameConfig.cardPosY);
                            }
                        });
                    });
                } else {
                    decisionTable.remove();
                    chips -= bet2;
                    bet2 *= 2;
                    bet2Pile.copyFrom(bet2Pile);
                    chipsLabel.setText("Chips: " + chips);
                    bet2Label.setText("Bet: " + bet2);
                    dealCardToPlayer(posX, posY, hand, handValueLabel, handLabelPosX, () -> {
                        drawDealerCards(() -> checkHandResultSplitHand());
                    });
                }
            }
        });

        TextButton splitButton = new TextButton("Split", skin);
        splitButton.getLabel().setFontScale(GameConfig.decisionButtonFontScale);
        splitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handCounter++;
                playerCardsFirstHand.add(hand.get(1));
                playerCardsSecondHand.add(hand.get(0));
                for (Actor card : playerCardsActors) {
                    card.remove();
                }
                playerHandValueLabelStartHand.setText("");
                splitHand(GameConfig.firstHandPosX, GameConfig.cardPosY, playerCardsFirstHand, playerHandValueLabelFirstHand, GameConfig.firstHandLabelPosX, GameConfig.singleHandPosX + GameConfig.xOffset, GameConfig.cardPosY + GameConfig.yOffset, () -> {
                    dealCardToPlayer(GameConfig.firstHandPosX, GameConfig.cardPosY, playerCardsFirstHand, playerHandValueLabelFirstHand, GameConfig.firstHandLabelPosX, () -> {
                        if (Integer.parseInt(getHandValue(playerCardsFirstHand)) == 21) {
                            endHand = true;
                            dealCardToPlayer(GameConfig.secondHandPosX, GameConfig.cardPosY, playerCardsSecondHand, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX, () -> {
                                if (Integer.parseInt(getHandValue(playerCardsSecondHand)) == 21) {
                                    revealHoleCard(() -> {
                                        showHandResultMessage(handResultLabel, "TWO BLACKJACKS! DOUBLE WINN!", GameConfig.singleHandResultLabelPosX, GameConfig.singleHandResultLabelPosY);
                                        chips += bet1 * 5;
                                        chipsLabel.setText("Chips: " + chips);
                                        bet1Pile.win();
                                        bet1 = 0;
                                        bet1Label.setText("Bet: " + bet1);
                                        bet2Pile.win();
                                        bet2 = 0;
                                        bet2Label.setText("Bet: " + bet2);
                                        handsWon += 2;
                                    });
                                } else if (Integer.parseInt(getHandValue(playerCardsSecondHand)) < 21) {
                                    showWhichHandMessage(handResultLabelSecondHand, "HERE", GameConfig.secondHandResultLabelPosX, GameConfig.cardPosY);
                                    showDecisionButtons(playerCardsSecondHand, GameConfig.secondHandPosX, GameConfig.cardPosY, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX);
                                }
                            });
                        } else if (Integer.parseInt(getHandValue(playerCardsFirstHand)) < 21) {
                            showWhichHandMessage(handResultLabelFirstHand, "HERE", GameConfig.firstHandResultLabelPosX, GameConfig.cardPosY);
                            showDecisionButtons(playerCardsFirstHand, GameConfig.firstHandPosX, GameConfig.cardPosY, playerHandValueLabelFirstHand, GameConfig.firstHandLabelPosX);
                        }
                    });
                });
                splitHand(GameConfig.secondHandPosX, GameConfig.cardPosY, playerCardsSecondHand, playerHandValueLabelSecondHand, GameConfig.secondHandLabelPosX, GameConfig.singleHandPosX, GameConfig.cardPosY, () -> {});
                chips -= bet1;
                chipsLabel.setText("Chips: " + chips);
                bet2 = bet1;
                bet2Pile.copyFrom(bet1Pile);
                bet2Label.setText("Bet: " + bet2);
                decisionTable.remove();
            }
        });

        decisionTable.add(hitButton).width(GameConfig.decisionButtonWidth).height(GameConfig.decisionButtonHeight).pad(5);
        decisionTable.add(standButton).width(GameConfig.decisionButtonWidth).height(GameConfig.decisionButtonHeight).pad(5);
        if (chips >= bet1) {
            if (hand.size() == 2) {
                decisionTable.add(doubleButton).width(GameConfig.decisionButtonWidth).height(GameConfig.decisionButtonHeight).pad(5);
                if (hand.get(0).getValue() == hand.get(1).getValue() && handCounter == 0) {
                    decisionTable.add(splitButton).width(GameConfig.decisionButtonWidth).height(GameConfig.decisionButtonHeight).pad(5);
                }
            }
        }

        table.add(decisionTable);
        table.setSize(GameConfig.WIDTH, GameConfig.HEIGHT);
        stage.addActor(table);
    }

    private void showWhichHandMessage(Label label, String message, float posX, float posY) {
        label.setText(message);
        label.pack();
        label.setPosition(posX - label.getWidth() / 2, posY - label.getHeight() * 2);
    }

    private void showHandResultMessage(Label label, String message, float posX, float posY) {
        label.setText(message);
        label.pack();
        label.setPosition(posX - label.getWidth()/2, posY);
        setChipButtonsEnabled(true);
    }

    /** The dealer's turn: turns over the hole card if there is one, otherwise draws the next card. */
    private void drawDealerCards(Runnable callback) {
        Runnable drawMoreOrFinish = () -> {
            int dealerHandValue = Integer.parseInt(getHandValue(dealerCards));
            boolean hasSoft17 = isSoft17(dealerCards);
            if (dealerHandValue < 17 || ((dealerHandValue == 17 && hasSoft17) && GameManager.DEALER_HIT_SOFT_17_ENABLED)) {
                stage.addAction(Actions.sequence(
                    Actions.delay(0.2f), // Delay before dealing the next card
                    Actions.run(() -> drawDealerCards(callback)) // Recursive call
                ));
            } else {
                callback.run();
            }
        };
        if (holeCard != null) {
            revealHoleCard(drawMoreOrFinish);
        } else {
            dealCardToDealer(drawMoreOrFinish);
        }
    }

    /** US rules only: the dealer's second card, dealt face down and not counted until it is revealed. */
    private void dealHoleCard() {
        holeCard = CardDeck.getRandomCard();
        holeCardImage = createCardImage(holeCard);
        holeCardImage.setDrawable(cardBackDrawable());
        placeOnDeck(holeCardImage);
        holeCardImage.setOrigin(Align.center);
        // Tucked under the open card
        stage.getRoot().addActorBefore(dealerCardsActors.get(0), holeCardImage);

        if (GameManager.SOUND_EFFECTS_ENABLED) {
            drawCardSound.play();
        }
        holeCardImage.addAction(Actions.moveTo(
            dealerCardsActors.get(0).getX() + GameConfig.holeCardOffset,
            dealerCardsActors.get(0).getY(),
            0.5f
        ));
        dealerCardsActors.add(holeCardImage);
    }

    private boolean dealerHasHiddenBlackjack() {
        return holeCard != null && dealerCards.get(0).getValue() + holeCard.getValue() == 21;
    }

    /** US rules: with an ace or a 10-value card showing, the dealer looks at the hole card before anyone plays. */
    private void peekHoleCard(Runnable callback) {
        if (holeCard == null || dealerCards.get(0).getValue() < 10) {
            callback.run();
            return;
        }
        handResultLabel.setText("Dealer checks for Blackjack...");
        handResultLabel.pack();
        handResultLabel.setPosition(GameConfig.singleHandResultLabelPosX - handResultLabel.getWidth() / 2, GameConfig.singleHandResultLabelPosY);

        holeCardImage.addAction(Actions.sequence(
            Actions.parallel(
                Actions.moveBy(GameConfig.holeCardPeekOffset, 0, 0.25f, Interpolation.pow2Out),
                Actions.rotateBy(-8f, 0.25f, Interpolation.pow2Out)
            ),
            Actions.delay(0.5f),
            Actions.parallel(
                Actions.moveBy(-GameConfig.holeCardPeekOffset, 0, 0.25f, Interpolation.pow2),
                Actions.rotateBy(8f, 0.25f, Interpolation.pow2)
            ),
            Actions.run(() -> {
                handResultLabel.setText("");
                callback.run();
            })
        ));
    }

    /** Slides the hole card out, flips it, lays it on the open card and then runs the callback. Without a hole card the callback runs right away. */
    private void revealHoleCard(Runnable callback) {
        if (holeCard == null) {
            callback.run();
            return;
        }
        Card card = holeCard;
        Image cardImage = holeCardImage;
        holeCard = null;
        holeCardImage = null;
        cardImage.addAction(Actions.sequence(
            Actions.moveBy(GameConfig.holeCardRevealOffset, 0, 0.25f, Interpolation.pow2Out),
            Actions.run(cardImage::toFront),
            flipFaceUp(cardImage, card),
            Actions.delay(0.15f),
            moveToDealerHand(cardImage, 0.25f),
            Actions.run(() -> {
                dealerCards.add(card);
                updateDealerHandValue();
                callback.run();
            })
        ));
    }

    private boolean isSoft17(ArrayList<Card> cards) {
        int handValue = 0;
        int aceCount = 0;
        for (Card card : cards) {
            handValue += card.getValue();
            if (card.getValue() == 11) {
                aceCount++;
            }
        }
        while(handValue > 21 && aceCount > 0) {
            handValue -= 10;
            aceCount--;
        }
        return handValue == 17 && aceCount > 0;
    }

    private void checkHandResultSingleHand() {
        int playerHandValue = Integer.parseInt(getHandValue(playerCardsStartHand));
        int dealerHandValue = Integer.parseInt(getHandValue(dealerCards));
        if (playerHandValue > 21) {
            showHandResultMessage(handResultLabel, "Player Busts, Dealer Wins!", GameConfig.singleHandResultLabelPosX, GameConfig.singleHandResultLabelPosY);
            bet1Pile.lose();
            bet1 = 0;
            bet1Label.setText("Bet: " + bet1);
        } else if (dealerHandValue > 21) {
            showHandResultMessage(handResultLabel,"Dealer Busts, Player Wins!", GameConfig.singleHandResultLabelPosX, GameConfig.singleHandResultLabelPosY);
            chips += bet1 * 2;
            chipsLabel.setText("Chips: " + chips);
            bet1Pile.win();
            bet1 = 0;
            bet1Label.setText("Bet: " + bet1);
            handsWon++;
        } else if (playerHandValue > dealerHandValue) {
            showHandResultMessage(handResultLabel,"Player Wins!", GameConfig.singleHandResultLabelPosX, GameConfig.singleHandResultLabelPosY);
            chips += bet1 * 2;
            chipsLabel.setText("Chips: " + chips);
            bet1Pile.win();
            bet1 = 0;
            bet1Label.setText("Bet: " + bet1);
            handsWon++;
        } else if (playerHandValue < dealerHandValue) {
            showHandResultMessage(handResultLabel,"Dealer Wins!", GameConfig.singleHandResultLabelPosX, GameConfig.singleHandResultLabelPosY);
            bet1Pile.lose();
            bet1 = 0;
            bet1Label.setText("Bet: " + bet1);
        } else {
            showHandResultMessage(handResultLabel,"Push!", GameConfig.singleHandResultLabelPosX, GameConfig.singleHandResultLabelPosY);
            chips += bet1;
            chipsLabel.setText("Chips: " + chips);
            bet1Pile.push();
            bet1 = 0;
            bet1Label.setText("Bet: " + bet1);
        }
        checkGameOver();
    }

    /** Ends the game when the player can't afford even the smallest chip. */
    private void checkGameOver() {
        if (chips < GameConfig.smallestChipValue) {
            // Let the player see the result and the chips leaving first
            stage.addAction(Actions.sequence(
                Actions.delay(GameConfig.gameOverDelay),
                Actions.run(this::showGameOver)
            ));
        }
    }

    private void showGameOver() {
        TextureRegionDrawable background = new TextureRegionDrawable(gameplayAtlas.findRegion(RegionNames.BACKGROUND));
        Table overlay = new Table();
        overlay.setBackground(background.tint(new Color(0f, 0f, 0f, 0.8f)));
        viewport.fill(overlay);
        gameOverOverlay = overlay;
        overlay.setTouchable(Touchable.enabled); // blocks the table underneath

        Label titleLabel = new Label("Game over", skin);
        titleLabel.setFontScale(1.8f);
        overlay.add(titleLabel).padBottom(10).row();
        overlay.add(new Label("You ran out of chips. Hands won: " + handsWon, skin)).padBottom(25).row();

        TextButton newGameButton = new TextButton("New game", skin);
        newGameButton.getLabel().setFontScale(GameConfig.menuButtonFontScale);
        newGameButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });

        TextButton menuButton = new TextButton("Menu", skin);
        menuButton.getLabel().setFontScale(GameConfig.menuButtonFontScale);
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        overlay.add(newGameButton).width(GameConfig.menuButtonWidth).height(GameConfig.menuButtonHeight).padBottom(15).row();
        overlay.add(menuButton).width(GameConfig.menuButtonWidth).height(GameConfig.menuButtonHeight);
        stage.addActor(overlay);
    }

    private void checkHandResultSplitHand() {
        int playerHandValueFirstHand = Integer.parseInt(getHandValue(playerCardsFirstHand));
        int playerHandValueSecondHand = Integer.parseInt(getHandValue(playerCardsSecondHand));
        int dealerHandValue = Integer.parseInt(getHandValue(dealerCards));
        if (playerHandValueFirstHand > 21 || (playerHandValueFirstHand < dealerHandValue && dealerHandValue <= 21)) {
            showWhichHandMessage(handResultLabelFirstHand,"LOST!", GameConfig.firstHandResultLabelPosX, GameConfig.cardPosY);
            bet1Pile.lose();
            bet1 = 0;
            bet1Label.setText("Bet: " + bet1);
        } else if (dealerHandValue > 21 || playerHandValueFirstHand > dealerHandValue) {
            showWhichHandMessage(handResultLabelFirstHand,"WIN!", GameConfig.firstHandResultLabelPosX, GameConfig.cardPosY);
            chips += bet1 * 2;
            chipsLabel.setText("Chips: " + chips);
            bet1Pile.win();
            bet1 = 0;
            bet1Label.setText("Bet: " + bet1);
            handsWon++;
        } else {
            showWhichHandMessage(handResultLabelFirstHand,"PUSH!", GameConfig.firstHandResultLabelPosX, GameConfig.cardPosY);
            chips += bet1;
            chipsLabel.setText("Chips: " + chips);
            bet1Pile.push();
            bet1 = 0;
            bet1Label.setText("Bet: " + bet1);
        }
        if (playerHandValueSecondHand > 21 || (playerHandValueSecondHand < dealerHandValue && dealerHandValue <= 21)) {
            showWhichHandMessage(handResultLabelSecondHand,"LOST!", GameConfig.secondHandResultLabelPosX, GameConfig.cardPosY);
            bet2Pile.lose();
            bet2 = 0;
            bet2Label.setText("Bet: " + bet2);
        } else if (dealerHandValue > 21 || playerHandValueSecondHand > dealerHandValue) {
            showWhichHandMessage(handResultLabelSecondHand,"WIN!", GameConfig.secondHandResultLabelPosX, GameConfig.cardPosY);
            chips += bet2 * 2;
            chipsLabel.setText("Chips: " + chips);
            bet2Pile.win();
            bet2 = 0;
            bet2Label.setText("Bet: " + bet2);
            handsWon++;
        } else {
            showWhichHandMessage(handResultLabelSecondHand, "PUSH!", GameConfig.secondHandResultLabelPosX, GameConfig.cardPosY);
            chips += bet2;
            chipsLabel.setText("Chips: " + chips);
            bet2Pile.push();
            bet2 = 0;
            bet2Label.setText("Bet: " + bet2);
        }
        setChipButtonsEnabled(true);
        checkGameOver();
    }
    private void resetGame(Runnable callback) {
        handCounter = 0;
        endHand = false;
        playerCardsStartHand.clear();
        playerCardsFirstHand.clear();
        playerCardsSecondHand.clear();
        dealerCards.clear();


        for (Actor card : playerCardsActors) {
            card.addAction(Actions.sequence(
                Actions.moveTo(viewport.getLeft() - card.getWidth(), viewport.getTop(), 0.5f),
                Actions.run(card::remove)
            ));
        }
        playerCardsActors.clear();

        for (Actor card : dealerCardsActors) {
            card.addAction(Actions.sequence(
                Actions.moveTo(viewport.getLeft() - card.getWidth(), viewport.getTop(), 0.5f),
                Actions.run(card::remove)
            ));
        }
        dealerCardsActors.clear();

        if (playerHandValueLabelStartHand != null) {
            playerHandValueLabelStartHand.setText("");
        }
        if (dealerHandValueLabel != null) {
            dealerHandValueLabel.setText("");
        }
        if (handResultLabel != null) {
            handResultLabel.setText("");
        }
        if (playerHandValueLabelFirstHand != null) {
            playerHandValueLabelFirstHand.setText("");
        }
        if (playerHandValueLabelSecondHand != null) {
            playerHandValueLabelSecondHand.setText("");
        }
        if (handResultLabelFirstHand != null) {
            handResultLabelFirstHand.setText("");
        }
        if (handResultLabelSecondHand != null) {
            handResultLabelSecondHand.setText("");
        }
        if (bet2Label != null) {
            bet2Label.setText("");
        }
        if (CardDeck.getCardsLeftInDeck() < 20) {
            CardDeck.initDeck();
        }

        callback.run();
    }
    private void splitHand(Float posX, Float posY, ArrayList<Card> playerCards, Label playerHandValueLabel, Float handLabelPosX, Float startPosX, Float startPosY, Runnable callback) {
        Card card = playerCards.get(0);
        Image cardImage = createCardImage(card);
        cardImage.setPosition(startPosX, startPosY);
        playerCardsActors.add(cardImage);
        stage.addActor(cardImage);

        Action moveAction = Actions.moveTo(posX, posY, 0.8f);
        cardImage.addAction(Actions.sequence(moveAction, Actions.run(() -> {
            updateHandValue(playerHandValueLabel, playerCards, handLabelPosX);
            callback.run();
        })));
    }

    private static class PlacedChip {
        final Stack button;
        final int value;

        PlacedChip(Stack button, int value) {
            this.button = button;
            this.value = value;
        }
    }
}
