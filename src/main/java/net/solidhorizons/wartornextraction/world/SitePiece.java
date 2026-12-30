package net.solidhorizons.wartornextraction.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.solidhorizons.wartornextraction.WarTornExtraction;

public final class SitePiece extends StructurePiece {
    public static final StructurePieceType TYPE = SitePiece::new;
    private final Site site;
    private final boolean reverse;
    private final boolean legacy;

    public SitePiece(Site site, BlockPos center, boolean reverse) {
        super(TYPE, 0, bounds(site, center));
        this.site = site;
        this.reverse = reverse;
        this.legacy = false;
    }

    private static BoundingBox bounds(Site site, BlockPos center) {
        int dx = site.length / 2 + site.shoulder;
        int dz = site.width / 2 + site.shoulder;
        return new BoundingBox(center.getX() - dx, center.getY() + Blueprint.BOTTOM, center.getZ() - dz,
                center.getX() + dx, center.getY() + Blueprint.TOP, center.getZ() + dz);
    }

    private SitePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(TYPE, tag);
        site = tag.read("Site", Site.CODEC).orElseThrow();
        reverse = tag.getBooleanOr("Reverse", false);
        legacy = tag.getIntOr("Layout", 1) == 1 && site.mainBase();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.store("Site", Site.CODEC, site);
        tag.putBoolean("Reverse", reverse);
        tag.putInt("Layout", legacy ? 1 : 2);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                            BoundingBox chunk, ChunkPos chunkPos, BlockPos reference) {
        Blueprint plan = legacy ? Blueprint.original(site) : Blueprint.forSite(site);
        int shoulder = (boundingBox.getXSpan()-plan.length)/2;
        int base = boundingBox.minY() - Blueprint.BOTTOM;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Math.max(chunk.minX(), boundingBox.minX()); x <= Math.min(chunk.maxX(), boundingBox.maxX()); x++) {
            int u = (reverse ? boundingBox.maxX() - x : x - boundingBox.minX()) - shoulder;
            for (int z = Math.max(chunk.minZ(), boundingBox.minZ()); z <= Math.min(chunk.maxZ(), boundingBox.maxZ()); z++) {
                int v = (reverse ? boundingBox.maxZ() - z : z - boundingBox.minZ()) - shoulder;
                if (site != Site.CARRIER && !grade(level, pos, x, base, z, u, v, plan, shoulder)) continue;
                BlockState[] column = plan.column(u, v);
                if (column == null) continue;
                for (int j = 0; j < column.length; j++) {
                    BlockState state = column[j];
                    if (state == null) continue;
                    pos.set(x, base + Blueprint.BOTTOM + j, z);
                    if (!chunk.isInside(pos) || !level.isInsideBuildHeight(pos)) continue;
                    level.setBlock(pos, reverse ? state.rotate(Rotation.CLOCKWISE_180) : state, Block.UPDATE_CLIENTS);
                    if (state.is(Blocks.BARREL)) {
                        String cache = plan.lootAt(u, j + Blueprint.BOTTOM, v);
                        RandomizableContainer.setBlockEntityLootTable(level, random, pos.immutable(),
                                ResourceKey.create(Registries.LOOT_TABLE, WarTornExtraction.id("chests/" + cache)));
                    }
                }
            }
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        // A guard belongs to a single chunk. No mutable "already spawned" flag shared between generation threads.
        for (var guard : plan.guards()) {
            BlockPos at = absolute(guard.pos(), base, shoulder);
            if (!chunk.isInside(at)) continue;
            var mob = guard.role().create(level, at, absolute(guard.waypoint(), base, shoulder), random.nextFloat()*360);
            if (mob != null) level.addFreshEntityWithPassengers(mob);
        }
    }

    private BlockPos absolute(BlockPos pos, int base, int shoulder) {
        int dx = pos.getX()+shoulder, dz = pos.getZ()+shoulder;
        return new BlockPos(reverse ? boundingBox.maxX()-dx : boundingBox.minX()+dx,
                base+pos.getY(), reverse ? boundingBox.maxZ()-dz : boundingBox.minZ()+dz);
    }

    // Cut high spots, support low ones and blend the outer shoulder into the natural terrain.
    private boolean grade(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int base, int z, int u, int v,
                          Blueprint plan, int shoulder) {
        int edge = Math.max(Math.max(-u, u - plan.length + 1), Math.max(-v, v - plan.width + 1));
        // Features run after terrain generation, when the final heightmaps have been primed.
        int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - 1;
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        // Structure placement runs after vegetation. A canopy must never become the foundation.
        while (floor > level.getMinY()) {
            var surface = level.getBlockState(pos.set(x, floor, z));
            if (surface.is(BlockTags.BLOCKS_MOTION_IN_HEIGHTMAP) && !surface.is(BlockTags.LOGS) && !surface.is(BlockTags.LEAVES)
                    && !surface.is(Blocks.BAMBOO) && !surface.is(Blocks.BEE_NEST)) break;
            floor--;
        }
        int target = edge <= 0 ? base : base + (floor - base) * edge / shoulder;
        if (edge > 0 && edge == shoulder) return false;
        int low = Math.max(level.getMinY()+1, Math.min(floor+1, target-1));
        for (int y = low; y <= Math.max(top, target); y++) {
            Block block = y > target ? Blocks.AIR : y == target ? Blocks.PACKED_MUD : Blocks.STONE;
            level.setBlock(pos.set(x, y, z), block.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        return edge <= 0;
    }
}
