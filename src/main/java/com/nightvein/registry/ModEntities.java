package com.nightvein.registry;

import com.nightvein.Nightvein;
import com.nightvein.entity.HunterCaptain;
import com.nightvein.entity.Nightwalker;
import com.nightvein.entity.VampireHunter;
import com.nightvein.entity.Werewolf;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Nightvein.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Nightwalker>> NIGHTWALKER = ENTITIES.register("nightwalker",
            () -> EntityType.Builder.of(Nightwalker::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.95f)
                    .eyeHeight(1.74f)
                    .clientTrackingRange(8)
                    .build("nightwalker"));

    public static final DeferredHolder<EntityType<?>, EntityType<VampireHunter>> VAMPIRE_HUNTER = ENTITIES.register("vampire_hunter",
            () -> EntityType.Builder.<VampireHunter>of(VampireHunter::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.95f)
                    .passengerAttachments(2.0f)
                    .ridingOffset(-0.6f)
                    .clientTrackingRange(10)
                    .build("vampire_hunter"));

    public static final DeferredHolder<EntityType<?>, EntityType<HunterCaptain>> HUNTER_CAPTAIN = ENTITIES.register("hunter_captain",
            () -> EntityType.Builder.<HunterCaptain>of(HunterCaptain::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.95f)
                    .passengerAttachments(2.0f)
                    .ridingOffset(-0.6f)
                    .clientTrackingRange(10)
                    .build("hunter_captain"));

    public static final DeferredHolder<EntityType<?>, EntityType<Werewolf>> WEREWOLF = ENTITIES.register("werewolf",
            () -> EntityType.Builder.of(Werewolf::new, MobCategory.MONSTER)
                    .sized(0.7f, 2.25f)
                    .eyeHeight(2.0f)
                    .clientTrackingRange(10)
                    .build("werewolf"));

    private ModEntities() {}
}
