package si.um.feri.vracko.model;

import java.util.ArrayList;
import java.util.List;

/** The cards of one player or dealer hand and what they are worth. */
public class Hand {
    /** The best total. Anything above it is a bust. */
    public static final int LIMIT = 21;
    /** The number of cards everyone starts with. */
    private static final int STARTING_CARDS = 2;
    private static final int LOW_ACE_VALUE = 1;
    private static final int HIGH_ACE_BONUS = Card.ACE_VALUE - LOW_ACE_VALUE;

    private final List<Card> cards = new ArrayList<>();

    public void add(Card card) {
        cards.add(card);
    }

    public Card get(int index) {
        return cards.get(index);
    }

    public Card removeFirst() {
        return cards.remove(0);
    }

    public int size() {
        return cards.size();
    }

    public void clear() {
        cards.clear();
    }

    /** The best total: aces count as 11, or as 1 where 11 would bust the hand. */
    public int getTotal() {
        return isSoft() ? hardTotal() + HIGH_ACE_BONUS : hardTotal();
    }

    /** True if an ace counts as 11. At most one can, because two would already be 22. */
    public boolean isSoft() {
        return hasAce() && hardTotal() + HIGH_ACE_BONUS <= LIMIT;
    }

    public boolean isBust() {
        return getTotal() > LIMIT;
    }

    public boolean isTwentyOne() {
        return getTotal() == LIMIT;
    }

    /** True until the player takes another card. */
    public boolean isStartingHand() {
        return cards.size() == STARTING_CARDS;
    }

    /** 21 with only two cards. */
    public boolean isBlackjack() {
        return isStartingHand() && isTwentyOne();
    }

    public boolean isPair() {
        return isStartingHand() && cards.get(0).getValue() == cards.get(1).getValue();
    }

    /** The total with every ace counted as 1. */
    private int hardTotal() {
        int total = 0;
        for (Card card : cards) {
            total += card.getValue() == Card.ACE_VALUE ? LOW_ACE_VALUE : card.getValue();
        }
        return total;
    }

    private boolean hasAce() {
        for (Card card : cards) {
            if (card.getValue() == Card.ACE_VALUE) {
                return true;
            }
        }
        return false;
    }
}
