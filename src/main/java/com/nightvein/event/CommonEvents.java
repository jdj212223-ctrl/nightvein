package com.nightvein.event;

import com.nightvein.Nightvein;
import com.nightvein.command.NightveinCommand;
import com.nightvein.entity.VampireHunter;
import com.nightvein.item.WoodenStakeItem;
import com.nightvein.vamp.Awards;
import com.nightvein.vamp.Powers;
import com.nightvein.vamp.Thralls;
import com.nightvein.vamp.Werewolves;
import net.minecraft.network.chat.Component;
import com.nightvein.registry.ModItems;
import com.nightvein.registry.ModSounds;
import com.nightvein.vamp.BatForm;
import com.nightvein.vamp.Skill;
import com.nightvein.vamp.Stage;
import com.nightvein.vamp.Stuns;
import com.nightvein.vamp.Tackle;
import com.nightvein.vamp.VampData;
import com.nightvein.vamp.VampTicker;
import com.nightvein.vamp.Vampires;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = Nightvein.MODID)
public final class CommonEvents {
    private CommonEvents() {}

    @SubscribeEvent
    public static void playerTick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p) VampTicker.tick(p);
    }

    @SubscribeEvent
    public static void serverTick(ServerTickEvent.Post e) {
        Stuns.tick();
        Thralls.tick();
        if (e.getServer().getTickCount() % 200 == 0) com.nightvein.vamp.Sires.prune(e.getServer().overworld());
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) restore(p);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            Tackle.forget(p);
            Thralls.releaseAll(p);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        VampData d = Vampires.get(p);
        // Death doesn't cure you. Dying while turning just finishes it.
        if (d.stage() == Stage.TURNING) Vampires.completeTurning(p);
        if (d.bat()) d.setBat(false);
        d.hidden = false;
        d.staked = 0;
        d.setWolf(false); // you wake up in your own skin; the moon may have other ideas
        if (d.isVampire()) d.setBlood(Math.max(d.blood(), 6));
        restore(p);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) restore(p);
    }

    private static void restore(ServerPlayer p) {
        Vampires.refresh(p);
        VampData d = Vampires.get(p);
        if (d.isVampire() && d.bat()) BatForm.apply(p, d.level(Skill.BAT_FORM));
        Vampires.sync(p);
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking e) {
        if (e.getEntity() instanceof ServerPlayer viewer && e.getTarget() instanceof Player target) Vampires.syncTo(viewer, target);
    }

    /** Bats can't fight or dig. Striking from the Shadow Cloak shows you for a moment. */
    @SubscribeEvent
    public static void attack(AttackEntityEvent e) {
        VampData d = Vampires.get(e.getEntity());
        if (d.bat()) e.setCanceled(true);
        else if (d.isVampire() && e.getEntity() instanceof ServerPlayer p) Powers.reveal(p, d);
    }

    /** Stakes, and hunters' hawthorn-tipped bolts, against anything a vampire. */
    @SubscribeEvent
    public static void incomingDamage(LivingIncomingDamageEvent e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide) return;
        DamageSource src = e.getSource();
        Entity attacker = src.getEntity();
        wolfDamage(e, victim, src, attacker);
        if (!Vampires.isVampire(victim)) return;
        if (attacker instanceof LivingEntity le && src.getDirectEntity() == attacker && le.getMainHandItem().getItem() instanceof WoodenStakeItem) {
            e.setAmount(e.getAmount() * (attacker instanceof net.minecraft.world.entity.player.Player ? WoodenStakeItem.VAMPIRE_MULTIPLIER : 2f));
            victim.level().playSound(null, victim.blockPosition(), ModSounds.STAKE.get(), SoundSource.HOSTILE, 1f, 0.9f);
            if (victim instanceof ServerPlayer vp) Vampires.stake(vp, WoodenStakeItem.STAKED_TICKS);
        } else if (attacker instanceof VampireHunter && src.getDirectEntity() instanceof Projectile) {
            e.setAmount(e.getAmount() * 1.5f);
            if (victim instanceof ServerPlayer vp) Vampires.stake(vp, 40);
        }
    }

    /**
     * Werewolves: a player in wolf shape biting a person can pass the curse on, and claws hit the dead harder.
     * Anything in wolf shape takes more from fire and from hunters' bolts.
     */
    private static void wolfDamage(LivingIncomingDamageEvent e, LivingEntity victim, DamageSource src, Entity attacker) {
        if (attacker instanceof ServerPlayer wolf && Vampires.get(wolf).wolf() && src.getDirectEntity() == attacker) {
            if (Vampires.isVampire(victim)) e.setAmount(e.getAmount() * Werewolves.VS_VAMPIRES);
            if (victim instanceof ServerPlayer vp) Werewolves.tryInfect(vp, wolf.getRandom(), Werewolves.INFECT_CHANCE);
        } else if (attacker instanceof com.nightvein.entity.Werewolf && Vampires.isVampire(victim)) {
            e.setAmount(e.getAmount() * Werewolves.VS_VAMPIRES);
        }
        if (Werewolves.isWolf(victim) && (src.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)
                || attacker instanceof VampireHunter && src.getDirectEntity() instanceof Projectile) && victim instanceof Player) {
            e.setAmount(e.getAmount() * Werewolves.WOLF_WEAKNESS); // the mob applies its own fire weakness
        }
    }

    /** Paws can't use items; they can eat. */
    @SubscribeEvent
    public static void useItem(PlayerInteractEvent.RightClickItem e) {
        if (Vampires.get(e.getEntity()).wolf() && !e.getItemStack().has(net.minecraft.core.component.DataComponents.FOOD)) {
            e.setCanceled(true);
            if (!e.getLevel().isClientSide) e.getEntity().displayClientMessage(Component.translatable("msg.nightvein.lycan.no_items"), true);
        }
    }

    @SubscribeEvent
    public static void useOnBlock(PlayerInteractEvent.RightClickBlock e) {
        if (Vampires.get(e.getEntity()).wolf() && !e.getItemStack().has(net.minecraft.core.component.DataComponents.FOOD)) {
            e.setUseItem(net.neoforged.neoforge.common.util.TriState.FALSE);
        }
    }

    /** Thralls don't turn on their master; nothing picks a cloaked vampire out of the dark from far off. */
    @SubscribeEvent
    public static void changeTarget(LivingChangeTargetEvent e) {
        LivingEntity mob = e.getEntity(), target = e.getNewAboutToBeSetTarget();
        if (target == null) return;
        if (Thralls.loyalTo(mob, target)) {
            e.setCanceled(true);
            return;
        }
        if (target instanceof ServerPlayer p) {
            VampData d = Vampires.get(p);
            double r = VampTicker.cloakLoseRange(d.level(Skill.SHADOW_CLOAK));
            if (d.hidden && mob.distanceToSqr(p) > r * r) e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent e) {
        if (e.getEntity() instanceof VampireHunter && e.getSource().getEntity() instanceof ServerPlayer killer) {
            Awards.award(killer, Awards.HUNTER_SLAIN);
            if (e.getEntity() instanceof com.nightvein.entity.HunterCaptain) Awards.award(killer, Awards.CAPTAIN_SLAIN);
        }
        if (e.getSource().getEntity() instanceof ServerPlayer killer) {
            LivingEntity dead = e.getEntity();
            VampData kd = Vampires.get(killer);
            if (kd.isVampire() && Werewolves.isLycan(dead) || kd.lycan() && Vampires.isVampire(dead)) Awards.award(killer, Awards.OLD_ENEMIES);
        }
        if (e.getEntity() instanceof net.minecraft.world.entity.npc.AbstractVillager v && !v.level().isClientSide) com.nightvein.vamp.Sires.onDeath(v);
    }

    @SubscribeEvent
    public static void breakSpeed(PlayerEvent.BreakSpeed e) {
        if (Vampires.get(e.getEntity()).bat()) e.setNewSpeed(0);
    }

    /** A vampire sneaking with a glass bottle draws blood from whatever they use it on. */
    @SubscribeEvent
    public static void fillBottle(PlayerInteractEvent.EntityInteract e) {
        Player player = e.getEntity();
        ItemStack held = e.getItemStack();
        if (!held.is(Items.GLASS_BOTTLE) || !player.isShiftKeyDown() || !(e.getTarget() instanceof LivingEntity target)) return;
        if (!Vampires.get(player).isVampire() || Vampires.bloodIn(target) < 1) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
        if (player.level().isClientSide) return;
        target.hurt(player.damageSources().playerAttack(player), 3);
        player.level().playSound(null, target.blockPosition(), ModSounds.BITE.get(), SoundSource.PLAYERS, 0.6f, 1.4f);
        if (!player.hasInfiniteMaterials()) held.shrink(1);
        ItemStack blood = new ItemStack(ModItems.BLOOD_BOTTLE.get());
        if (!player.getInventory().add(blood)) player.drop(blood, false);
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        NightveinCommand.register(e.getDispatcher());
    }
}
