package com.nightvein.block;

import com.nightvein.registry.ModSounds;
import com.nightvein.vamp.Awards;
import com.nightvein.vamp.Vampires;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;

/** Sleeping the day away. Vanilla thinks a coffin is a bed; these hooks let a vampire use it when a bed won't work. */
@EventBusSubscriber(modid = com.nightvein.Nightvein.MODID)
public final class Coffins {
    public static final long DUSK = 13000;

    private Coffins() {}

    public static boolean isDaytime(Level level) {
        return level.isDay() && !level.dimensionType().hasFixedTime();
    }

    /** The next dusk after this time of day. */
    public static long duskAfter(long dayTime) {
        long t = Math.floorMod(dayTime, 24000L);
        long day = dayTime - t;
        return t < DUSK ? day + DUSK : day + 24000L + DUSK;
    }

    public static boolean inCoffin(LivingEntity e) {
        return e.isSleeping() && e.getSleepingPos().map(pos -> e.level().getBlockState(pos).getBlock() instanceof CoffinBlock).orElse(false);
    }

    /** Vanilla refuses by day; a vampire in a coffin may. Nobody else gets into one at all (the block says so). */
    @SubscribeEvent
    public static void canSleep(CanPlayerSleepEvent e) {
        if (!(e.getState().getBlock() instanceof CoffinBlock)) return;
        if (!Vampires.get(e.getEntity()).isVampire()) {
            e.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
        } else if (e.getVanillaProblem() == Player.BedSleepingProblem.NOT_POSSIBLE_NOW) {
            e.setProblem(null);
        }
    }

    /** Players get kicked out of bed when the sun is up; not out of a coffin. */
    @SubscribeEvent
    public static void keepSleeping(CanContinueSleepingEvent e) {
        if (e.getProblem() == Player.BedSleepingProblem.NOT_POSSIBLE_NOW && e.getEntity() instanceof Player p
                && Vampires.get(p).isVampire() && inCoffin(p)) {
            e.setContinueSleeping(true);
        }
    }

    /** Everyone slept through the day: wake at dusk instead of the next morning. */
    @SubscribeEvent
    public static void sleptThroughDay(SleepFinishedTimeEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !isDaytime(level)) return;
        e.setTimeAddition(duskAfter(level.getDayTime()));
        for (ServerPlayer p : level.players()) {
            if (!inCoffin(p)) continue;
            Awards.award(p, Awards.COFFIN);
            p.displayClientMessage(Component.translatable("msg.nightvein.dusk").withStyle(ChatFormatting.DARK_RED), true);
            level.playSound(null, p.blockPosition(), ModSounds.COFFIN.get(), SoundSource.BLOCKS, 0.8f, 0.8f);
        }
    }
}
