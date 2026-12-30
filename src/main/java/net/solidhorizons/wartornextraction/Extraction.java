package net.solidhorizons.wartornextraction;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import net.solidhorizons.wartornextraction.logic.ExtractionRules;
import net.solidhorizons.wartornextraction.world.MilitaryStructure;
import net.solidhorizons.wartornextraction.world.Site;

public final class Extraction {
    private static final String KEY = WarTornExtraction.MOD_ID + ":home";
    private static final TagKey<Structure> SITES = TagKey.create(Registries.STRUCTURE, WarTornExtraction.id("military_sites"));
    private static final TagKey<Structure> MAIN = TagKey.create(Registries.STRUCTURE, WarTornExtraction.id("main_bases"));
    private static final TagKey<Structure> SMALL = TagKey.create(Registries.STRUCTURE, WarTornExtraction.id("outposts"));
    private static final Map<ServerPlayer, Visit> VISITS = new WeakHashMap<>();
    private record Visit(BlockPos last, Site site) {}

    // Only the binding is saved. A new connection or respawn can never resume an old countdown.
    private static final Map<ServerPlayer, Session> ACTIVE = new WeakHashMap<>();

    private record Session(BlockPos radio, BlockPos home, int ticks, float health, float absorption) {
        Session next(ServerPlayer player) {
            return new Session(radio, home, ticks - 1, player.getHealth(), player.getAbsorptionAmount());
        }
    }

    public static Optional<BlockPos> home(ServerPlayer player) {
        return player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG)
                .getLong(KEY).map(BlockPos::of);
    }

    private static void message(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable("message.wartornextraction." + key, args), true);
    }

    private static boolean usable(ServerPlayer player) {
        return player.isAlive() && !player.isRemoved() && !player.isSpectator()
                && !player.isPassenger() && !player.isSleeping() && player.level().dimension() == Level.OVERWORLD;
    }

    private static boolean landingClear(ServerLevel level, BlockPos pos) {
        return level.isInWorldBounds(pos) && level.isInWorldBounds(pos.above(2))
                && level.getWorldBorder().isWithinBounds(pos)
                && level.getBlockState(pos).is(BuiltInRegistries.BLOCK.getValue(WarTornExtraction.id(WarTornExtraction.HOME)))
                && level.isEmptyBlock(pos.above()) && level.isEmptyBlock(pos.above(2));
    }

    static void bind(ServerPlayer player, BlockPos pos) {
        if (!usable(player)) {
            message(player, "overworld");
            return;
        }
        if (!landingClear(player.level(), pos)) {
            message(player, "blocked");
            return;
        }
        if (player.getMainHandItem().is(Items.COMPASS)) {
            if (home(player).filter(pos::equals).isEmpty()) message(player, "bind_first");
            else tuneCompass(player, pos);
            return;
        }
        ACTIVE.remove(player);
        var data = player.getPersistentData();
        var persisted = data.getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
        persisted.putLong(KEY, pos.asLong());
        data.put(ServerPlayer.PERSISTED_NBT_TAG, persisted);
        player.level().playSound(null, pos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.BLOCKS, 0.8F, 1.0F);
        message(player, "linked", pos.getX(), pos.getY(), pos.getZ(), Component.keybind("key.wartornextraction.guide"));
    }

    private static void tuneCompass(ServerPlayer player, BlockPos pos) {
        var stack = player.getMainHandItem();
        if (stack.getCount() != 1 || stack.has(DataComponents.LODESTONE_TRACKER)) {
            message(player, "plain_compass");
            return;
        }
        if (player.getCooldowns().isOnCooldown(stack)) return;
        player.getCooldowns().addCooldown(stack, 400);
        var level = player.level();
        // Two rings at most. Do not mark the site explored for other players.
        var group = player.getOffhandItem().is(Items.PAPER) ? SMALL : MAIN;
        var sites = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(group);
        var found = sites.isEmpty() ? null : level.getChunkSource().getGenerator()
                .findNearestMapStructure(level, sites.get(), pos, 2, false);
        if (found == null || !level.getWorldBorder().isWithinBounds(found.getFirst())
                || !(found.getSecond().value() instanceof MilitaryStructure location)) {
            message(player, "no_signal");
            return;
        }
        stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(
                Optional.of(GlobalPos.of(level.dimension(), found.getFirst())), false));
        stack.set(DataComponents.ITEM_NAME, location.site().label());
        level.playSound(null, pos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.BLOCKS, 0.9F, 1.4F);
        message(player, "signal", location.site().label());
    }

    private static boolean inside(ServerPlayer player, BlockPos pos) {
        BlockPos delta = player.blockPosition().subtract(pos);
        return ExtractionRules.inside(delta.getX(), delta.getY(), delta.getZ());
    }

    static void start(ServerPlayer player, BlockPos pos) {
        if (ACTIVE.remove(player) != null) {
            message(player, "cancelled");
            return;
        }
        if (!usable(player)) {
            message(player, "overworld");
            return;
        }
        if (!inside(player, pos)) {
            message(player, "zone");
            return;
        }
        var target = home(player);
        if (target.isEmpty()) {
            message(player, "missing");
            return;
        }
        if (player.hurtTime > 0) {
            message(player, "damage");
            return;
        }
        var session = new Session(pos.immutable(), target.get(), ExtractionRules.TICKS,
                player.getHealth(), player.getAbsorptionAmount());
        ACTIVE.put(player, session);
        feedback(player, session);
    }

    private static void feedback(ServerPlayer player, Session session) {
        int seconds = ExtractionRules.secondsLeft(session.ticks);
        message(player, "countdown", seconds);
        var level = player.level();
        var radio = session.radio;
        level.playSound(null, radio, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS,
                0.6F, seconds <= 3 ? 1.7F : 1.0F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, radio.getX() + 0.5, radio.getY() + 1.25,
                radio.getZ() + 0.5, 10, 0.45, 0.3, 0.45, 0.01);
    }

    private static void announceArea(ServerPlayer player) {
        if (player.tickCount % 20 != 0) return;
        if (player.level().dimension() != Level.OVERWORLD) {
            VISITS.remove(player);
            return;
        }
        BlockPos pos = player.blockPosition();
        Visit previous = VISITS.get(player);
        if (previous != null && previous.last.equals(pos)) return;
        var start = player.level().structureManager().getStructureWithPieceAt(pos, SITES);
        Site area = start.isValid() && start.getStructure() instanceof MilitaryStructure m ? m.site() : null;
        VISITS.put(player, new Visit(pos.immutable(), area));
        if (area != null && (previous == null || previous.site != area)) player.sendSystemMessage(area.label(), true);
    }

    public static void tick(ServerPlayer player) {
        Session session = ACTIVE.get(player);
        if (session == null) {
            announceArea(player);
            return;
        }
        ServerLevel level = player.level();
        if (!usable(player) || !inside(player, session.radio)
                || !level.getBlockState(session.radio).is(BuiltInRegistries.BLOCK.getValue(WarTornExtraction.id(WarTornExtraction.EXIT)))) {
            ACTIVE.remove(player);
            message(player, "cancelled");
        } else if (player.hurtTime > 0 || player.getHealth() < session.health
                || player.getAbsorptionAmount() < session.absorption) {
            ACTIVE.remove(player);
            message(player, "damage");
        } else if (session.ticks > 1) {
            Session next = session.next(player);
            ACTIVE.put(player, next);
            if (next.ticks % 20 == 0) feedback(player, next);
        } else {
            ACTIVE.remove(player);
            BlockPos pos = session.home;
            // Load the destination chunk only once and recheck the actual landing blocks at departure.
            if (!landingClear(level, pos) || !player.teleportTo(level, pos.getX() + 0.5, pos.getY() + 1.0,
                    pos.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot(), true)) {
                message(player, "blocked");
                return;
            }
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
            level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.3F);
            message(player, "success");
        }
    }

    private Extraction() {}
}
