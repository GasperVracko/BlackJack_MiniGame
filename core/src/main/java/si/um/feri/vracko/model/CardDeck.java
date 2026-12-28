package si.um.feri.vracko.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import si.um.feri.vracko.assets.RegionNames;

/** One or more 52-card decks shuffled together. */
public class CardDeck {
    private static final String[] SUITS = {"clubs", "diamonds", "hearts", "spades"};
    private static final String[] RANKS = {"02", "03", "04", "05", "06", "07", "08", "09", "10", "J", "Q", "K", "A"};
    private static final int[] VALUES = {2, 3, 4, 5, 6, 7, 8, 9, 10, 10, 10, 10, 11};

    private final List<Card> cards = new ArrayList<>();

    public CardDeck(int numOfDecks) {
        for (int deck = 0; deck < numOfDecks; deck++) {
            for (String suit : SUITS) {
                for (int i = 0; i < RANKS.length; i++) {
                    cards.add(new Card(VALUES[i], RegionNames.card(suit, RANKS[i])));
                }
            }
        }
        Collections.shuffle(cards);
    }

    public Card draw() {
        return cards.remove(cards.size() - 1);
    }

    public int getCardsLeft() {
        return cards.size();
    }
}
