package net.solidhorizons.wartornextraction.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

public final class MilitaryStructure extends Structure {
    public static final MapCodec<MilitaryStructure> CODEC = RecordCodecBuilder.mapCodec(i ->
            i.group(settingsCodec(i), Site.CODEC.fieldOf("site").forGetter(s -> s.site))
                    .apply(i, MilitaryStructure::new));
    public static final StructureType<MilitaryStructure> TYPE = () -> CODEC;
    private final Site site;

    public MilitaryStructure(StructureSettings settings, Site site) {
        super(settings);
        this.site = site;
    }

    public Site site() { return site; }

    @Override public StructureType<?> type() {
        return TYPE;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!context.couldValidBiomeExistOnTopOfChunkCenter()) return Optional.empty();
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        var generator = context.chunkGenerator();
        int sea = generator.getSeaLevel();
        // Sample the entire footprint before the start is accepted. Never request neighbouring chunks.
        int halfX = site.mainBase() ? 3 : 2;
        int halfZ = site.mainBase() ? 2 : 1;
        int[] heights = new int[(2*halfX+1)*(2*halfZ+1)];
        int i = 0;
        for (int dx = -halfX; dx <= halfX; dx++) {
            for (int dz = -halfZ; dz <= halfZ; dz++) {
                heights[i++] = generator.getFirstOccupiedHeight(x + dx * (site.length / 2) / halfX, z + dz * (site.width / 2) / halfZ,
                        Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            }
        }
        Arrays.sort(heights);
        int low = heights[0], median = heights[heights.length/2], high = heights[heights.length-1];
        int y;
        if (site == Site.CARRIER) {
            if (high > sea - 10) return Optional.empty();
            y = sea + 9;
        } else {
            y = Math.max(sea, median+1);
            if (median < sea - 1 || y-9 <= context.heightAccessor().getMinY()) return Optional.empty();
            if (site.mainBase()) {
                // Allow isolated stream beds and knolls. A broad slope, mountain or lake is still unsuitable.
                int last = heights.length-1;
                if (heights[3] < sea-5 || y-heights[3] > 14 || heights[last-3]-y > 14
                        || y-low > 32 || high-y > 25) return Optional.empty();
            } else if (low < sea-7 || high-low > 10) return Optional.empty();
        }
        if (y + Blueprint.TOP > context.heightAccessor().getMaxY()) return Optional.empty();
        var center = new BlockPos(x, y, z);
        boolean reverse = context.random().nextBoolean();
        return Optional.of(new GenerationStub(center, parts -> parts.addPiece(new SitePiece(site, center, reverse))));
    }
}
