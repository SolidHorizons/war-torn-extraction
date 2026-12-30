package net.solidhorizons.wartornextraction.world;

import static net.minecraft.world.level.block.Blocks.*;

import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.solidhorizons.wartornextraction.WarTornExtraction;
import net.solidhorizons.wartornextraction.logic.ExtractionRules;

/** Local coordinates. Y=0 is the ground or flight deck. Null leaves existing terrain or water intact. */
final class Blueprint {
    static final int BOTTOM = -16, TOP = 30;
    static final Block STEEL = CONCRETE.pick(DyeColor.LIGHT_GRAY);
    static final Block DARK = CONCRETE.pick(DyeColor.GRAY);
    static final Block BLACK = CONCRETE.pick(DyeColor.BLACK);
    static final Block WHITE = CONCRETE.pick(DyeColor.WHITE);
    static final Block RED = CONCRETE.pick(DyeColor.RED);
    static final Block YELLOW = CONCRETE.pick(DyeColor.YELLOW);
    static final Block LIME = CONCRETE.pick(DyeColor.LIME);
    static final Block OLIVE = DYED_TERRACOTTA.pick(DyeColor.GREEN);
    static final Block NAVY = CONCRETE.pick(DyeColor.BLUE);
    static final Block WINDOW = STAINED_GLASS.pick(DyeColor.CYAN);
    static final Block ASPHALT = DYED_TERRACOTTA.pick(DyeColor.GRAY);
    static final Block SLAB = CONCRETE_SLAB.pick(DyeColor.LIGHT_GRAY);
    private final BlockState[][] columns;
    private final Map<BlockPos, String> loot = new HashMap<>();
    record Guard(BlockPos pos, GuardRole role, BlockPos waypoint) {}
    private final List<Guard> guards = new ArrayList<>();
    final int length, width;
    private static final Map<Site, Blueprint> PLANS = new ConcurrentHashMap<>();
    private static final Map<Site, Blueprint> ORIGINAL = new ConcurrentHashMap<>();

    private Blueprint(int length, int width) {
        this.length = length;
        this.width = width;
        columns = new BlockState[length * width][];
    }

    static Blueprint forSite(Site site) {
        return PLANS.computeIfAbsent(site, key -> {
            var b = new Blueprint(key.length, key.width);
            switch (key) {
                case AIRBASE -> MainBases.airbase(b);
                case GARRISON -> MainBases.garrison(b);
                case CARRIER -> FleetCarrier.build(b);
                default -> Outposts.build(b, key);
            }
            return b;
        });
    }

    // Outstanding chunks of a saved 1.0 start must still generate with its original footprint.
    static Blueprint original(Site site) {
        return ORIGINAL.computeIfAbsent(site, key -> {
            var b = switch (key) {
                case AIRBASE -> new Blueprint(177,95);
                case GARRISON -> new Blueprint(101,81);
                case CARRIER -> new Blueprint(173,49);
                default -> throw new IllegalArgumentException("Unknown legacy site " + key);
            };
            switch (key) {
                case AIRBASE -> LandSites.airbase(b);
                case GARRISON -> LandSites.garrison(b);
                case CARRIER -> CarrierSite.build(b);
                default -> throw new IllegalArgumentException();
            }
            return b;
        });
    }

    BlockState[] column(int x, int z) { return columns[x * width + z]; }
    String lootAt(int x, int y, int z) { return loot.get(new BlockPos(x, y, z)); }
    List<Guard> guards() { return guards; }
    void guard(int x, int y, int z) { guard(x, y, z, GuardRole.CROSSBOW); }

    void guard(int x, int y, int z, GuardRole role) {
        var pos = new BlockPos(x,y,z);
        guards.add(new Guard(pos, role, pos));
    }

    void patrol(int x, int y, int z, int toX, int toZ) {
        guards.add(new Guard(new BlockPos(x,y,z), GuardRole.PATROL, new BlockPos(toX,y,toZ)));
    }

    void set(int x, int y, int z, BlockState state) {
        if (x < 0 || z < 0 || x >= length || z >= width || y < BOTTOM || y > TOP) {
            throw new IllegalArgumentException(length + "x" + width + " outside plan: " + x + ", " + y + ", " + z);
        }
        int index = x * width + z;
        if (columns[index] == null) columns[index] = new BlockState[TOP - BOTTOM + 1];
        columns[index][y - BOTTOM] = state;
    }

    void set(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    void box(int x, int y, int z, int endX, int endY, int endZ, Block block) {
        for (int i = x; i <= endX; i++)
            for (int k = z; k <= endZ; k++)
                for (int j = y; j <= endY; j++) set(i, j, k, block);
    }

    void frame(int x, int y, int z, int endX, int endY, int endZ, Block block) {
        box(x, y, z, endX, endY, z, block);
        box(x, y, endZ, endX, endY, endZ, block);
        box(x, y, z, x, endY, endZ, block);
        box(endX, y, z, endX, endY, endZ, block);
    }

    void ladder(int x, int from, int to, int z, Direction facing) {
        for (int y = from; y <= to; y++) set(x, y, z, LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing));
    }

    void cache(int x, int y, int z, String table) {
        set(x, y, z, BARREL);
        loot.put(new BlockPos(x, y, z), table);
    }

    void exit(int x, int z) {
        int r = ExtractionRules.RADIUS;
        box(x-r, 0, z-r, x+r, 0, z+r, DARK);
        frame(x-r, 0, z-r, x+r, 0, z+r, LIME);
        for (int a : new int[]{-1, 1}) for (int b : new int[]{-1, 1}) {
            set(x+r*a, 0, z+r*b, SEA_LANTERN);
            for (int i = 1; i < r; i++) set(x+i*a, 0, z+i*b, WHITE);
        }
        set(x, 1, z, BuiltInRegistries.BLOCK.getValue(WarTornExtraction.id(WarTornExtraction.EXIT)));
        // A striped signal mast and a swallowtail pennant, visible from outside the site.
        for (int h = 1; h <= 10; h++) set(x+4, h, z+3, h % 3 == 0 ? WHITE : DARK);
        box(x+1, 8, z+3, x+3, 10, z+3, LIME);
        set(x, 8, z+3, LIME);
        set(x, 10, z+3, LIME);
        set(x+4, 11, z+3, SEA_LANTERN);
        set(x+4, 12, z+3, STAINED_GLASS.pick(DyeColor.LIME));
    }

    void helipad(int x, int z) {
        box(x-8, 0, z-8, x+8, 0, z+8, DARK);
        for (int i = -7; i <= 7; i++) for (int k = -7; k <= 7; k++) {
            double r = Math.hypot(i, k);
            if (r >= 6.5 && r < 7.5) set(x+i, 0, z+k, YELLOW);
        }
        for (int s : new int[]{-1, 1}) {
            box(x+2*s, 0, z-3, x+2*s, 0, z+3, WHITE);
            for (int t : new int[]{-1, 1}) set(x+8*s, 0, z+8*t, SEA_LANTERN);
        }
        box(x-2, 0, z, x+2, 0, z, WHITE);
    }

    // Parked twin-engine aircraft. Swept wings, separate intakes, canopies and vertical stabilisers.
    void jet(int x, int y, int z, Block trim) {
        box(x-7, y+1, z-1, x+5, y+1, z+1, STEEL);
        box(x-6, y+2, z, x+6, y+2, z, STEEL);
        box(x+6, y+1, z, x+8, y+1, z, STEEL);
        set(x+9, y+1, z, SLAB);
        box(x+2, y+2, z, x+5, y+2, z, WINDOW);
        box(x+3, y+3, z, x+4, y+3, z, WINDOW);
        set(x+5, y, z, BLACK);
        for (int side : new int[]{-1, 1}) {
            set(x-2, y, z+2*side, BLACK);
            for (int i = 2; i <= 7; i++) {
                box(x-4, y+1, z+i*side, x+3-i, y+1, z+i*side, i == 7 ? trim : SLAB);
            }
            box(x-7, y+1, z+2*side, x-6, y+1, z+2*side, STEEL);
            set(x-7, y+1, z+3*side, SLAB);
            box(x-7, y+2, z+side, x-6, y+3, z+side, STEEL);
            set(x-7, y+4, z+side, trim);
            set(x-8, y+1, z+side, POLISHED_BLACKSTONE);
            set(x+1, y+1, z+2*side, BLACK);
        }
    }

    void truck(int x, int z) {
        box(x-4, 2, z-1, x+4, 2, z+1, DARK);
        box(x-4, 3, z-1, x, 4, z+1, OLIVE);
        box(x-4, 4, z, x, 4, z, DRIED_KELP_BLOCK);
        box(x+2, 3, z-1, x+3, 3, z+1, WINDOW);
        box(x+1, 4, z-1, x+3, 4, z+1, OLIVE);
        set(x+4, 3, z, OLIVE);
        for (int i : new int[]{-1, 1}) {
            for (int wheel : new int[]{-3,-1,3}) set(x+wheel, 1, z+i, BLACK);
            set(x+4, 2, z+i, YELLOW);
            set(x-4, 2, z+i, RED);
        }
    }

    void container(int x, int y, int z, Block paint, String table) {
        box(x, y, z, x+9, y+3, z+4, paint);
        box(x, y, z+1, x+8, y+2, z+3, AIR);
        for (int i = 0; i <= 9; i += 3) {
            for (int k : new int[]{0, 4}) box(x+i, y, z+k, x+i, y+3, z+k, DARK);
        }
        box(x+9, y+1, z+1, x+9, y+2, z+3, STEEL);
        if (table != null) cache(x+7, y, z+2, table);
    }
}
