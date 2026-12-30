package net.solidhorizons.wartornextraction.world;

import static net.minecraft.world.level.block.Blocks.*;
import static net.solidhorizons.wartornextraction.world.Blueprint.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

final class LandSites {
    static void airbase(Blueprint b) {
        b.box(0, 0, 0, 176, 0, 94, COARSE_DIRT);
        perimeter(b, 176, 94, 96);
        b.box(6, 0, 10, 170, 0, 31, ASPHALT);
        b.box(7, 0, 32, 169, 0, 51, POLISHED_TUFF);
        b.box(91, 0, 52, 101, 0, 94, ASPHALT);
        b.box(9, 0, 12, 167, 0, 12, WHITE);
        b.box(9, 0, 29, 167, 0, 29, WHITE);
        for (int x = 10; x < 170; x += 8) {
            b.set(x, 0, 10, SEA_LANTERN);
            b.set(x, 0, 31, SEA_LANTERN);
            b.box(x, 0, 20, x+3, 0, 20, WHITE);
            b.box(x, 0, 41, x+3, 0, 41, YELLOW);
        }
        for (int z = 14; z <= 27; z += 2) {
            b.box(12, 0, z, 17, 0, z, WHITE);
            b.box(159, 0, z, 164, 0, z, WHITE);
        }
        for (int x : new int[]{28, 68}) {
            b.box(x, 0, 30, x, 0, 56, YELLOW);
            hangar(b, x, 54);
        }
        b.jet(27, 1, 68, RED);
        b.jet(65, 1, 40, RED);
        b.jet(116, 1, 40, NAVY);
        b.truck(69, 69);
        b.container(57, 1, 74, NAVY, "ordnance");
        b.container(70, 1, 74, RED, "supplies");
        b.truck(137, 40);
        tower(b, 109, 66, 14);
        quarters(b, 120, 55, 140, 72, true);
        b.helipad(154, 63);
        b.container(122, 1, 79, OLIVE, "supplies");
        b.container(133, 1, 79, NAVY, null);
        b.container(133, 5, 79, RED, null);
        b.exit(10, 41);
        b.exit(160, 83);
        b.guard(34, 1, 57);
        b.guard(69, 1, 63);
        b.guard(95, 1, 76);
        b.guard(134, 1, 62);
        b.guard(125, 1, 76);
        b.guard(91, 1, 29);
    }

    static void garrison(Blueprint b) {
        b.box(0, 0, 0, 100, 0, 80, COARSE_DIRT);
        perimeter(b, 100, 80, 50);
        b.box(45, 0, 0, 55, 0, 80, ASPHALT);
        b.box(5, 0, 37, 95, 0, 45, POLISHED_TUFF);
        for (int z = 2; z < 79; z += 7) b.box(50, 0, z, 50, 0, z+2, YELLOW);
        for (int x : new int[]{9, 91}) for (int z : new int[]{9, 71}) tower(b, x, z, 8);
        quarters(b, 17, 11, 40, 27, false);
        quarters(b, 23, 52, 41, 68, true);
        b.container(9, 1, 52, OLIVE, "supplies");
        b.container(9, 1, 58, RED, null);
        b.container(9, 5, 58, NAVY, null);
        b.helipad(73, 60);
        b.truck(30, 40);
        b.truck(78, 42);
        // Hardened command post with a side entrance, inner vault and accessible roof.
        b.box(61, 0, 11, 83, 0, 29, POLISHED_TUFF);
        b.frame(61, 1, 11, 83, 6, 29, STONE_BRICKS);
        b.frame(62, 1, 12, 82, 6, 28, DARK);
        b.box(60, 7, 10, 84, 7, 30, POLISHED_ANDESITE);
        b.frame(61, 8, 11, 83, 8, 29, STEEL);
        b.box(61, 1, 20, 62, 3, 22, AIR);
        b.box(67, 1, 28, 69, 3, 29, AIR);
        b.box(73, 1, 13, 73, 6, 24, POLISHED_TUFF);
        b.box(74, 1, 24, 81, 6, 24, DARK);
        b.box(77, 1, 24, 78, 3, 24, AIR);
        b.box(76, 4, 24, 79, 4, 24, YELLOW);
        b.box(65, 1, 15, 70, 1, 16, DARK_OAK_PLANKS);
        b.box(65, 2, 13, 70, 3, 13, BLACK);
        b.set(67, 2, 15, CARTOGRAPHY_TABLE);
        b.set(69, 2, 15, LANTERN);
        for (int x : new int[]{67, 78}) for (int z : new int[]{18, 26}) b.set(x, 7, z, SEA_LANTERN);
        b.cache(71, 1, 14, "supplies");
        b.cache(75, 1, 14, "ordnance");
        b.cache(80, 1, 14, "command");
        b.box(83, 1, 19, 84, 7, 19, STEEL);
        b.ladder(85, 1, 7, 19, Direction.EAST);
        b.box(75, 8, 19, 75, 17, 19, DARK);
        b.box(72, 14, 19, 78, 14, 19, STEEL);
        b.set(75, 18, 19, REDSTONE_TORCH);
        b.cache(64, 8, 14, "ordnance");
        for (int x : new int[]{34, 61}) {
            b.box(x, 1, 32, x+6, 1, 33, MUD_BRICKS);
            b.box(x+2, 2, 33, x+4, 2, 33, MUD_BRICKS);
            b.box(x, 1, 47, x+6, 1, 48, MUD_BRICKS);
        }
        b.exit(9, 30);
        b.exit(90, 51);
        b.guard(29, 1, 19);
        b.guard(43, 1, 44);
        b.guard(74, 1, 26);
        b.guard(78, 1, 19);
        b.guard(50, 1, 61);
        b.guard(73, 8, 21);
    }

    static void perimeter(Blueprint b, int endX, int endZ, int gate) {
        b.frame(3, 1, 3, endX-3, 1, endZ-3, STONE_BRICKS);
        var railingX = IRON_BARS.defaultBlockState().setValue(BlockStateProperties.WEST, true).setValue(BlockStateProperties.EAST, true);
        var railingZ = IRON_BARS.defaultBlockState().setValue(BlockStateProperties.NORTH, true).setValue(BlockStateProperties.SOUTH, true);
        for (int y = 2; y <= 3; y++) {
            for (int x = 4; x < endX-3; x++) {
                b.set(x, y, 3, railingX);
                b.set(x, y, endZ-3, railingX);
            }
            for (int z = 4; z < endZ-3; z++) {
                b.set(3, y, z, railingZ);
                b.set(endX-3, y, z, railingZ);
            }
        }
        for (int x : new int[]{3, endX-3})
            for (int z : new int[]{3, endZ-3}) b.box(x, 1, z, x, 4, z, DARK);
        for (int x = 3; x <= endX-3; x += 6)
            for (int z : new int[]{3, endZ-3}) b.box(x, 1, z, x, 4, z, DARK);
        for (int z = 3; z <= endZ-3; z += 6)
            for (int x : new int[]{3, endX-3}) b.box(x, 1, z, x, 4, z, DARK);
        for (int z : new int[]{3, endZ-3}) {
            b.box(gate-5, 1, z, gate+5, 4, z, AIR);
            for (int x : new int[]{gate-5, gate+5}) {
                b.box(x, 1, z-1, x, 5, z+1, STEEL);
                b.set(x, 6, z, SEA_LANTERN);
            }
            for (int x = gate-4; x <= gate+4; x++) b.set(x, 5, z, x % 2 == 0 ? YELLOW : BLACK);
        }
        // Breaches are alternative routes to the radios.
        b.box(3, 1, endZ/2-2, 3, 4, endZ/2+1, AIR);
        b.box(endX-3, 1, endZ/2+5, endX-3, 4, endZ/2+7, AIR);
    }

    static void hangar(Blueprint b, int x, int z) {
        b.box(x-16, 0, z-2, x+16, 0, z+27, SMOOTH_STONE);
        for (int i = -16; i <= 16; i++) {
            int roof = 9 + Math.min(5, (16-Math.abs(i))/2);
            b.box(x+i, 1, z+26, x+i, roof, z+26, STEEL);
            b.box(x+i, Math.abs(i) > 11 ? 1 : 9, z, x+i, roof, z, DARK);
            b.box(x+i, roof, z, x+i, roof, z+26, i % 9 == 0 ? WINDOW : STEEL);
            if (Math.abs(i) <= 11) b.set(x+i, 9, z, i % 2 == 0 ? YELLOW : BLACK);
            for (int k = 1; k < 26; k += 6) b.set(x+i, roof-1, z+k, DARK);
        }
        for (int s : new int[]{-1, 1}) {
            int side = x+s*16;
            b.box(side, 1, z, side, 8, z+26, STEEL);
            b.box(side, 5, z+1, side, 6, z+25, WINDOW);
            for (int k = 1; k < 26; k += 6) {
                b.box(side, 1, z+k, side, 9, z+k, DARK);
                b.set(x+s*9, 9, z+k, SEA_LANTERN);
            }
            b.box(side, 1, z+9, side, 3, z+11, AIR);
            b.box(x+s*12, 1, z+3, x+s*12, 7, z+3, YELLOW);
        }
        b.cache(x-14, 1, z+4, "ordnance");
        b.cache(x+14, 1, z+24, "supplies");
        b.box(x-10, 1, z+24, x-6, 1, z+24, SPRUCE_PLANKS);
        b.set(x-8, 2, z+24, GRINDSTONE);
        b.set(x-6, 2, z+24, LANTERN);
    }

    static void tower(Blueprint b, int x, int z, int h) {
        for (int dx : new int[]{-2, 2}) for (int dz : new int[]{-2, 2})
            b.box(x+dx, 1, z+dz, x+dx, h, z+dz, DARK);
        b.box(x-1, 1, z-1, x+1, h, z+1, STEEL);
        b.box(x-4, h, z-4, x+4, h, z+4, POLISHED_ANDESITE);
        b.frame(x-4, h+1, z-4, x+4, h+1, z+4, DARK);
        b.frame(x-4, h+2, z-4, x+4, h+3, z+4, WINDOW);
        b.box(x-5, h+4, z-5, x+5, h+4, z+5, STEEL);
        b.set(x, h+4, z, SEA_LANTERN);
        b.ladder(x, 1, h, z+2, Direction.SOUTH);
        b.cache(x+2, h+1, z-2, h > 10 ? "command" : "supplies");
        b.box(x-2, h+1, z-3, x+1, h+1, z-3, BLACK);
        b.set(x, h+2, z-3, WINDOW);
        for (int i = 5; i <= 11; i++) b.set(x, h+i, z, i % 2 == 1 ? RED : WHITE);
        b.set(x, h+12, z, REDSTONE_TORCH);
        if (h > 10) b.box(x-3, h+10, z, x+3, h+10, z, WHITE);
    }

    static void quarters(Blueprint b, int x, int z, int ex, int ez, boolean medical) {
        Block trim = medical ? RED : OLIVE;
        int cx = (x+ex)/2;
        b.box(x, 0, z, ex, 0, ez, SMOOTH_STONE);
        b.frame(x, 1, z, ex, 5, ez, medical ? WHITE : OLIVE);
        b.frame(x, 1, z, ex, 1, ez, DARK);
        for (int i = x+2; i < ex-2; i += 5)
            for (int k : new int[]{z, ez}) b.box(i, 2, k, i+2, 3, k, WINDOW);
        b.box(x-1, 6, z-1, ex+1, 6, ez+1, STEEL);
        b.frame(x-1, 6, z-1, ex+1, 6, ez+1, trim);
        for (int k : new int[]{z, ez}) {
            b.box(cx-1, 1, k, cx+1, 3, k, AIR);
            b.box(cx-1, 4, k, cx+1, 4, k, trim);
            b.set(cx, 5, k, trim);
        }
        for (int k = z+3; k < ez-1; k += 4) {
            b.set(cx, 6, k, SEA_LANTERN);
            for (int start : new int[]{x+1, ex-4}) {
                b.box(start, 1, k, start+3, 1, k+1, SMOOTH_STONE_SLAB);
                b.box(start, 1, k, start, 1, k+1, WHITE);
                b.set(start, 2, k+1, LANTERN);
            }
        }
        if (medical) {
            int cz = (z+ez)/2;
            b.box(cx-4, 6, cz-1, cx+4, 6, cz+1, RED);
            b.box(cx-1, 6, cz-4, cx+1, 6, cz+4, RED);
            b.box(cx-1, 6, cz, cx+1, 6, cz, SEA_LANTERN);
        }
        b.cache(x+2, 1, z+1, medical ? "infirmary" : "supplies");
        b.cache(ex-2, 1, ez-1, medical ? "infirmary" : "ordnance");
    }

    private LandSites() {}
}
