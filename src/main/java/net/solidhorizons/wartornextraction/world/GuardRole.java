package net.solidhorizons.wartornextraction.world;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.solidhorizons.wartornextraction.WarTornExtraction;

/** One registered type per uniform. Only the upgrade path knows about vanilla raiders. */
public enum GuardRole {
    CROSSBOW(18, 22, 0.26, 4, 14),
    PATROL(28, 18, 0.31, 2, 11),
    MARKSMAN(32, 18, 0.23, 2, 26),
    BREACHER(20, 24, 0.28, 5, 0),
    HEAVY(22, 48, 0.21, 12, 0),
    COMMANDER(24, 32, 0.27, 7, 16);

    final int radius, range;
    private final int health, armor;
    private final double speed;
    private EntityType<Guard> type;
    static final String WAYPOINT = "wartornextraction:waypoint";

    GuardRole(int radius, int health, double speed, int armor, int range) {
        this.radius = radius;
        this.health = health;
        this.speed = speed;
        this.armor = armor;
        this.range = range;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public String entityName() { return "guard_" + id(); }
    public EntityType<Guard> type() { return type; }

    public Item weapon() {
        return switch (this) {
            case HEAVY -> Items.MACE;
            case BREACHER -> Items.IRON_AXE;
            default -> Items.CROSSBOW;
        };
    }

    public EntityType<Guard> registerType() {
        type = EntityType.Builder.<Guard>of((t, level) -> new Guard(t, level, this), MobCategory.MONSTER)
                .sized(this == HEAVY ? 0.78F : 0.6F, 1.95F).eyeHeight(1.63F)
                .clientTrackingRange(10).noLootTable()
                .build(ResourceKey.create(Registries.ENTITY_TYPE, WarTornExtraction.id(entityName())));
        return type;
    }

    public AttributeSupplier attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ARMOR, armor)
                .add(Attributes.FOLLOW_RANGE, radius)
                .add(Attributes.ATTACK_DAMAGE, this == HEAVY ? 5 : 2)
                .add(Attributes.ATTACK_KNOCKBACK, this == HEAVY ? 2 : 0)
                .add(Attributes.KNOCKBACK_RESISTANCE, this == HEAVY ? 0.8 : 0)
                .build();
    }

    Guard create(WorldGenLevel level, BlockPos pos, BlockPos waypoint, float yaw) {
        var guard = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (guard == null) return null;
        guard.snapTo(pos.getX()+0.5, pos.getY(), pos.getZ()+0.5, yaw, 0);
        guard.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
        guard.assign(pos, waypoint);
        return guard;
    }

    /** Do not modify the entity section while the chunk is loading. Upgrade on its first AI tick. */
    public static void onJoin(Entity entity) {
        if (!(entity instanceof Raider old) || !(old.level() instanceof ServerLevel) || !old.hasHome()) return;
        for (GuardRole role : values()) {
            var original = switch (role) {
                case BREACHER -> EntityTypes.VINDICATOR;
                case HEAVY -> EntityTypes.RAVAGER;
                case COMMANDER -> EntityTypes.EVOKER;
                default -> EntityTypes.PILLAGER;
            };
            if (old.getType() == original && old.entityTags().contains("wartornextraction." + role.id())) {
                old.getGoalSelector().addGoal(0, new Upgrade(old, role));
                return;
            }
        }
    }

    static final class Upgrade extends Goal {
        private final Raider old;
        private final GuardRole role;
        private int retry;

        Upgrade(Raider old, GuardRole role) {
            this.old = old;
            this.role = role;
        }

        @Override public boolean canUse() {
            return old.isAlive() && !old.isPassenger() && !old.isVehicle() && old.tickCount >= retry;
        }

        @Override public void start() {
            retry = old.tickCount + 200;
            if (!(old.level() instanceof ServerLevel level) || !old.isAlive()) return;
            var fresh = role.type.create(level, EntitySpawnReason.CONVERSION);
            if (fresh == null) return;
            var home = old.getHomePosition();
            fresh.assign(home, old.getPersistentData().getLong(WAYPOINT).map(BlockPos::of).orElse(home));
            fresh.snapTo(old.position(), old.getYRot(), old.getXRot());
            fresh.setHealth(fresh.getMaxHealth() * old.getHealth() / old.getMaxHealth());
            if (old.hasCustomName()) fresh.setCustomName(old.getCustomName());
            if (level.addFreshEntity(fresh)) old.discard();
        }
    }
}
