package net.solidhorizons.wartornextraction;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class WarTornExtraction {
    public static final String MOD_ID = "wartornextraction";
    public static final String HOME = "return_station";
    public static final String EXIT = "extraction_radio";
    public static final ResourceKey<CreativeModeTab> TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("functional_blocks"));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Block station(boolean exit) {
        var settings = BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, id(exit ? EXIT : HOME)))
                .sound(SoundType.METAL).noOcclusion().lightLevel(state -> exit ? 14 : 8)
                .pushReaction(PushReaction.IMMOVEABLE);
        // A field radio stays with its site. Only the player's home station can be harvested.
        if (exit) settings.strength(-1.0F, 3600000.0F).noLootTable();
        else settings.strength(3.0F, 8.0F).requiresCorrectToolForDrops();
        return new RadioBlock(settings, exit);
    }

    private WarTornExtraction() {}
}
