package com.nightvein.vamp;

import com.nightvein.NightveinConfig;
import com.nightvein.entity.VampireHunter;
import com.nightvein.registry.ModEntities;
import com.nightvein.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;

/**
 * Infamy, and what it brings. Feeding on people gets you noticed; get noticed enough and, some night, a horn sounds and
 * hunters come over the horizon for you. A hunt spends most of your infamy and you get a day's grace before the next.
 */
public final class Hunts {
    /** Ticks between the chances, at night, that a hunt sets out. */
    public static final int CHECK_INTERVAL = 200;
    public static final float CHANCE = 0.2f;
    /** A hunt costs this much infamy. */
    public static final float INFAMY_SPENT = 10f;
    public static final int GRACE_TICKS = 24000;
    /** Infamy at which a Hunter Captain leads the hunt. */
    public static final float CAPTAIN_INFAMY = 30f;
    /** A minute's worth of good behaviour forgives this much. */
    public static final float DECAY_PER_MINUTE = 0.5f;

    private Hunts() {}

    /**
     * Nobody to tell: the victim was asleep or hypnotised, or you came out of the Shadow Cloak to feed. Call before the
     * bite reveals you.
     */
    public static boolean unseen(VampData d, LivingEntity victim) {
        return d.hidden || victim.isSleeping() || Stuns.isStunned(victim);
    }

    /** What a bite does to your name. People notice when people go missing; nobody counts the cows. */
    public static float infamyFor(LivingEntity victim) {
        if (victim instanceof Player || victim instanceof AbstractVillager || victim instanceof AbstractIllager || victim instanceof Witch) return 3f;
        if (victim instanceof Animal) return 0.25f;
        return 0.5f;
    }

    public static int huntersFor(float infamy) {
        return Mth.clamp(1 + (int) (infamy / 15f), 1, 4);
    }

    /** Called every tick for a vampire; decays infamy, counts down the grace, and now and then rolls for a hunt. */
    public static void tick(ServerPlayer p, VampData d) {
        if (d.huntCooldown() > 0) d.setHuntCooldown(d.huntCooldown() - 1);
        if (p.tickCount % 1200 == 0) d.addInfamy(-DECAY_PER_MINUTE);
        if (p.tickCount % CHECK_INTERVAL == 0 && ready(p, d) && p.getRandom().nextFloat() < CHANCE) start(p);
    }

    public static boolean ready(ServerPlayer p, VampData d) {
        ServerLevel level = p.serverLevel();
        return NightveinConfig.hunters() && d.isVampire() && d.infamy() >= NightveinConfig.infamyForHunt() && d.huntCooldown() == 0
                && level.getDifficulty() != Difficulty.PEACEFUL && level.isNight() && level.dimensionType().natural()
                && !level.dimensionType().hasFixedTime() && !p.isCreative() && !p.isSpectator();
    }

    /** Sends a hunt now, whatever the time. Returns how many hunters came (0 if there was nowhere for them to stand). */
    public static int start(ServerPlayer p) {
        VampData d = Vampires.get(p);
        ServerLevel level = p.serverLevel();
        int want = huntersFor(d.infamy());
        boolean captain = d.infamy() >= CAPTAIN_INFAMY;
        BlockPos first = null;
        int sent = 0;
        for (int i = 0; i < want; i++) {
            BlockPos at = spot(level, p.blockPosition(), p.getRandom(), first);
            if (at == null) continue;
            VampireHunter h = (i == 0 && captain ? ModEntities.HUNTER_CAPTAIN.get() : ModEntities.VAMPIRE_HUNTER.get()).create(level);
            if (h == null) continue;
            h.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getRandom().nextFloat() * 360f, 0);
            EventHooks.finalizeMobSpawn(h, level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
            h.setFromHunt(true);
            h.setTarget(p);
            level.addFreshEntity(h);
            if (first == null) first = at;
            sent++;
        }
        if (sent == 0) return 0;
        level.playSound(null, first, ModSounds.HUNT_HORN.get(), SoundSource.HOSTILE, 6f, 0.9f + p.getRandom().nextFloat() * 0.2f);
        p.displayClientMessage(Component.translatable("msg.nightvein.hunt").withStyle(ChatFormatting.GOLD), false);
        if (captain) p.displayClientMessage(Component.translatable("msg.nightvein.captain").withStyle(ChatFormatting.RED), false);
        d.addInfamy(-INFAMY_SPENT);
        d.setHuntCooldown(GRACE_TICKS);
        Awards.award(p, Awards.HUNTED);
        Vampires.sync(p);
        return sent;
    }

    /** Somewhere 20-32 blocks out to stand, on solid ground under the open sky. Near {@code near} if given, so they come together. */
    @Nullable
    private static BlockPos spot(ServerLevel level, BlockPos around, RandomSource r, @Nullable BlockPos near) {
        for (int tries = 0; tries < 24; tries++) {
            int x, z;
            if (near == null) {
                double angle = r.nextDouble() * Math.PI * 2, dist = 20 + r.nextDouble() * 12;
                x = around.getX() + Mth.floor(Math.cos(angle) * dist);
                z = around.getZ() + Mth.floor(Math.sin(angle) * dist);
            } else {
                x = near.getX() + r.nextInt(7) - 3;
                z = near.getZ() + r.nextInt(7) - 3;
            }
            if (!level.hasChunkAt(new BlockPos(x, around.getY(), z))) continue;
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (Math.abs(pos.getY() - around.getY()) > 24) continue;
            BlockPos below = pos.below();
            if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) continue;
            if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(below).isEmpty()) continue;
            if (!level.noCollision(ModEntities.VAMPIRE_HUNTER.get().getSpawnAABB(x + 0.5, pos.getY(), z + 0.5))) continue;
            return pos;
        }
        return null;
    }
}
