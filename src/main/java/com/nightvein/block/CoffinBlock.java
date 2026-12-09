package com.nightvein.block;

import com.mojang.serialization.MapCodec;
import com.nightvein.registry.ModSounds;
import com.nightvein.vamp.Vampires;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Two blocks long, like a bed, and it is one as far as the game is concerned: it sets your spawn and you lie down in it.
 * Only vampires can, and only by day; sleeping through the day in one wakes you at dusk (see {@link Coffins}).
 * Drawn with a plain block model instead of a bed's block entity.
 */
public class CoffinBlock extends BedBlock {
    public static final MapCodec<CoffinBlock> CODEC = simpleCodec(CoffinBlock::new);

    public CoffinBlock(Properties properties) {
        super(DyeColor.BLACK, properties);
    }

    @Override
    public MapCodec<BedBlock> codec() {
        @SuppressWarnings("unchecked") MapCodec<BedBlock> c = (MapCodec<BedBlock>) (MapCodec<?>) CODEC;
        return c;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.CONSUME;
        if (!Vampires.get(player).isVampire()) {
            player.displayClientMessage(Component.translatable("block.nightvein.coffin.human").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.SUCCESS;
        }
        if (!Coffins.isDaytime(level)) {
            player.displayClientMessage(Component.translatable("block.nightvein.coffin.night").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.SUCCESS;
        }
        level.playSound(null, pos, ModSounds.COFFIN.get(), SoundSource.BLOCKS, 0.8f, 1f);
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /** No bounce: it's a box, not a mattress. */
    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(1, 0, 1));
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, 1f, entity.damageSources().fall());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Override
    public boolean isBed(BlockState state, BlockGetter level, BlockPos pos, @Nullable LivingEntity sleeper) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("block.nightvein.coffin.desc").withStyle(ChatFormatting.GRAY));
    }
}
