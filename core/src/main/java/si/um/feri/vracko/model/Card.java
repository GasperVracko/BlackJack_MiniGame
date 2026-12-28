package si.um.feri.vracko.model;

public class Card {
    /** An ace starts as 11; Hand counts it as 1 where 11 would bust. */
    public static final int ACE_VALUE = 11;
    /** The value of 10, J, Q and K. */
    public static final int TEN_VALUE = 10;

    private final int value;
    private final String texture;

    public Card(int value, String texture) {
        this.value = value;
        this.texture = texture;
    }
    public int getValue() {
        return value;
    }
    public String getTexture() {
        return texture;
    }
}

