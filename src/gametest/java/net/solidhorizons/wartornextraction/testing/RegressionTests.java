package net.solidhorizons.wartornextraction.testing;

import static net.solidhorizons.wartornextraction.WarTornExtraction.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.solidhorizons.wartornextraction.Extraction;
import net.solidhorizons.wartornextraction.logic.ExtractionRules;
import net.solidhorizons.wartornextraction.world.SiteTests;

public final class RegressionTests {
    private static final BlockPos RADIO = new BlockPos(2, 2, 3);
    private static final BlockPos STATION = new BlockPos(8, 1, 3);
    private static final BlockPos PLAYER = new BlockPos(2, 2, 2);

    public static Map<String, Consumer<GameTestHelper>> definitions() {
        Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("return_with_loot", RegressionTests::success);
        tests.put("separate_players", RegressionTests::players);
        tests.put("missing_or_unsafe", RegressionTests::unsafe);
        tests.put("signal_lost", RegressionTests::interrupted);
        tests.put("damage", RegressionTests::damage);
        tests.put("station_recipe", RegressionTests::recipe);
        tests.put("compass_and_persistence", RegressionTests::compass);
        tests.put("site_plans", SiteTests::plans);
        tests.put("field_guide", SiteTests::fieldGuide);
        tests.put("tree_clearance", SiteTests::trees);
        tests.put("guard_behaviour", SiteTests::guards);
        tests.put("legacy_layouts", SiteTests::legacy);
        tests.put("world_generation", SiteTests::generation);
        tests.put("cache_contents", SiteTests::loot);
        tests.put("chunk_placement", SiteTests::placement);
        return tests;
    }

    private static ServerPlayer setup(GameTestHelper h) {
        h.setBlock(RADIO, BuiltInRegistries.BLOCK.getValue(id(EXIT)));
        h.setBlock(STATION, BuiltInRegistries.BLOCK.getValue(id(HOME)));
        var player = TestPlayers.create(h, GameType.SURVIVAL);
        stand(h, player, PLAYER);
        return player;
    }

    private static void stand(GameTestHelper h, ServerPlayer player, BlockPos relative) {
        var pos = h.absolutePos(relative);
        player.setPos(pos.getX()+0.5, pos.getY(), pos.getZ()+0.5);
    }

    private static void countdown(ServerPlayer player) {
        for (int i = 0; i < ExtractionRules.TICKS; i++) Extraction.tick(player);
    }

    private static void success(GameTestHelper h) {
        var player = setup(h);
        h.useBlock(STATION, player);
        h.assertValueEqual(Extraction.home(player).orElseThrow(), h.absolutePos(STATION), "Home linked");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 3));
        h.useBlock(RADIO, player);
        for (int i = 1; i < ExtractionRules.TICKS; i++) player.doTick();
        h.assertValueEqual(player.blockPosition(), h.absolutePos(PLAYER), "No early teleport");
        player.doTick();
        h.assertValueEqual(player.blockPosition(), h.absolutePos(STATION.above()), "Player stands on home");
        h.assertValueEqual(player.getMainHandItem().getCount(), 3, "Keeps loot");
        h.succeed();
    }

    private static void players(GameTestHelper h) {
        var alice = setup(h);
        var bob = setup(h);
        BlockPos other = STATION.south(3);
        h.setBlock(other, BuiltInRegistries.BLOCK.getValue(id(HOME)));
        h.useBlock(STATION, alice);
        h.useBlock(STATION, bob);
        h.useBlock(other, bob);
        h.useBlock(RADIO, alice);
        h.useBlock(RADIO, bob);
        countdown(bob);
        h.assertValueEqual(alice.blockPosition(), h.absolutePos(PLAYER), "Separate clocks");
        h.assertValueEqual(bob.blockPosition(), h.absolutePos(other.above()), "New binding replaces previous");
        countdown(alice);
        h.assertValueEqual(alice.blockPosition(), h.absolutePos(STATION.above()), "Separate homes");
        h.succeed();
    }

    private static void unsafe(GameTestHelper h) {
        var player = setup(h);
        h.useBlock(RADIO, player);
        countdown(player);
        h.assertTrue(Extraction.home(player).isEmpty(), "Must link a station first");
        h.useBlock(STATION, player);
        h.useBlock(RADIO, player);
        h.setBlock(STATION.above(2), Blocks.STONE);
        countdown(player);
        h.assertValueEqual(player.blockPosition(), h.absolutePos(PLAYER), "Blocked headroom");
        h.setBlock(STATION.above(2), Blocks.AIR);
        h.useBlock(RADIO, player);
        h.setBlock(STATION, Blocks.AIR);
        countdown(player);
        h.assertValueEqual(player.blockPosition(), h.absolutePos(PLAYER), "Broken station");
        h.succeed();
    }

    private static void interrupted(GameTestHelper h) {
        var player = setup(h);
        h.useBlock(STATION, player);
        h.useBlock(RADIO, player);
        stand(h, player, RADIO.east(4));
        Extraction.tick(player);
        stand(h, player, PLAYER);
        countdown(player);
        h.assertValueEqual(player.blockPosition(), h.absolutePos(PLAYER), "Leaving resets progress");
        h.useBlock(RADIO, player);
        h.useBlock(RADIO, player);
        countdown(player);
        h.assertValueEqual(player.blockPosition(), h.absolutePos(PLAYER), "Second click cancels");
        h.useBlock(RADIO, player);
        h.setBlock(RADIO, Blocks.AIR);
        countdown(player);
        h.assertValueEqual(player.blockPosition(), h.absolutePos(PLAYER), "Lost radio");
        h.succeed();
    }

    private static void damage(GameTestHelper h) {
        var player = setup(h);
        h.useBlock(STATION, player);
        h.useBlock(RADIO, player);
        h.assertTrue(player.hurtServer(h.getLevel(), player.damageSources().generic(), 2), "Damage applied");
        countdown(player);
        h.assertValueEqual(player.blockPosition(), h.absolutePos(PLAYER), "Damage cancels");
        h.succeed();
    }

    private static void recipe(GameTestHelper h) {
        var key = ResourceKey.create(Registries.RECIPE, id(HOME));
        h.assertTrue(h.getLevel().getServer().getRecipeManager().byKey(key).isPresent(), "Station recipe");
        h.assertTrue(!BuiltInRegistries.ITEM.containsKey(id(EXIT)), "No portable field radio");
        h.succeed();
    }

    private static void compass(GameTestHelper h) {
        var player = setup(h);
        var stack = new ItemStack(Items.COMPASS, 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        h.useBlock(STATION, player);
        h.assertTrue(Extraction.home(player).isEmpty(), "Compass cannot overwrite the return position");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.useBlock(STATION, player);
        var reconnected = setup(h);
        var data = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG).copy();
        reconnected.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, data);
        h.assertValueEqual(Extraction.home(reconnected).orElseThrow(), h.absolutePos(STATION), "Restored binding");
        var previous = new LodestoneTracker(java.util.Optional.of(GlobalPos.of(h.getLevel().dimension(), BlockPos.ZERO)), true);
        stack.set(DataComponents.LODESTONE_TRACKER, previous);
        reconnected.setItemInHand(InteractionHand.MAIN_HAND, stack);
        h.useBlock(STATION, reconnected);
        h.assertValueEqual(stack.get(DataComponents.LODESTONE_TRACKER), previous, "Existing compass target protected");
        stack.remove(DataComponents.LODESTONE_TRACKER);
        h.useBlock(STATION, reconnected);
        h.assertTrue(reconnected.getCooldowns().isOnCooldown(stack), "Search rate limited");
        h.assertValueEqual(stack.getCount(), 1, "Does not consume a compass in flat worlds");
        h.succeed();
    }

    private RegressionTests() {}
}
