package com.nightvein.event;

import com.nightvein.Nightvein;
import com.nightvein.entity.HunterCaptain;
import com.nightvein.entity.Nightwalker;
import com.nightvein.entity.VampireHunter;
import com.nightvein.entity.Werewolf;
import com.nightvein.registry.ModEntities;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@EventBusSubscriber(modid = Nightvein.MODID)
public final class ModEvents {
    private ModEvents() {}

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(ModEntities.NIGHTWALKER.get(), Nightwalker.createAttributes().build());
        e.put(ModEntities.VAMPIRE_HUNTER.get(), VampireHunter.createAttributes().build());
        e.put(ModEntities.HUNTER_CAPTAIN.get(), HunterCaptain.createAttributes().build());
        e.put(ModEntities.WEREWOLF.get(), Werewolf.createAttributes().build());
    }

    @SubscribeEvent
    public static void spawnPlacements(RegisterSpawnPlacementsEvent e) {
        e.register(ModEntities.NIGHTWALKER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(ModEntities.WEREWOLF.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Werewolf::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
