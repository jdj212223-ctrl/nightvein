package com.nightvein.vamp;

import com.nightvein.Nightvein;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/**
 * The Nightvein advancements (data/nightvein/advancement). None has a vanilla trigger; each is a single
 * {@code minecraft:impossible} criterion that the code grants when the moment comes.
 */
public final class Awards {
    public static final String ROOT = "root", HAWTHORN = "hawthorn", TURNED = "turned", FIRST_SKILL = "first_skill",
            BAT_FORM = "bat_form", DOMINATE = "dominate", ELDER = "elder", COFFIN = "coffin", HUNTED = "hunted",
            HUNTER_SLAIN = "hunter_slain", CURED = "cured", SIRE = "sire", UNSEEN = "unseen", CAPTAIN_SLAIN = "captain_slain",
            MOONSTRUCK = "moonstruck", FULL_MOON = "full_moon", OLD_ENEMIES = "old_enemies", WOLFSBANE = "wolfsbane";
    public static final String[] ALL = {ROOT, HAWTHORN, TURNED, FIRST_SKILL, BAT_FORM, DOMINATE, ELDER, COFFIN, HUNTED, HUNTER_SLAIN, CURED,
            SIRE, UNSEEN, CAPTAIN_SLAIN, MOONSTRUCK, FULL_MOON, OLD_ENEMIES, WOLFSBANE};
    private static final String CRITERION = "done";

    private Awards() {}

    /** Grants it (and the root, so the tab shows up). Quietly does nothing if a datapack took it away. */
    public static void award(ServerPlayer player, String name) {
        if (!name.equals(ROOT)) award(player, ROOT);
        AdvancementHolder holder = player.server.getAdvancements().get(Nightvein.id(name));
        if (holder != null) player.getAdvancements().award(holder, CRITERION);
    }

    public static boolean has(ServerPlayer player, String name) {
        AdvancementHolder holder = player.server.getAdvancements().get(Nightvein.id(name));
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }
}
