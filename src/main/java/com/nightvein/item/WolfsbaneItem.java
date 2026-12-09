package com.nightvein.item;

import com.nightvein.vamp.Werewolves;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Cures lycanthropy, on any night but a full moon's. */
public class WolfsbaneItem extends DrinkItem {
    public WolfsbaneItem(Properties props) {
        super(props);
    }

    @Override
    protected void drink(ServerPlayer player, ItemStack stack) {
        Werewolves.cure(player, Werewolves.fullMoonNight(player.level()));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.nightvein.wolfsbane_tincture.desc").withStyle(ChatFormatting.GRAY));
    }
}
