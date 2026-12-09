package com.nightvein.vamp;

import com.nightvein.Nightvein;
import com.nightvein.entity.Werewolf;
import com.nightvein.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Werewolves. A werewolf's bite can pass the curse on (never to the dead: vampires and the turning are immune, and
 * a werewolf can't be turned). A cursed player changes shape at will (J) for a little hunger, and the full moon
 * changes them whether they like it or not, until dawn.
 * <p>
 * In wolf shape: drawn as a great black wolf, faster, stronger, tougher, leaping (R) and howling (X), healing fast
 * unless burning, sees in the dark, hungry all the time, and paws can't use anything but food.
 */
public final class Werewolves {
    public static final float INFECT_CHANCE = 0.25f;
    /** Food points it costs to change shape at will, and the least you need to try. */
    public static final int TRANSFORM_FOOD = 4;
    public static final int MIN_FOOD = 6;
    /** At or below this, the wolf can't hold its shape (unless the moon holds it). */
    public static final int STARVING_FOOD = 2;
    public static final int LEAP_COOLDOWN = 50;
    public static final int HOWL_COOLDOWN = 600;
    public static final double HOWL_RANGE = 14;
    /** Fire, and a hunter's bolt, do this much more to anything in wolf shape. */
    public static final float WOLF_WEAKNESS = 1.5f;
    /** Claws against the dead. */
    public static final float VS_VAMPIRES = 1.5f;

    private record Mod(Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation op) {}

    private static final Mod[] WOLF_MODS = {
            new Mod(Attributes.MOVEMENT_SPEED, Nightvein.id("wolf_speed"), 0.30, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
            new Mod(Attributes.ATTACK_DAMAGE, Nightvein.id("wolf_damage"), 5, AttributeModifier.Operation.ADD_VALUE),
            new Mod(Attributes.ARMOR, Nightvein.id("wolf_armor"), 6, AttributeModifier.Operation.ADD_VALUE),
            new Mod(Attributes.JUMP_STRENGTH, Nightvein.id("wolf_jump"), 0.15, AttributeModifier.Operation.ADD_VALUE),
            new Mod(Attributes.SAFE_FALL_DISTANCE, Nightvein.id("wolf_fall"), 6, AttributeModifier.Operation.ADD_VALUE),
            new Mod(Attributes.STEP_HEIGHT, Nightvein.id("wolf_step"), 0.4, AttributeModifier.Operation.ADD_VALUE),
    };

    private Werewolves() {}

    /** Carries the curse: a cursed player in either shape, or a werewolf mob. */
    public static boolean isLycan(Entity e) {
        return e instanceof Werewolf || e instanceof Player p && Vampires.get(p).lycan();
    }

    /** In wolf shape right now: a werewolf mob, or a cursed player who has changed. */
    public static boolean isWolf(Entity e) {
        return e instanceof Werewolf || e instanceof Player p && Vampires.get(p).wolf();
    }

    public static boolean fullMoonNight(Level level) {
        return level.dimensionType().natural() && !level.dimensionType().hasFixedTime() && level.isNight() && level.getMoonPhase() == 0;
    }

    // ------------------------------------------------------------------ the curse

    /** A werewolf's bite took. Returns false for anyone it can't take: the cursed, the dead, the turning, creative. */
    public static boolean infect(ServerPlayer p) {
        VampData d = Vampires.get(p);
        if (d.lycan() || p.isCreative() || p.isSpectator()) return false;
        if (d.stage() != Stage.HUMAN) {
            p.displayClientMessage(Component.translatable("msg.nightvein.dead_blood").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        d.setLycan(true);
        p.displayClientMessage(Component.translatable("msg.nightvein.lycan.bitten").withStyle(ChatFormatting.GOLD), false);
        p.displayClientMessage(Component.translatable("msg.nightvein.lycan.hint").withStyle(ChatFormatting.GRAY), false);
        p.level().playSound(null, p.blockPosition(), ModSounds.HOWL.get(), SoundSource.PLAYERS, 0.5f, 0.8f);
        Awards.award(p, Awards.MOONSTRUCK);
        Vampires.sync(p);
        return true;
    }

    public static boolean tryInfect(ServerPlayer p, RandomSource r, float chance) {
        return r.nextFloat() < chance && infect(p);
    }

    public enum CureResult { NOT_CURSED, FULL_MOON, CURED }

    /** Wolfsbane. Works in human shape on any night but a full moon's. */
    public static CureResult cure(ServerPlayer p, boolean fullMoon) {
        VampData d = Vampires.get(p);
        if (!d.lycan()) return CureResult.NOT_CURSED;
        if (fullMoon || d.moonbound) {
            p.displayClientMessage(Component.translatable("msg.nightvein.lycan.moon_wont").withStyle(ChatFormatting.GOLD), true);
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
            return CureResult.FULL_MOON;
        }
        if (d.wolf()) transform(p, false, true);
        d.setLycan(false);
        p.removeEffect(MobEffects.NIGHT_VISION);
        p.level().playSound(null, p.blockPosition(), ModSounds.CURE.get(), SoundSource.PLAYERS, 1f, 0.8f);
        p.displayClientMessage(Component.translatable("msg.nightvein.lycan.cured").withStyle(ChatFormatting.GOLD), false);
        Awards.award(p, Awards.WOLFSBANE);
        Vampires.refresh(p);
        Vampires.sync(p);
        return CureResult.CURED;
    }

    // ------------------------------------------------------------------ changing shape

    /**
     * Changes shape. {@code forced} is the moon (or hunger, or a cure): no cost, and the moon's change can't be undone
     * by choice until dawn. Returns whether the shape changed.
     */
    public static boolean transform(ServerPlayer p, boolean toWolf, boolean forced) {
        VampData d = Vampires.get(p);
        if (!d.lycan() || d.wolf() == toWolf) return false;
        if (!forced) {
            if (d.moonbound) {
                p.displayClientMessage(Component.translatable("msg.nightvein.lycan.moonbound").withStyle(ChatFormatting.GOLD), true);
                return false;
            }
            if (toWolf && p.getFoodData().getFoodLevel() < MIN_FOOD && !p.isCreative()) {
                p.displayClientMessage(Component.translatable("msg.nightvein.lycan.hungry").withStyle(ChatFormatting.GRAY), true);
                return false;
            }
            if (toWolf && !p.isCreative()) p.causeFoodExhaustion(4f * TRANSFORM_FOOD);
        }
        d.setWolf(toWolf);
        if (!toWolf) p.removeEffect(MobEffects.NIGHT_VISION);
        ServerLevel level = p.serverLevel();
        level.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 20, 0.4, 0.6, 0.4, 0.02);
        level.sendParticles(Powers.BLOOD, p.getX(), p.getY() + 1, p.getZ(), 10, 0.4, 0.6, 0.4, 0);
        level.playSound(null, p.blockPosition(), ModSounds.TRANSFORM.get(), SoundSource.PLAYERS, 1f, toWolf ? 0.9f : 1.2f);
        Vampires.refresh(p);
        Vampires.sync(p);
        return true;
    }

    /** Puts the wolf's attribute modifiers on or takes them off. Transient, so login and respawn call it again. */
    public static void applyModifiers(Player p) {
        boolean wolf = Vampires.get(p).wolf();
        for (Mod m : WOLF_MODS) {
            AttributeInstance inst = p.getAttribute(m.attribute);
            if (inst == null) continue;
            inst.removeModifier(m.id);
            if (wolf) inst.addTransientModifier(new AttributeModifier(m.id, m.amount, m.op));
        }
    }

    /** What the moon does tonight. Separate from the tick so tests can say whether it's full. */
    public static void applyMoon(ServerPlayer p, VampData d, boolean fullMoon) {
        if (!d.lycan()) return;
        if (fullMoon && !d.moonbound) {
            if (!d.wolf()) transform(p, true, true);
            d.moonbound = true;
            p.displayClientMessage(Component.translatable("msg.nightvein.lycan.moon").withStyle(ChatFormatting.GOLD), true);
            p.level().playSound(null, p.blockPosition(), ModSounds.HOWL.get(), SoundSource.PLAYERS, 2f, 1f);
            Awards.award(p, Awards.FULL_MOON);
            Vampires.sync(p);
        } else if (!fullMoon && d.moonbound) {
            d.moonbound = false;
            transform(p, false, true);
            p.displayClientMessage(Component.translatable("msg.nightvein.lycan.dawn").withStyle(ChatFormatting.GRAY), true);
        }
    }

    public static void tick(ServerPlayer p, VampData d) {
        if (!d.lycan()) return;
        if (d.leapCooldown > 0) d.leapCooldown--;
        if (d.howlCooldown > 0) d.howlCooldown--;
        if (p.tickCount % 20 == 0) applyMoon(p, d, fullMoonNight(p.level()));
        if (!d.wolf()) return;
        if (!p.isCreative()) p.causeFoodExhaustion(0.01f);
        MobEffectInstance nv = p.getEffect(MobEffects.NIGHT_VISION);
        if (nv == null || nv.getDuration() < 220) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, false));
        if (p.tickCount % regenInterval() == 0 && canRegenerate(p)) p.heal(1);
        if (p.getFoodData().getFoodLevel() <= STARVING_FOOD && !d.moonbound && !p.isCreative()) {
            transform(p, false, true);
            p.displayClientMessage(Component.translatable("msg.nightvein.lycan.starving").withStyle(ChatFormatting.GRAY), true);
        }
        if (p.tickCount % 20 == 0) Vampires.sync(p);
    }

    public static int regenInterval() {
        return 30;
    }

    /** Wounds close by themselves, unless something's burning. */
    public static boolean canRegenerate(LivingEntity e) {
        return e.getHealth() < e.getMaxHealth() && e.getRemainingFireTicks() <= 0 && !e.isOnFire()
                && (!(e instanceof Player p) || p.getFoodData().getFoodLevel() >= 6);
    }

    // ------------------------------------------------------------------ leap and howl

    public static boolean canLeap(VampData d) {
        return d.lycan() && d.wolf() && d.leapCooldown == 0;
    }

    /** The client throws itself; the server only checks it was allowed and starts the cooldown. */
    public static boolean leap(ServerPlayer p) {
        VampData d = Vampires.get(p);
        if (!canLeap(d)) return false;
        d.leapCooldown = LEAP_COOLDOWN;
        p.resetFallDistance();
        p.level().playSound(null, p.blockPosition(), ModSounds.WEREWOLF_GROWL.get(), SoundSource.PLAYERS, 0.8f, 1.3f);
        Vampires.sync(p);
        return true;
    }

    /** Cows the monsters around you (weak and slow), fires you up, and rallies your tamed wolves. Returns how many it reached. */
    public static int howl(ServerPlayer p) {
        VampData d = Vampires.get(p);
        if (!d.lycan() || !d.wolf()) return 0;
        if (d.howlCooldown > 0) {
            p.displayClientMessage(Component.translatable("msg.nightvein.cooldown", (d.howlCooldown + 19) / 20).withStyle(ChatFormatting.RED), true);
            return 0;
        }
        d.howlCooldown = HOWL_COOLDOWN;
        ServerLevel level = p.serverLevel();
        level.playSound(null, p.blockPosition(), ModSounds.HOWL.get(), SoundSource.PLAYERS, 4f, 0.95f + p.getRandom().nextFloat() * 0.1f);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
        int n = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(HOWL_RANGE), m -> m.isAlive() && m.distanceToSqr(p) < HOWL_RANGE * HOWL_RANGE)) {
            if (m instanceof Wolf w && w.isOwnedBy(p)) {
                w.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 1));
                w.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0));
                n++;
            } else if (m instanceof Enemy && !(m instanceof Werewolf) && !(m instanceof WitherBoss || m instanceof EnderDragon || m instanceof Warden)) {
                m.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
                m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1));
                n++;
            }
        }
        level.sendParticles(ParticleTypes.SONIC_BOOM, p.getX(), p.getEyeY(), p.getZ(), 1, 0, 0, 0, 0);
        Vampires.sync(p);
        return n;
    }
}
