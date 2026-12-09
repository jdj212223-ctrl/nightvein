package com.nightvein.entity;

import com.nightvein.vamp.Vampires;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Hired by the living to deal with the other kind. A crossbow, hawthorn-tipped bolts (they hit vampires harder and stop
 * them healing for a moment) and a collar of hawthorn no vampire's eyes can get past. Hunts vampire players and
 * Nightwalkers; leaves everyone else alone unless they start something.
 * <p>
 * Built on the pillager for its crossbow handling and model, but none of the raid business: it never leads a patrol and
 * never joins a raid. Hunters sent by {@link com.nightvein.vamp.Hunts} melt away at dawn once they have nobody to chase.
 */
public class VampireHunter extends Pillager {
    private boolean fromHunt;

    public VampireHunter(EntityType<? extends Pillager> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.MAX_HEALTH, 28)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.ARMOR, 3);
    }

    @Override
    protected void registerGoals() {
        // Not super: that's the pillager's raid and village-burning AI.
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new RangedCrossbowAttackGoal<>(this, 1.0, 10f));
        goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15f, 1f));
        goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, VampireHunter.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, VampireHunter::prey));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Werewolf.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Nightwalker.class, true));
    }

    /** What hunters hunt: vampires, and anything wearing a wolf's shape. */
    public static boolean prey(net.minecraft.world.entity.LivingEntity e) {
        return Vampires.isVampire(e) || com.nightvein.vamp.Werewolves.isWolf(e);
    }

    /** Sent by a hunt (rather than hatched from an egg): goes home at dawn. */
    public void setFromHunt(boolean fromHunt) {
        this.fromHunt = fromHunt;
        if (fromHunt) setPersistenceRequired();
    }

    public boolean fromHunt() {
        return fromHunt;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (fromHunt && level() instanceof ServerLevel level && tickCount % 40 == 0 && level.isDay()
                && (getTarget() == null || !getTarget().isAlive())) {
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 1, getZ(), 8, 0.3, 0.6, 0.3, 0.01);
            discard();
        }
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    @Override
    public boolean canJoinRaid() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("FromHunt", fromHunt);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        fromHunt = tag.getBoolean("FromHunt");
    }
}
