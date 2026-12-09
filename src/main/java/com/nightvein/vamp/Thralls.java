package com.nightvein.vamp;

import com.nightvein.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Dominate: mobs whose will belongs to a vampire for a while. A thrall won't target its master (or its master's other
 * thralls), follows them about, and goes for whatever they fight or whatever hurts them. Not saved: a restart frees them.
 */
public final class Thralls {
    private static final Map<UUID, Thrall> THRALLS = new LinkedHashMap<>();

    private record Thrall(ServerLevel level, int entityId, UUID owner, long since, long until) {}

    private Thralls() {}

    public static int duration(int level) {
        return level >= 2 ? 1200 : 600;
    }

    public static int cap(int level) {
        return level >= 2 ? 3 : 1;
    }

    /** Takes the mob. If that's more thralls than Dominate allows, the oldest goes free. */
    public static void bind(ServerPlayer owner, Mob mob, int level) {
        ServerLevel sl = owner.serverLevel();
        THRALLS.remove(mob.getUUID());
        while (count(owner) >= cap(level)) {
            THRALLS.entrySet().stream().filter(e -> e.getValue().owner.equals(owner.getUUID()))
                    .min(Comparator.comparingLong(e -> e.getValue().since))
                    .ifPresent(e -> free(e.getKey(), e.getValue(), true));
        }
        THRALLS.put(mob.getUUID(), new Thrall(sl, mob.getId(), owner.getUUID(), sl.getGameTime(), sl.getGameTime() + duration(level)));
        Stuns.release(mob);
        mob.setTarget(null);
        mob.setPersistenceRequired();
        sl.playSound(null, mob.blockPosition(), ModSounds.DOMINATE.get(), SoundSource.PLAYERS, 1f, 1f);
        sl.sendParticles(ParticleTypes.WITCH, mob.getX(), mob.getEyeY(), mob.getZ(), 20, 0.3, 0.3, 0.3, 0.05);
        owner.displayClientMessage(Component.translatable("msg.nightvein.thrall").withStyle(ChatFormatting.DARK_PURPLE), true);
        Awards.award(owner, Awards.DOMINATE);
        syncCount(owner);
    }

    public static int count(ServerPlayer owner) {
        int n = 0;
        for (Thrall t : THRALLS.values()) if (t.owner.equals(owner.getUUID())) n++;
        return n;
    }

    /** Who this serves: the vampire holding it as a thrall, or the one who sired it. */
    @Nullable
    public static UUID ownerOf(LivingEntity e) {
        Thrall t = THRALLS.get(e.getUUID());
        if (t != null) return t.owner;
        return e instanceof com.nightvein.entity.Nightwalker n ? n.sire() : null;
    }

    public static boolean isThrallOf(LivingEntity e, LivingEntity owner) {
        Thrall t = THRALLS.get(e.getUUID());
        return owner != null && t != null && owner.getUUID().equals(t.owner);
    }

    /** Would {@code mob} be turning on its own side by targeting {@code target}? */
    public static boolean loyalTo(LivingEntity mob, @Nullable LivingEntity target) {
        UUID owner = ownerOf(mob);
        if (owner == null || target == null) return false;
        return target.getUUID().equals(owner) || owner.equals(ownerOf(target));
    }

    public static void releaseAll(ServerPlayer owner) {
        Iterator<Map.Entry<UUID, Thrall>> it = THRALLS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Thrall> e = it.next();
            if (e.getValue().owner.equals(owner.getUUID())) {
                it.remove();
                calm(e.getValue());
            }
        }
        syncCount(owner);
    }

    private static void free(UUID id, Thrall t, boolean tell) {
        THRALLS.remove(id);
        calm(t);
        ServerPlayer owner = t.level.getServer().getPlayerList().getPlayer(t.owner);
        if (owner != null) {
            if (tell) owner.displayClientMessage(Component.translatable("msg.nightvein.thrall.free").withStyle(ChatFormatting.GRAY), true);
            syncCount(owner);
        }
    }

    private static void calm(Thrall t) {
        if (t.level.getEntity(t.entityId) instanceof Mob mob) mob.setTarget(null);
    }

    private static void syncCount(ServerPlayer owner) {
        VampData d = Vampires.get(owner);
        int n = count(owner);
        if (d.thralls != n) {
            d.thralls = n;
            Vampires.sync(owner);
        }
    }

    /** Once per server tick. */
    public static void tick() {
        for (Map.Entry<UUID, Thrall> e : List.copyOf(THRALLS.entrySet())) {
            Thrall t = e.getValue();
            ServerPlayer owner = t.level.getServer().getPlayerList().getPlayer(t.owner);
            if (!(t.level.getEntity(t.entityId) instanceof Mob mob) || !mob.isAlive()) {
                THRALLS.remove(e.getKey());
                if (owner != null) syncCount(owner);
                continue;
            }
            if (owner == null || !owner.isAlive() || owner.level() != mob.level() || !Vampires.get(owner).isVampire()
                    || t.level.getGameTime() >= t.until) {
                free(e.getKey(), t, owner != null);
                continue;
            }
            serve(mob, owner, t.level);
        }
    }

    private static void serve(Mob mob, ServerPlayer owner, ServerLevel level) {
        LivingEntity target = mob.getTarget();
        if (loyalTo(mob, target)) mob.setTarget(target = null);
        LivingEntity want = enemyOf(owner, mob);
        if (want != null && want != target) mob.setTarget(target = want);
        if ((target == null || !target.isAlive()) && mob.tickCount % 10 == 0 && mob.distanceToSqr(owner) > 5 * 5) {
            if (mob.distanceToSqr(owner) > 40 * 40) mob.teleportTo(owner.getX(), owner.getY(), owner.getZ());
            else mob.getNavigation().moveTo(owner, 1.2);
        }
        if (mob.tickCount % 20 == 0) level.sendParticles(ParticleTypes.WITCH, mob.getX(), mob.getEyeY() + 0.3, mob.getZ(), 2, 0.2, 0.1, 0.2, 0);
    }

    /** Whatever the master hit in the last ten seconds, or else whatever hit them. */
    @Nullable
    public static LivingEntity enemyOf(ServerPlayer owner, Mob mob) {
        LivingEntity hit = owner.getLastHurtMob();
        if (usable(hit, owner, mob) && owner.tickCount - owner.getLastHurtMobTimestamp() < 200) return hit;
        LivingEntity by = owner.getLastHurtByMob();
        if (usable(by, owner, mob) && owner.tickCount - owner.getLastHurtByMobTimestamp() < 200) return by;
        return null;
    }

    private static boolean usable(@Nullable LivingEntity e, ServerPlayer owner, Mob mob) {
        return e != null && e.isAlive() && e != mob && e != owner && !loyalTo(mob, e) && e.level() == mob.level();
    }
}
