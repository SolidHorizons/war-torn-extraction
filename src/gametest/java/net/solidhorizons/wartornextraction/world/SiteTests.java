package net.solidhorizons.wartornextraction.world;

import static net.solidhorizons.wartornextraction.WarTornExtraction.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.solidhorizons.wartornextraction.testing.TestPlayers;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public final class SiteTests {
    public static void plans(GameTestHelper h) {
        var errors = new java.util.ArrayList<String>();
        for (Site site : Site.values()) {
            try {
                checkSite(h, site);
            } catch (RuntimeException e) {
                errors.add(site + ": " + e.getMessage());
            }
        }
        h.assertTrue(errors.isEmpty(), "Layout errors " + errors);
        if (h.getLevel().getServer() instanceof GameTestServer) SiteAtlas.export();
        h.succeed();
    }

    private static void checkSite(GameTestHelper h, Site site) {
        var plan = Blueprint.forSite(site);
        int exits = 0, caches = 0;
        Set<BlockPos> objectives = new HashSet<>();
        BlockPos start = null;
        Set<String> types = new HashSet<>();
        for (int x = 0; x < site.length; x++) for (int z = 0; z < site.width; z++) {
            var col = plan.column(x, z);
            if (col == null) continue;
            if (site == Site.CARRIER) {
                h.assertTrue(Math.abs(z-50) <= FleetCarrier.halfWidth(x), "Outside carrier outline " + x + ", " + z);
            }
            for (int i = 0; i < col.length; i++) {
                if (col[i] == null) continue;
                if (col[i].is(BuiltInRegistries.BLOCK.getValue(id(EXIT)))) {
                    exits++;
                    start = new BlockPos(x, i+Blueprint.BOTTOM, z);
                    objectives.add(start);
                    for (int u = x-3; u <= x+3; u++) for (int v = z-3; v <= z+3; v++) {
                        var area = plan.column(u, v);
                        h.assertTrue(area[i-1] != null && !area[i-1].isAir(), "Solid extraction floor");
                        h.assertTrue((u == x && v == z) || area[i] == null || area[i].isAir(), "Clear zone");
                    }
                }
                if (col[i].is(Blocks.BARREL)) {
                    caches++;
                    objectives.add(new BlockPos(x, i+Blueprint.BOTTOM, z));
                    types.add(plan.lootAt(x, i+Blueprint.BOTTOM, z));
                }
            }
        }
        h.assertValueEqual(exits, site.mainBase()?3:1, site + " exits");
        new RouteCheck(site, plan).verify(h, start, objectives);
        h.assertTrue(site.difficulty()>=1 && site.difficulty()<=5, "Rating in range");
        if (site.mainBase()) {
            h.assertTrue(caches >= 24 && types.containsAll(Set.of("supplies","infirmary","command","ordnance","intel","engineering")), site + " cache mix");
            h.assertTrue(plan.guards().size() >= 24, "Main base defences");
        } else {
            h.assertTrue(caches >= 2 && caches <= 6 && !types.contains("command") && !types.contains("intel"), site + " cache mix");
            int count = plan.guards().size();
            h.assertTrue(count>=1 && count<=6 && site.difficulty()==(count+1)/2, "Outpost rating " + site);
        }
        for (var unit : plan.guards()) {
            var guard = unit.pos();
            var col = plan.column(guard.getX(), guard.getZ());
            int y = guard.getY() - Blueprint.BOTTOM;
            h.assertTrue(col[y-1] != null && !col[y-1].isAir(), "Guard floor " + site + guard);
            for (int i = y; i <= y+1; i++) h.assertTrue(col[i] == null || col[i].isAir(), "Guard space " + site + guard);
        }
        System.out.println("Verified " + site + ": " + caches + " caches, " + plan.guards().size() + " guards, " + exits + " exits");
    }

    public static void generation(GameTestHelper h) {
        var level = h.getLevel();
        var registries = level.registryAccess();
        var generator = WorldPresets.getNormalOverworld(registries).generator();
        long seed = 4207L;
        var settings = registries.lookupOrThrow(Registries.NOISE_SETTINGS).getValueOrThrow(NoiseGeneratorSettings.OVERWORLD);
        var random = RandomState.create(registries.lookupOrThrow(Registries.NOISE), seed, settings);
        var climate = random.createClimateSampler(SamplerContext.builder().enableCaches().build());
        var context = StructurePieceSerializationContext.fromLevel(level);
        for (String group : List.of("military_sites", "outposts")) {
            boolean main = group.equals("military_sites");
            var set = registries.lookupOrThrow(Registries.STRUCTURE_SET)
                    .getValueOrThrow(ResourceKey.create(Registries.STRUCTURE_SET, id(group)));
            var spread = (RandomSpreadStructurePlacement) set.placement();
            h.assertTrue(spread.spacing() >= (main ? 80 : 40) && spread.separation() >= (main ? 40 : 20), "Rare spacing");
            h.assertValueEqual(set.structures().size(), main ? 3 : 10, "All sites registered");
            for (var entry : set.structures()) {
                var holder = entry.structure();
                var structure = holder.value();
                Site site = ((MilitaryStructure)structure).site();
                h.assertTrue(site.mainBase() == main, "Correct group");
                h.assertTrue(holder.is(TagKey.create(Registries.STRUCTURE,id("military_sites"))), "Area announcements");
                h.assertTrue(holder.is(TagKey.create(Registries.STRUCTURE,id("main_bases"))) == main, "Base compass");
                h.assertTrue(holder.is(TagKey.create(Registries.STRUCTURE,id("outposts"))) != main, "Outpost compass");
                h.assertTrue(site.label().getString().contains(site.difficulty()+"/5"), "Rating label " + site);
                int found = 0;
                for (int i = 0; i < 500 && (found == 0 || (main && i < 100)); i++) {
                    var chunk = spread.getPotentialStructureChunk(seed, (i%13-6)*spread.spacing(), (i/13-6)*spread.spacing());
                    var start = structure.generate(holder, level.dimension(), registries, generator, generator.getBiomeSource(),
                            climate, random, context.structureTemplateManager(), seed, chunk, 0, level, structure.biomes()::contains);
                    if (!start.isValid()) continue;
                    if (++found > 1) continue;
                    var restored = StructureStart.loadStaticStart(context, start.createTag(context, chunk), seed);
                    h.assertTrue(restored != null && restored.isValid(), "Saved start reloads");
                    h.assertValueEqual(restored.getBoundingBox(), start.getBoundingBox(), "Saved dimensions");
                    var bounds = restored.getBoundingBox();
                    for (int x : new int[]{bounds.minX(), bounds.maxX()}) for (int z : new int[]{bounds.minZ(), bounds.maxZ()})
                        h.assertTrue(ChunkPos.containing(new BlockPos(x,0,z)).getChessboardDistance(chunk)<=8,"Vanilla chunk reference range");
                    System.out.println("Verified start for " + holder.unwrapKey().orElseThrow() + " at " + chunk);
                }
                if (main) System.out.println("Eligible sites " + site + " among first 100 candidates or first success: " + found);
                h.assertTrue(found > 0, "Find an eligible Overworld start for " + holder.unwrapKey().orElseThrow());
            }
        }
        h.succeed();
    }

    public static void loot(GameTestHelper h) {
        var level = h.getLevel();
        var params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
        Set<String> seen = new HashSet<>();
        for (String name : List.of("supplies", "infirmary", "ordnance", "command", "engineering", "intel", "rations")) {
            var table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id("chests/"+name)));
            for (long seed = 1; seed <= 48; seed++) {
                var items = table.getRandomItems(params, seed);
                h.assertTrue(!items.isEmpty(), "Loot present: " + name);
                for (var item : items) seen.add(BuiltInRegistries.ITEM.getKey(item.getItem()).getNamespace());
            }
        }
        for (String mod : List.of("stims", "wartornmedical")) {
            String path = mod.equals("stims") ? "propital_injector" : "bandage";
            boolean installed = BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath(mod, path));
            h.assertTrue(!Boolean.getBoolean("wartorn.requireCompanions") || installed, "Companion loaded: " + mod);
            h.assertTrue(seen.contains(mod) == installed, "Optional loot for " + mod);
        }
        System.out.println("Verified loot namespaces " + seen);
        h.succeed();
    }

    public static void placement(GameTestHelper h) {
        var level = h.getLevel();
        // Only use scratch chunks in the throwaway GameTest server.
        h.assertTrue(level.getServer() instanceof GameTestServer, "Dedicated GameTest server only");
        for (Site site : Site.values()) {
            boolean reverse = site == Site.CARRIER;
            var center = new BlockPos(304 + site.ordinal()*320, level.getMinY()+20, 304);
            var piece = new SitePiece(site, center, reverse);
            var plan = Blueprint.forSite(site);
            Set<ChunkPos> chunks = new HashSet<>();
            int checked = 0;
            for (int x = 0; x < site.length; x++) for (int z = 0; z < site.width; z++) {
                var col = plan.column(x, z);
                if (col == null) continue;
                for (int j = 0; j < col.length; j++) {
                    if (col[j] == null) continue;
                    boolean radio = col[j].is(BuiltInRegistries.BLOCK.getValue(id(EXIT)));
                    if (!radio && !col[j].is(Blocks.BARREL)) continue;
                    int sign = reverse ? -1 : 1;
                    var pos = center.offset(sign*(x-site.length/2), j+Blueprint.BOTTOM, sign*(z-site.width/2));
                    var cp = ChunkPos.containing(pos);
                    if (chunks.add(cp)) {
                        var bounds = new BoundingBox(cp.getMinBlockX(), level.getMinY(), cp.getMinBlockZ(),
                                cp.getMaxBlockX(), level.getMaxY(), cp.getMaxBlockZ());
                        piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(),
                                RandomSource.create(42), bounds, cp, center);
                    }
                    h.assertTrue(level.getBlockState(pos).is(col[j].getBlock()), "Chunk placed " + pos);
                    if (!radio) {
                        var barrel = (RandomizableContainer) level.getBlockEntity(pos);
                        h.assertTrue(barrel != null && barrel.getLootTable() != null, "Seeded barrel");
                        barrel.unpackLootTable(null);
                        h.assertTrue(!barrel.isEmpty(), "Barrel holds loot");
                    }
                    checked++;
                }
            }
            h.assertTrue(checked >= (site.mainBase() ? 27 : 3), "All radio and supply chunks");
        }
        h.succeed();
    }


    public static void guards(GameTestHelper h) {
        var level = h.getLevel();
        var player = TestPlayers.create(h, GameType.SURVIVAL);
        var home = h.absolutePos(new BlockPos(4,2,3));
        var endpoint = home.east(4);
        var units = new java.util.EnumMap<GuardRole, Guard>(GuardRole.class);
        for (GuardRole role : GuardRole.values()) {
            var guard = role.create(level, home, endpoint, 0);
            h.assertTrue(guard != null && level.addFreshEntity(guard), "Spawn guard " + role);
            units.put(role,guard);
            h.assertTrue(guard.isPersistenceRequired() && guard.hasHome(), "Stays on duty " + role);
            h.assertValueEqual(BuiltInRegistries.ENTITY_TYPE.getKey(guard.getType()),id(role.entityName()),"Custom entity");
            h.assertTrue(guard.getGoalSelector().getAvailableGoals().stream()
                    .anyMatch(g -> g.getGoal() instanceof Guard.PostGoal), "Guard goals " + role);
        }
        var commander = units.get(GuardRole.COMMANDER);
        var breacher = units.get(GuardRole.BREACHER);
        var marksman = units.get(GuardRole.MARKSMAN);
        var patrol = units.get(GuardRole.PATROL);
        var sentry = units.get(GuardRole.CROSSBOW);
        var heavy = units.get(GuardRole.HEAVY);
        commander.setTarget(player);
        commander.useSkill();
        h.assertTrue(breacher.getTarget() == player && breacher.hasEffect(MobEffects.SPEED), "Rally nearby fighters");
        h.assertTrue(marksman.getTarget() == null, "Marksman keeps independent watch");
        breacher.setTarget(null);
        commander.useSkill();
        h.assertTrue(breacher.getTarget() == null, "Rally cooldown");
        patrol.useSkill();
        h.assertTrue(player.hasEffect(MobEffects.GLOWING), "Patrol marks intruder");
        player.removeEffect(MobEffects.GLOWING);
        patrol.useSkill();
        h.assertTrue(!player.hasEffect(MobEffects.GLOWING), "Patrol cooldown");
        h.assertTrue(sentry.isAlliedTo(heavy) && !sentry.isAlliedTo(player), "Faction");
        sentry.setChargingCrossbow(true);
        h.assertTrue(sentry.hasEffect(MobEffects.RESISTANCE),"Sentry braces");
        h.assertTrue(marksman.rangedAttackUncertainty(level)<sentry.rangedAttackUncertainty(level), "Scoped accuracy");
        h.assertTrue(heavy.getAttributeValue(Attributes.ATTACK_KNOCKBACK)>0 && heavy.getMainHandItem().is(Items.MACE),"Heavy strike");
        for (Guard shooter : List.of(sentry,marksman,patrol,commander)) {
            var bow = shooter.getMainHandItem();
            h.assertTrue(bow.is(Items.CROSSBOW),"Ranged loadout");
            shooter.setTarget(player);
            bow.set(DataComponents.CHARGED_PROJECTILES,ChargedProjectiles.of(new ItemStackTemplate(Items.ARROW)));
            shooter.performRangedAttack(player,1);
            var arrows = level.getEntitiesOfClass(AbstractArrow.class,shooter.getBoundingBox().inflate(2),a -> a.getOwner() == shooter);
            h.assertValueEqual(arrows.size(),1,"Fired a projectile " + shooter.role());
            arrows.forEach(AbstractArrow::discard);
        }
        breacher.removeEffect(MobEffects.SPEED);
        player.snapTo(home.getX()+4.5,home.getY(),home.getZ()+0.5,0,0);
        breacher.setTarget(player);
        breacher.useSkill();
        h.assertTrue(breacher.hasEffect(MobEffects.SPEED), "Breacher dash");

        var saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING,level.registryAccess());
        patrol.saveWithoutId(saved);
        var restored = GuardRole.PATROL.type().create(level,EntitySpawnReason.STRUCTURE);
        restored.load(TagValueInput.create(ProblemReporter.DISCARDING,level.registryAccess(),saved.buildResult()));
        var posts = restored.getGoalSelector().getAvailableGoals().stream().map(g -> g.getGoal())
                .filter(Guard.PostGoal.class::isInstance).toList();
        h.assertValueEqual(posts.size(),1,"One patrol goal after restore");
        var post = posts.getFirst();
        h.assertTrue(post.canUse(),"Saved patrol starts towards waypoint");
        restored.setPos(endpoint.getX()+0.5,endpoint.getY(),endpoint.getZ()+0.5);
        h.assertTrue(!post.canUse(),"Pause at waypoint");
        restored.tickCount+=45;
        h.assertTrue(post.canUse(),"Resume towards home");
        var ordinary = EntityTypes.PILLAGER.create(level,EntitySpawnReason.STRUCTURE);
        ordinary.setHomeTo(home,12);
        GuardRole.onJoin(ordinary);
        h.assertTrue(ordinary.getGoalSelector().getAvailableGoals().stream()
                .noneMatch(g -> g.getGoal() instanceof GuardRole.Upgrade),"Vanilla mobs unaffected");
        units.values().forEach(Guard::discard);

        var old = EntityTypes.PILLAGER.create(level,EntitySpawnReason.STRUCTURE);
        old.snapTo(home,0,0);
        old.setHomeTo(home,28);
        old.setHealth(old.getMaxHealth()/2);
        old.addTag("wartornextraction.patrol");
        old.getPersistentData().putLong(GuardRole.WAYPOINT,endpoint.asLong());
        h.assertTrue(level.addFreshEntity(old),"Old guard loaded");
        var upgrade = old.getGoalSelector().getAvailableGoals().stream().map(g -> g.getGoal())
                .filter(GuardRole.Upgrade.class::isInstance).findFirst().orElseThrow();
        upgrade.start();
        upgrade.start();
        var converted = level.getEntitiesOfClass(Guard.class,old.getBoundingBox().inflate(2),u -> u.isAlive());
        h.assertTrue(old.isRemoved() && converted.size()==1,"Old guard upgraded once");
        var updated = converted.getFirst();
        h.assertTrue(updated.role()==GuardRole.PATROL && updated.getHealth()==updated.getMaxHealth()/2, "Role and health preserved");
        h.assertValueEqual(updated.getPersistentData().getLong(GuardRole.WAYPOINT).orElseThrow(), endpoint.asLong(), "Route preserved");
        updated.discard();
        h.succeed();
    }

    public static void fieldGuide(GameTestHelper h) {
        for (var site : Site.values()) {
            var map = SiteMap.create(site);
            h.assertTrue(map.markers().stream().filter(SiteMap.Marker::exit).count()==(site.mainBase()?3:1), "Map exits " + site);
            h.assertTrue(map.markers().stream().filter(SiteMap.Marker::guard).count()==Blueprint.forSite(site).guards().size(), "Crew");
            var shown = new HashSet<SiteMap.Marker>();
            for (int i=0; i<map.layers().size(); i++) {
                int[] pixels = map.pixels(i);
                h.assertValueEqual(pixels.length,site.length*site.width,"Correct map size");
                h.assertTrue(java.util.Arrays.stream(pixels).anyMatch(p -> p!=0),"Visible map");
                for (var marker : map.markers()) if (marker.visible(site,i)) {
                    shown.add(marker);
                    h.assertTrue(marker.x()>=0 && marker.x()<site.length && marker.z()>=0 && marker.z()<site.width, "Marker in bounds");
                }
            }
            h.assertValueEqual(shown.size(),map.markers().size(),"All guide markers accessible");
        }
        h.succeed();
    }

    public static void trees(GameTestHelper h) {
        var level = h.getLevel();
        h.assertTrue(level.getServer() instanceof GameTestServer, "Dedicated GameTest server only");
        for (Site site : Site.values()) {
            var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                    .getValueOrThrow(ResourceKey.create(Registries.STRUCTURE,id(site.getSerializedName())));
            h.assertTrue(structure.step().ordinal() > GenerationStep.Decoration.VEGETAL_DECORATION.ordinal(),"After tree generation " + site);
            if (site == Site.CARRIER) continue;
            var center = new BlockPos(-320-site.ordinal()*320,level.getMinY()+20,-320);
            var cp = ChunkPos.containing(center);
            for (int i=-6; i<=12; i++) level.setBlock(center.above(i),Blocks.OAK_LOG.defaultBlockState(),2);
            for (int i=0; i<=2; i++) level.setBlock(center.above(13).east(i),Blocks.OAK_LEAVES.defaultBlockState(),2);
            var piece = new SitePiece(site,center,(site.ordinal()%2)==0);
            piece.postProcess(level,level.structureManager(),level.getChunkSource().getGenerator(),RandomSource.create(41),
                    new BoundingBox(cp.getMinBlockX(),level.getMinY(),cp.getMinBlockZ(),cp.getMaxBlockX(),level.getMaxY(),cp.getMaxBlockZ()),cp,center);
            for (int i=0; i<=2; i++) for(int y=0;y<=13;y++) {
                var state = level.getBlockState(center.above(y).east(i));
                h.assertTrue(!state.is(Blocks.OAK_LOG) && !state.is(Blocks.OAK_LEAVES),"No vegetation " + site);
            }
            h.assertTrue(!level.getBlockState(center.below(12).east()).isAir(),"Canopy did not leave floating pavement");
        }
        h.succeed();
    }
    public static void legacy(GameTestHelper h) {
        var level = h.getLevel();
        h.assertTrue(level.getServer() instanceof GameTestServer,"Dedicated GameTest server only");
        var context = StructurePieceSerializationContext.fromLevel(level);
        for (var site : List.of(Site.AIRBASE,Site.GARRISON,Site.CARRIER)) {
            var center = new BlockPos(-400-site.ordinal()*300, 66, 304);
            var old = Blueprint.original(site);
            int margin = site == Site.CARRIER ? 0 : 6;
            int dx = old.length/2+margin, dz = old.width/2+margin;
            var box = new BoundingBox(center.getX()-dx,50,304-dz,center.getX()+dx,96,304+dz);
            var tag = new SitePiece(site,center,false).createTag(context);
            tag.remove("Layout");
            tag.store("BB", BoundingBox.CODEC,box);
            var piece = SitePiece.TYPE.load(context,tag);
            h.assertValueEqual(piece.createTag(context).getIntOr("Layout",0),1,"Preserve original layout on next save");
            var exit = switch(site) {
                case AIRBASE -> new BlockPos(10,1,41);
                case GARRISON -> new BlockPos(9,1,30);
                case CARRIER -> new BlockPos(12,1,16);
                default -> throw new IllegalStateException();
            };
            var at = center.offset(exit.getX()-old.length/2,1,exit.getZ()-old.width/2);
            var cp = ChunkPos.containing(at);
            piece.postProcess(level,level.structureManager(),level.getChunkSource().getGenerator(),RandomSource.create(43),
                    new BoundingBox(cp.getMinBlockX(),-64,cp.getMinBlockZ(),cp.getMaxBlockX(),319,cp.getMaxBlockZ()),cp,center);
            h.assertTrue(level.getBlockState(at).is(BuiltInRegistries.BLOCK.getValue(id(EXIT))),"Original radio " + site);
        }
        h.succeed();
    }

    private SiteTests() {}
}
