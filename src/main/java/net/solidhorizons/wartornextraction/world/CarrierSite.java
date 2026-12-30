package net.solidhorizons.wartornextraction.world;

import static net.minecraft.world.level.block.Blocks.*;
import static net.solidhorizons.wartornextraction.world.Blueprint.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

/** Waterline at -8. The hangar deck and its two stairwells are entirely above the waterline. */
final class CarrierSite {
    static int deckHalfWidth(int x) {
        return Math.min(24, Math.min(16+x, 5+(172-x)/2));
    }

    static void build(Blueprint b) {
        for (int x = 0; x <= 172; x++) {
            int half = deckHalfWidth(x);
            b.box(x, 0, 24-half, x, 0, 24+half, DARK);
            b.set(x, 0, 24-half, STEEL);
            b.set(x, 0, 24+half, STEEL);
            if (x % 8 == 0) {
                b.set(x, 0, 25-half, SEA_LANTERN);
                b.set(x, 0, 23+half, SEA_LANTERN);
            }
            if (x < 2 || x > 170) continue;
            for (int y = -13; y < 0; y++) {
                int hull = Math.max(1, half - 2 - (-y)/3 - Math.max(0, -y-9));
                Block paint = y < -8 ? RED : y == -8 ? BLACK : y == -2 ? DARK : STEEL;
                // Solid underwater hull. Hollow out the maintenance deck only where there is headroom.
                if (y <= -6 || x <= 4 || x >= 158) {
                    b.box(x, y, 24-hull, x, y, 24+hull, paint);
                } else {
                    b.box(x, y, 24-hull, x, y, 24+hull, AIR);
                    for (int side : new int[]{-1, 1}) {
                        b.set(x, y, 24+side*hull, y == -4 && x % 4 == 0 ? WINDOW : paint);
                        if (x % 12 == 0) b.set(x, y, 24+side*(hull-1), POLISHED_TUFF);
                    }
                }
            }
        }
        // Open sea access on both sides. A backing column supports each ladder down to the water.
        for (int x : new int[]{18, 123}) for (int side : new int[]{-1, 1}) {
            int z = 24+side*22;
            b.box(x-2, -9, z, x+2, 0, z, DARK);
            b.box(x-2, -8, z+side, x+2, -8, z+side, STEEL);
            b.box(x-1, 0, z+side*2, x+1, 0, z+side*2, AIR);
            b.ladder(x, -7, 0, z+side, side > 0 ? Direction.SOUTH : Direction.NORTH);
            b.set(x-1, 0, z, YELLOW);
            b.set(x+1, 0, z, YELLOW);
            for (int i : new int[]{-2, 2}) b.set(x+i, -6, z+side, SEA_LANTERN);
        }
        // Below-deck aircraft workshops, crew stores and a bulkhead-protected magazine.
        for (int x = 12; x < 152; x += 8) {
            for (int z : new int[]{12, 24, 36}) b.set(x, -1, z, SEA_LANTERN);
            b.box(x, -6, 24, x+3, -6, 24, YELLOW);
        }
        for (int x : new int[]{40, 82, 118}) {
            b.box(x, -5, 4, x, -1, 44, POLISHED_TUFF);
            b.box(x, -5, 21, x, -2, 27, AIR);
            b.box(x, -5, 10, x, -3, 12, AIR);
            b.box(x, -5, 36, x, -3, 38, AIR);
            b.box(x, -1, 21, x, -1, 27, YELLOW);
        }
        b.container(16, -5, 9, OLIVE, "supplies");
        b.container(16, -5, 34, NAVY, "infirmary");
        b.jet(61, -5, 24, YELLOW);
        b.container(94, -5, 10, RED, "ordnance");
        b.container(94, -5, 30, STEEL, "infirmary");
        b.container(94, -5, 36, NAVY, null);
        b.cache(144, -5, 17, "command");
        b.cache(144, -5, 31, "ordnance");
        b.guard(31, -5, 25);
        b.guard(78, -5, 16);
        b.guard(111, -5, 24);
        b.guard(139, -5, 22);

        // Painted catapult tracks and arresting cables.
        for (int x = 8; x <= 157; x++) {
            if (deckHalfWidth(x) > 17) b.set(x, 0, 7, WHITE);
            b.set(x, 0, 25, WHITE);
            if (x % 8 < 4) b.set(x, 0, 16, YELLOW);
            if (x > 92) {
                if (deckHalfWidth(x) > 13) b.set(x, 0, 11, BLACK);
                b.set(x, 0, 21, BLACK);
            }
        }
        for (int x : new int[]{26, 30, 34, 38}) b.box(x, 0, 8, x, 0, 24, BLACK);
        b.jet(57, 1, 15, NAVY);
        b.jet(116, 1, 15, YELLOW);
        b.jet(60, 1, 36, NAVY);
        b.helipad(22, 35);
        b.exit(12, 16);
        b.exit(139, 34);
        for (int x : new int[]{32, 127}) {
            b.frame(x-1, 0, 29, x+7, 0, 35, YELLOW);
            b.box(x, -5, 30, x+5, 0, 34, AIR);
            for (int i = 0; i < 6; i++) b.box(x+i, -5, 30, x+i, -5+i, 34, POLISHED_ANDESITE);
        }
        bridge(b);
        b.guard(43, 1, 25);
        b.guard(106, 1, 30);
        b.guard(89, 8, 39);
        b.guard(144, 1, 13);
    }

    private static void bridge(Blueprint b) {
        b.frame(77, 1, 35, 101, 6, 44, STEEL);
        b.frame(77, 3, 35, 101, 3, 44, WINDOW);
        b.box(81, 1, 35, 83, 3, 35, AIR);
        b.box(100, 1, 39, 101, 3, 40, AIR);
        b.box(76, 7, 34, 102, 7, 45, DARK);
        b.frame(79, 8, 36, 98, 8, 43, STEEL);
        b.frame(79, 9, 36, 98, 11, 43, WINDOW);
        b.box(78, 12, 35, 99, 12, 44, STEEL);
        b.box(80, 8, 37, 97, 8, 37, DARK);
        for (int x = 81; x < 97; x += 3) {
            b.set(x, 9, 37, BLACK);
            b.set(x, 12, 39, SEA_LANTERN);
            b.set(x, 7, 39, SEA_LANTERN);
        }
        b.box(86, 1, 42, 86, 7, 42, POLISHED_ANDESITE);
        b.ladder(86, 1, 7, 41, Direction.NORTH);
        b.cache(80, 8, 42, "command");
        b.cache(98, 1, 42, "ordnance");
        b.box(89, 13, 39, 90, 24, 40, DARK);
        b.box(84, 18, 39, 95, 18, 40, STEEL);
        b.box(87, 22, 39, 92, 22, 40, STEEL);
        b.set(89, 25, 39, REDSTONE_TORCH);
        b.box(80, 13, 38, 84, 14, 42, DARK);
        b.box(80, 15, 39, 84, 17, 41, WHITE);
        b.box(81, 18, 40, 83, 18, 40, WHITE);
    }

    private CarrierSite() {}
}
