package net.solidhorizons.wartornextraction.world;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import static net.solidhorizons.wartornextraction.world.GuardRole.*;

public final class Guard extends Monster implements CrossbowAttackMob {
    private final GuardRole role;
    private int nextSkill;

    Guard(EntityType<? extends Guard> type, Level level, GuardRole role) {
        super(type, level);
        this.role = role;
        xpReward = role == HEAVY || role == COMMANDER ? 12 : 5;
        if (!level.isClientSide()) {
            setPersistenceRequired();
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(role.weapon()));
            setDropChance(EquipmentSlot.MAINHAND, 0);
            // Mob's constructor calls registerGoals before the role is available.
            goalSelector.addGoal(0, new FloatGoal(this));
            if (role.range > 0) goalSelector.addGoal(3, new RangedCrossbowAttackGoal<>(this, 1, role.range));
            goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.08, true) {
                @Override public boolean canUse() {
                    return !isHolding(Items.CROSSBOW) && super.canUse();
                }
            });
            goalSelector.addGoal(6, new PostGoal(this));
            goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
            goalSelector.addGoal(8, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this, Guard.class));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }
    }

    void assign(BlockPos home, BlockPos waypoint) {
        setHomeTo(home.immutable(), role.radius);
        if (role == PATROL) getPersistentData().putLong(WAYPOINT, waypoint.asLong());
    }

    public GuardRole role() { return role; }

    @Override protected boolean considersEntityAsAlly(Entity other) {
        return other instanceof Guard || super.considersEntityAsAlly(other);
    }

    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (source.getEntity() instanceof Guard) return false;
        return super.hurtServer(level, source, damage);
    }

    @Override public boolean canUseNonMeleeWeapon(ItemStack item) { return item.is(Items.CROSSBOW); }

    @Override public void setChargingCrossbow(boolean charging) {
        // The hand animation follows the synced active item, including after a chunk reload.
        if (charging && role == MARKSMAN) playSound(SoundEvents.SPYGLASS_USE, 1.5F, 0.8F);
        if (charging && role == CROSSBOW && tickCount >= nextSkill) {
            addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 45, 0));
            nextSkill = tickCount + 120;
        }
    }

    @Override public void onCrossbowAttackPerformed() { noActionTime = 0; }

    @Override public float rangedAttackUncertainty(Level level) {
        return role == MARKSMAN ? 1.0F : CrossbowAttackMob.super.rangedAttackUncertainty(level);
    }

    @Override public void performRangedAttack(LivingEntity target, float power) {
        performCrossbowAttack(this, role == MARKSMAN ? 2.15F : 1.6F);
    }

    @Override protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (role.range > 0) setAggressive(getTarget() != null);
        useSkill();
    }

    void useSkill() {
        if (tickCount < nextSkill || !(getTarget() instanceof Player p) || !p.isAlive()
                || p.isCreative() || p.isSpectator() || !hasLineOfSight(p)) return;
        switch (role) {
            case PATROL -> {
                // A scout can briefly mark a visible intruder, but never through walls.
                p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0), this);
                playSound(SoundEvents.NOTE_BLOCK_HAT.value(), 1, 0.7F);
                nextSkill = tickCount + 300;
            }
            case BREACHER -> {
                double d = distanceToSqr(p);
                if (d < 9 || d > 100) return;
                addEffect(new MobEffectInstance(MobEffects.SPEED, 35, 1));
                playSound(SoundEvents.IRON_TRAPDOOR_CLOSE, 0.8F, 1.4F);
                nextSkill = tickCount + 140;
            }
            case COMMANDER -> {
                playSound(SoundEvents.BELL_RESONATE, 0.7F, 1.5F);
                for (Guard ally : level().getEntitiesOfClass(Guard.class, getBoundingBox().inflate(20, 6, 20))) {
                    if (!ally.isAlive() || ally.getTarget() != null || !ally.hasHome()
                            || !ally.isWithinHome(p.blockPosition())) continue;
                    if (ally.role == PATROL || ally.role == BREACHER || ally.role == CROSSBOW) {
                        ally.setTarget(p);
                        ally.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0), this);
                    }
                }
                nextSkill = tickCount + 100;
            }
            default -> {}
        }
    }

    static final class PostGoal extends Goal {
        private final Guard guard;
        private BlockPos destination;
        private int retry;

        PostGoal(Guard guard) {
            this.guard = guard;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override public boolean canUse() {
            if (!guard.hasHome() || guard.getTarget() != null || guard.tickCount < retry) return false;
            BlockPos home = guard.getHomePosition();
            if (destination == null) destination = guard.getPersistentData().getLong(WAYPOINT).map(BlockPos::of).orElse(home);
            if (guard.role != PATROL) return !home.closerThan(guard.blockPosition(), guard.role == MARKSMAN ? 2 : 8);
            if (destination.closerThan(guard.blockPosition(), 2)) {
                destination = destination.equals(home)
                        ? guard.getPersistentData().getLong(WAYPOINT).map(BlockPos::of).orElse(home) : home;
                retry = guard.tickCount + 40;
                return false;
            }
            return true;
        }

        @Override public void start() {
            retry = guard.tickCount + 60;
            guard.getNavigation().moveTo(destination.getX()+0.5, destination.getY(), destination.getZ()+0.5, 0.8);
        }

        @Override public boolean canContinueToUse() {
            return guard.getTarget() == null && !guard.getNavigation().isDone()
                    && !destination.closerThan(guard.blockPosition(), 1.5);
        }

        @Override public void stop() { guard.getNavigation().stop(); }
    }
}
