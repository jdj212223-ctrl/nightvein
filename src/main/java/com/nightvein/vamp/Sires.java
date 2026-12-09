package com.nightvein.vamp;

import com.nightvein.entity.Nightwalker;
import com.nightvein.registry.ModEntities;
import com.nightvein.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Bloodlines. A villager that dies within a few seconds of a vampire player's bite to the neck doesn't stay dead: it
 * gets back up as a Nightwalker that serves whoever bit it (a fledgling). A sire holds at most {@link #CAP}.
 */
public final class Sires {
    public static final int CAP = 3;
    /** How long after the bite the death still counts. */
    public static final int WINDOW = 200;
    /** Making one of these is noticed. */
    public static final float INFAMY = 5f;
    private static final Map<UUID, Mark> MARKS = new HashMap<>();

    private record Mark(UUID sire, long until) {}

    private Sires() {}

    /** A vampire player's bite to the neck. */
    public static void mark(ServerPlayer sire, AbstractVillager victim) {
        MARKS.put(victim.getUUID(), new Mark(sire.getUUID(), victim.level().getGameTime() + WINDOW));
    }

    public static int fledglings(ServerPlayer sire) {
        return sire.serverLevel().getEntities(ModEntities.NIGHTWALKER.get(), n -> sire.getUUID().equals(n.sire()) && n.isAlive()).size();
    }

    /** Called on the villager's death. Returns the fledgling, or null if it stays dead. */
    @Nullable
    public static Nightwalker onDeath(AbstractVillager villager) {
        Mark mark = MARKS.remove(villager.getUUID());
        if (mark == null || !(villager.level() instanceof ServerLevel level) || level.getGameTime() > mark.until) return null;
        ServerPlayer sire = level.getServer().getPlayerList().getPlayer(mark.sire);
        if (sire == null || !Vampires.get(sire).isVampire()) return null;
        if (fledglings(sire) >= CAP) {
            sire.displayClientMessage(Component.translatable("msg.nightvein.sired.full", CAP).withStyle(ChatFormatting.GRAY), true);
            return null;
        }
        Nightwalker n = ModEntities.NIGHTWALKER.get().create(level);
        if (n == null) return null;
        n.moveTo(villager.getX(), villager.getY(), villager.getZ(), villager.getYRot(), 0);
        EventHooks.finalizeMobSpawn(n, level, level.getCurrentDifficultyAt(villager.blockPosition()), MobSpawnType.CONVERSION, null);
        n.setSire(sire);
        level.addFreshEntity(n);
        level.sendParticles(Powers.BLOOD, n.getX(), n.getY() + 1, n.getZ(), 30, 0.3, 0.6, 0.3, 0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, n.getX(), n.getY() + 0.5, n.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
        level.playSound(null, n.blockPosition(), ModSounds.TURNED.get(), SoundSource.HOSTILE, 1f, 1.2f);
        sire.displayClientMessage(Component.translatable("msg.nightvein.sired").withStyle(ChatFormatting.DARK_RED), true);
        Vampires.get(sire).addInfamy(INFAMY);
        Awards.award(sire, Awards.SIRE);
        return n;
    }

    /** Drops marks that can no longer count. Cheap; runs now and then. */
    public static void prune(ServerLevel level) {
        MARKS.values().removeIf(m -> level.getGameTime() > m.until);
    }
}
