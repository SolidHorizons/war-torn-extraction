package net.solidhorizons.wartornextraction.platform;

import static net.solidhorizons.wartornextraction.WarTornExtraction.*;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.solidhorizons.wartornextraction.Extraction;
import net.solidhorizons.wartornextraction.world.GuardRole;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.solidhorizons.wartornextraction.world.MilitaryStructure;
import net.solidhorizons.wartornextraction.world.SitePiece;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(MOD_ID)
public final class ExtractionNeoForge {
    public ExtractionNeoForge(IEventBus modBus) {
        DeferredRegister<Block> blocks = DeferredRegister.create(Registries.BLOCK, MOD_ID);
        DeferredRegister<Item> items = DeferredRegister.create(Registries.ITEM, MOD_ID);
        DeferredRegister<StructureType<?>> structures = DeferredRegister.create(Registries.STRUCTURE_TYPE, MOD_ID);
        DeferredRegister<StructurePieceType> pieces = DeferredRegister.create(Registries.STRUCTURE_PIECE, MOD_ID);

        DeferredRegister<EntityType<?>> entities = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
        for (GuardRole role : GuardRole.values()) entities.register(role.entityName(), role::registerType);
        entities.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent event) -> {
            for (GuardRole role : GuardRole.values()) event.put(role.type(), role.attributes());
        });
        if (FMLEnvironment.getDist() == Dist.CLIENT) NeoForgeClient.init(modBus);

        var home = blocks.register(HOME, () -> station(false));
        blocks.register(EXIT, () -> station(true));
        var station = items.register(HOME, () -> new BlockItem(home.get(),
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(HOME))).useBlockDescriptionPrefix()));
        structures.register("military_site", () -> MilitaryStructure.TYPE);
        pieces.register("site", () -> SitePiece.TYPE);
        blocks.register(modBus);
        items.register(modBus);
        structures.register(modBus);
        pieces.register(modBus);
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> GuardRole.onJoin(event.getEntity()));

        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey().equals(TAB)) event.accept(station.get());
        });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) -> {
            if (event.getEntity() instanceof ServerPlayer player) Extraction.tick(player);
        });
    }
}
