package com.nightvein.registry;

import com.nightvein.Nightvein;
import com.nightvein.block.CoffinBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Nightvein.MODID);

    public static final DeferredBlock<CoffinBlock> COFFIN = BLOCKS.register("coffin", () -> new CoffinBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .instrument(NoteBlockInstrument.BASS)
            .strength(2.0f)
            .sound(SoundType.WOOD)
            .noOcclusion()
            .ignitedByLava()
            .pushReaction(PushReaction.DESTROY)));

    private ModBlocks() {}
}
