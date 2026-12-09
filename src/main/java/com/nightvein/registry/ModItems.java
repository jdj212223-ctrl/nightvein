package com.nightvein.registry;

import com.nightvein.Nightvein;
import com.nightvein.item.BloodBottleItem;
import com.nightvein.item.TinctureItem;
import com.nightvein.item.WolfsbaneItem;
import com.nightvein.item.WoodenStakeItem;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Nightvein.MODID);

    public static final DeferredItem<BloodBottleItem> BLOOD_BOTTLE = ITEMS.register("blood_bottle",
            () -> new BloodBottleItem(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
    public static final DeferredItem<TinctureItem> HAWTHORN_TINCTURE = ITEMS.register("hawthorn_tincture",
            () -> new TinctureItem(TinctureItem.Kind.HAWTHORN, new Item.Properties().stacksTo(8)));
    public static final DeferredItem<TinctureItem> SUNLIT_TINCTURE = ITEMS.register("sunlit_tincture",
            () -> new TinctureItem(TinctureItem.Kind.SUNLIT, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<DeferredSpawnEggItem> NIGHTWALKER_SPAWN_EGG = ITEMS.register("nightwalker_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.NIGHTWALKER, 0x1A1418, 0xB0182A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> VAMPIRE_HUNTER_SPAWN_EGG = ITEMS.register("vampire_hunter_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.VAMPIRE_HUNTER, 0x2A1E1A, 0xC8A070, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUNTER_CAPTAIN_SPAWN_EGG = ITEMS.register("hunter_captain_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.HUNTER_CAPTAIN, 0x461218, 0xC8A03C, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> WEREWOLF_SPAWN_EGG = ITEMS.register("werewolf_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.WEREWOLF, 0x54483F, 0xFFC428, new Item.Properties()));
    public static final DeferredItem<WolfsbaneItem> WOLFSBANE_TINCTURE = ITEMS.register("wolfsbane_tincture",
            () -> new WolfsbaneItem(new Item.Properties().stacksTo(8)));
    public static final DeferredItem<WoodenStakeItem> WOODEN_STAKE = ITEMS.register("wooden_stake",
            () -> new WoodenStakeItem(Tiers.WOOD, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.WOOD, 2, -2.2f))));
    public static final DeferredItem<BedItem> COFFIN = ITEMS.register("coffin",
            () -> new BedItem(ModBlocks.COFFIN.get(), new Item.Properties().stacksTo(1)));

    private ModItems() {}
}
