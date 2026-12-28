package si.um.feri.vracko.assets;

public class RegionNames {
    public static final String BACKGROUND = "background";
    public static final String CARD_BACK = "card_back";

    public static final String CHIP10 = "blackjack_chip10";
    public static final String CHIP25 = "blackjack_chip25";
    public static final String CHIP50 = "blackjack_chip50";
    public static final String CHIP100 = "blackjack_chip100";
    public static final String CHIP500 = "blackjack_chip500";

    private RegionNames() {
    }

    /** For example card("spades", "K") or card("hearts", "07"). */
    public static String card(String suit, String rank) {
        return "card_" + suit + rank;
    }
}
