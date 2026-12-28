package si.um.feri.vracko.model;

/** The rules of the game, independent of how it is drawn. */
public final class Rules {
    private static final int DEALER_STANDS_ON = 17;
    /** What the player gets back, as a multiple of the bet. Both include the bet itself. */
    private static final int WIN_PAYOUT = 2;
    private static final double BLACKJACK_PAYOUT = 2.5;

    private Rules() {
    }

    public static Outcome compare(Hand player, Hand dealer) {
        if (player.isBust()) {
            return Outcome.LOSE;
        }
        if (dealer.isBust() || player.getTotal() > dealer.getTotal()) {
            return Outcome.WIN;
        }
        return player.getTotal() == dealer.getTotal() ? Outcome.PUSH : Outcome.LOSE;
    }

    public static boolean dealerMustDraw(Hand dealer, boolean hitsSoft17) {
        int total = dealer.getTotal();
        return total < DEALER_STANDS_ON || (hitsSoft17 && total == DEALER_STANDS_ON && dealer.isSoft());
    }

    public static int winPayout(int bet) {
        return bet * WIN_PAYOUT;
    }

    /** Rounded down to whole chips. */
    public static int blackjackPayout(int bet) {
        return (int) (bet * BLACKJACK_PAYOUT);
    }
}
