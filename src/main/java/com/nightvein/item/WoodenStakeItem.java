package com.nightvein.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A poor sword and a very good argument. The damage against vampires is handled in CommonEvents#incomingDamage. */
public class WoodenStakeItem extends SwordItem {
    /** Damage multiplier against vampires (players and Nightwalkers). */
    public static final float VAMPIRE_MULTIPLIER = 3f;
    /** How long a vampire stays staked: no healing, no mist, no wings. */
    public static final int STAKED_TICKS = 100;

    public WoodenStakeItem(Tier tier, Properties props) {
        super(tier, props);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.nightvein.wooden_stake.desc").withStyle(ChatFormatting.GRAY));
    }
}
