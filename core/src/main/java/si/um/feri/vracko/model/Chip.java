package si.um.feri.vracko.model;

import java.util.List;

import si.um.feri.vracko.assets.RegionNames;

/** The chips the player can bet with, smallest first. */
public enum Chip {
    TEN(10, RegionNames.CHIP10),
    TWENTY_FIVE(25, RegionNames.CHIP25),
    FIFTY(50, RegionNames.CHIP50),
    HUNDRED(100, RegionNames.CHIP100),
    FIVE_HUNDRED(500, RegionNames.CHIP500);

    public static final int SMALLEST_VALUE = TEN.value;

    private final int value;
    private final String texture;

    Chip(int value, String texture) {
        this.value = value;
        this.texture = texture;
    }

    public int getValue() {
        return value;
    }

    public String getTexture() {
        return texture;
    }

    public static int totalValue(List<Chip> chips) {
        int total = 0;
        for (Chip chip : chips) {
            total += chip.value;
        }
        return total;
    }
}
