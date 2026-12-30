package net.solidhorizons.wartornextraction.logic;

public final class ExtractionRules {
    public static final int TICKS = 10 * 20;
    public static final int RADIUS = 3;

    // The square is marked in the floor. Jumping inside it is allowed.
    public static boolean inside(int x, int y, int z) {
        return x >= -RADIUS && x <= RADIUS && z >= -RADIUS && z <= RADIUS && y >= 0 && y <= 2;
    }

    public static int secondsLeft(int remainingTicks) {
        return Math.ceilDiv(remainingTicks, 20);
    }

    private ExtractionRules() {}
}
