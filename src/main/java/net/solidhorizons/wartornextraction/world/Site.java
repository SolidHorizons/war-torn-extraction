package net.solidhorizons.wartornextraction.world;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum Site implements StringRepresentable {
    AIRBASE(253, 209, 8, 4),
    GARRISON(221, 211, 8, 5),
    CARRIER(263, 101, 0, 5),
    CHECKPOINT(39, 29, 4, 1),
    FIELD_CLINIC(45, 33, 4, 1),
    CRASH_SITE(49, 37, 4, 1),
    RELAY(43, 41, 4, 2),
    FUEL_DEPOT(55, 43, 4, 2),
    CONVOY(73, 29, 4, 2),
    WATCH_POST(41, 43, 4, 2),
    ARTILLERY(63, 49, 4, 3),
    SUPPLY_YARD(61, 51, 4, 3),
    BUNKER(51, 47, 4, 3);

    public static final EnumCodec<Site> CODEC = StringRepresentable.fromEnum(Site::values);
    final int length;
    final int width;
    final int shoulder;

    private final int difficulty;

    Site(int length, int width, int shoulder, int difficulty) {
        // Vanilla only registers references within eight chunks of the start chunk.
        if (length % 2 == 0 || width % 2 == 0 || Math.max(length, width) / 2 + shoulder > 135)
            throw new IllegalArgumentException("Invalid footprint");
        this.length = length;
        this.width = width;
        this.shoulder = shoulder;
        this.difficulty = difficulty;
    }

    public int length() { return length; }
    public int width() { return width; }
    public int difficulty() { return difficulty; }
    public boolean mainBase() { return difficulty >= 4; }

    public Component label() {
        // Dedicated servers can resolve component text without the client language pack.
        return Component.translatableWithFallback("area.wartornextraction." + getSerializedName(),
                name().replace('_', ' ') + "  |  Threat %s/5", difficulty);
    }

    @Override public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
